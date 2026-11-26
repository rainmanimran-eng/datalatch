package app.datalatch.vpn

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import app.datalatch.Notifications
import app.datalatch.R
import app.datalatch.app
import app.datalatch.data.AppRule
import app.datalatch.data.NetType
import app.datalatch.data.blockedPackages
import app.datalatch.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.FileInputStream
import java.io.IOException

/**
 * The firewall.
 *
 * How it blocks: Android lets a VPN choose which apps go through it. We put
 * only the apps that are blocked on the current network into a local VPN that
 * leads nowhere, so their traffic is dropped. Every other app is left out of
 * the VPN and uses Wi-Fi or mobile data directly, at full speed.
 *
 * When the phone switches between Wi-Fi and mobile data, or a rule changes,
 * the VPN is rebuilt with the new list of blocked apps.
 */
class FirewallVpnService : VpnService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tun: ParcelFileDescriptor? = null
    private var readerJob: Job? = null
    private var started = false
    private lateinit var counter: BlockCounter

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) return
            val pkg = intent.data?.schemeSpecificPart ?: return
            scope.launch { onAppInstalled(pkg) }
        }
    }

    override fun onCreate() {
        super.onCreate()
        counter = BlockCounter(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            app.prefs.setEnabled(false)
            shutDown()
            return START_NOT_STICKY
        }
        ServiceCompat.startForeground(
            this, Notifications.ID_STATUS,
            Notifications.status(this, NetType.NONE, 0),
            if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0,
        )
        app.prefs.setEnabled(true)
        if (!started) {
            started = true
            startFiltering()
        }
        return START_STICKY
    }

    @OptIn(FlowPreview::class)
    private fun startFiltering() {
        val filter = IntentFilter(Intent.ACTION_PACKAGE_ADDED).apply { addDataScheme("package") }
        ContextCompat.registerReceiver(this, packageReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)

        scope.launch {
            combine(app.db.rules().observeAll(), NetworkMonitor(this@FirewallVpnService).netType) { rules, net ->
                rules to net
            }
                .debounce(300)
                .distinctUntilChanged { a, b -> plan(a) == plan(b) }
                .collect { (rules, net) -> apply(rules, net) }
        }
        scope.launch {
            while (isActive) {
                delay(30_000)
                counter.flush()
            }
        }
    }

    /** What the VPN should look like for these rules and this network. */
    private fun plan(state: Pair<List<AppRule>, NetType>): Pair<NetType, Set<String>> {
        val (rules, net) = state
        // With no connection there is nothing to block; keep blocking for Wi-Fi so
        // the right apps are already cut when a network comes back.
        val effectiveNet = if (net == NetType.NONE) NetType.WIFI else net
        return net to blockedPackages(rules, effectiveNet)
    }

    private fun apply(rules: List<AppRule>, net: NetType) {
        val (_, blocked) = plan(rules to net)
        val builder = Builder()
            .setSession(getString(R.string.app_name))
            .addAddress("10.111.222.1", 32)
            .addAddress("fd00:da7a:1a7c::1", 128)
            .addRoute("0.0.0.0", 0)
            .addRoute("::", 0)
            .addDnsServer("10.111.222.2")
            .setBlocking(false)
            .setConfigureIntent(
                PendingIntent.getActivity(
                    this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
                )
            )
        // DataLatch itself is always inside, so the list is never empty: an empty
        // list would mean "every app", which would cut the whole phone off.
        builder.addAllowedApplication(packageName)
        var count = 0
        for (pkg in blocked) {
            try {
                builder.addAllowedApplication(pkg)
                count++
            } catch (_: PackageManager.NameNotFoundException) {
                // Uninstalled since the rule was saved.
            }
        }
        val newTun = try {
            builder.establish()
        } catch (e: Exception) {
            Log.w(TAG, "establish failed", e)
            null
        }
        if (newTun == null) {
            // Permission was revoked or another VPN took over.
            shutDown()
            return
        }
        val old = tun
        tun = newTun
        readerJob?.cancel()
        readerJob = scope.launch(Dispatchers.IO) { drain(newTun) }
        try {
            old?.close()
        } catch (_: IOException) {
        }
        _state.value = State(running = true, net = net, blockedApps = count)
        getSystemService(android.app.NotificationManager::class.java)
            .notify(Notifications.ID_STATUS, Notifications.status(this, net, count))
    }

    /** Reads blocked packets and throws them away, counting new attempts. */
    private suspend fun drain(pfd: ParcelFileDescriptor) {
        val input = FileInputStream(pfd.fileDescriptor)
        val buf = ByteArray(32 * 1024)
        while (currentCoroutineContext().isActive) {
            val n = try {
                input.read(buf)
            } catch (_: IOException) {
                return
            }
            if (n > 0) counter.onPacket(buf, n) else delay(100)
        }
    }

    private suspend fun onAppInstalled(pkg: String) {
        val app = app
        if (!app.installedApps.usesInternet(pkg)) return
        val rules = app.db.rules()
        val rule = app.prefs.defaultRule.value
        if (rules.get(pkg) == null) rules.setRule(pkg, rule)
        if (app.prefs.notifyNewApps.value) {
            Notifications.newApp(this, pkg, app.installedApps.label(pkg), rule)
        }
    }

    override fun onRevoke() {
        // Another VPN started, or the user turned us off in Android settings.
        app.prefs.setEnabled(false)
        shutDown()
    }

    private fun shutDown() {
        readerJob?.cancel()
        try {
            tun?.close()
        } catch (_: IOException) {
        }
        tun = null
        if (started) {
            runCatching { unregisterReceiver(packageReceiver) }
            started = false
        }
        runBlocking { runCatching { counter.flush() } }
        _state.value = State()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        if (tun != null || started) shutDown()
        scope.cancel()
        super.onDestroy()
    }

    data class State(val running: Boolean = false, val net: NetType = NetType.NONE, val blockedApps: Int = 0)

    companion object {
        private const val TAG = "DataLatchVpn"
        private const val ACTION_STOP = "app.datalatch.STOP"

        private val _state = MutableStateFlow(State())
        val state: StateFlow<State> = _state.asStateFlow()

        /** Call only after [VpnService.prepare] returned null. */
        fun start(context: Context) {
            ContextCompat.startForegroundService(context, Intent(context, FirewallVpnService::class.java))
        }

        fun stop(context: Context) {
            context.app.prefs.setEnabled(false)
            if (state.value.running) {
                context.startService(Intent(context, FirewallVpnService::class.java).setAction(ACTION_STOP))
            }
        }
    }
}
