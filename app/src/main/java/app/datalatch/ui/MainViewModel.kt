package app.datalatch.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.datalatch.app
import app.datalatch.data.AppRule
import app.datalatch.data.BlockStat
import app.datalatch.data.InstalledApp
import app.datalatch.data.NetType
import app.datalatch.data.Rule
import app.datalatch.data.UsageToday
import app.datalatch.data.today
import app.datalatch.vpn.FirewallVpnService
import app.datalatch.vpn.NetworkMonitor
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppRow(val app: InstalledApp, val rule: Rule, val offline: Boolean)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application.app
    private val rules = app.db.rules()

    private val installed = MutableStateFlow<List<InstalledApp>?>(null)
    private val _usage = MutableStateFlow<UsageToday?>(null)
    val usage: StateFlow<UsageToday?> = _usage
    private val _hasUsageAccess = MutableStateFlow(app.dataUsage.hasAccess())
    val hasUsageAccess: StateFlow<Boolean> = _hasUsageAccess

    val prefs = app.prefs
    val firewall: StateFlow<FirewallVpnService.State> = FirewallVpnService.state

    val netType: StateFlow<NetType> = NetworkMonitor(application).netType
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NetType.NONE)

    /** Null while the app list is loading. */
    val apps: StateFlow<List<AppRow>?> = combine(installed, rules.observeAll()) { list, saved ->
        list ?: return@combine null
        val byPkg = saved.associateBy(AppRule::packageName)
        list.map { a ->
            val r = byPkg[a.packageName]
            AppRow(a, r?.rule ?: Rule.BOTH, r?.offline ?: false)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val blockedToday: StateFlow<List<BlockStat>> = flow { emit(today()) }
        .flatMapLatest { app.db.stats().observeDay(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        reloadApps()
    }

    fun reloadApps() {
        viewModelScope.launch { installed.value = app.installedApps.load() }
    }

    /** Called whenever the app comes back to the screen. */
    fun refresh() {
        _hasUsageAccess.value = app.dataUsage.hasAccess()
        viewModelScope.launch { _usage.value = app.dataUsage.mobileToday() }
    }

    fun setRule(pkg: String, rule: Rule) = viewModelScope.launch { rules.setRule(pkg, rule) }
    fun setOffline(pkg: String, offline: Boolean) = viewModelScope.launch { rules.setOffline(pkg, offline) }
    fun label(pkg: String): String = app.installedApps.label(pkg)
}
