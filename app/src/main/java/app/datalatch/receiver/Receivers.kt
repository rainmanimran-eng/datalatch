package app.datalatch.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.VpnService
import androidx.core.app.NotificationManagerCompat
import app.datalatch.app
import app.datalatch.data.Rule
import app.datalatch.vpn.FirewallVpnService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Starts the firewall again after a restart or an app update, if it was on. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        if (!context.app.prefs.enabled.value) return
        // prepare() returns null when the user already allowed DataLatch's VPN.
        if (VpnService.prepare(context) == null) FirewallVpnService.start(context)
    }
}

/** The buttons on the "new app installed" notification. */
class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pkg = intent.getStringExtra(EXTRA_PACKAGE) ?: return
        val rule = runCatching { Rule.valueOf(intent.getStringExtra(EXTRA_RULE) ?: "") }.getOrNull() ?: return
        NotificationManagerCompat.from(context).cancel(intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0))
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                context.app.db.rules().setRule(pkg, rule)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val EXTRA_PACKAGE = "pkg"
        const val EXTRA_RULE = "rule"
        const val EXTRA_NOTIFICATION_ID = "id"
    }
}
