package app.datalatch.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Small settings that don't need a database. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("datalatch", Context.MODE_PRIVATE)

    private val _enabled = MutableStateFlow(sp.getBoolean(KEY_ENABLED, false))
    /** The user wants the firewall on. */
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun setEnabled(value: Boolean) {
        sp.edit { putBoolean(KEY_ENABLED, value) }
        _enabled.value = value
    }

    private val _defaultRule = MutableStateFlow(
        runCatching { Rule.valueOf(sp.getString(KEY_DEFAULT_RULE, null) ?: "") }.getOrDefault(Rule.WIFI_ONLY)
    )
    /** Rule given to newly installed apps. */
    val defaultRule: StateFlow<Rule> = _defaultRule.asStateFlow()

    fun setDefaultRule(rule: Rule) {
        sp.edit { putString(KEY_DEFAULT_RULE, rule.name) }
        _defaultRule.value = rule
    }

    private val _notifyNewApps = MutableStateFlow(sp.getBoolean(KEY_NOTIFY_NEW, true))
    val notifyNewApps: StateFlow<Boolean> = _notifyNewApps.asStateFlow()

    fun setNotifyNewApps(value: Boolean) {
        sp.edit { putBoolean(KEY_NOTIFY_NEW, value) }
        _notifyNewApps.value = value
    }

    private companion object {
        const val KEY_ENABLED = "enabled"
        const val KEY_DEFAULT_RULE = "default_rule"
        const val KEY_NOTIFY_NEW = "notify_new_apps"
    }
}
