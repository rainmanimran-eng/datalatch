package app.datalatch.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.datalatch.BuildConfig
import app.datalatch.R
import app.datalatch.ui.Card
import app.datalatch.ui.MainViewModel
import app.datalatch.ui.RuleCards
import app.datalatch.ui.SectionLabel

@Composable
fun SettingsScreen(vm: MainViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val defaultRule by vm.prefs.defaultRule.collectAsStateWithLifecycle()
    val notifyNew by vm.prefs.notifyNewApps.collectAsStateWithLifecycle()
    val hasAccess by vm.hasUsageAccess.collectAsStateWithLifecycle()

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.tab_settings), fontSize = 28.sp, fontWeight = FontWeight.Bold)

        SectionLabel(R.string.settings_language)
        val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        val languages = listOf("en" to "English", "bn" to "বাংলা")
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            languages.forEachIndexed { i, (tag, name) ->
                val selected = if (tag == "bn") current.startsWith("bn") else !current.startsWith("bn")
                SegmentedButton(
                    selected = selected,
                    onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag)) },
                    shape = SegmentedButtonDefaults.itemShape(i, languages.size),
                ) { Text(name) }
            }
        }

        SectionLabel(R.string.settings_default_rule)
        RuleCards(defaultRule) { vm.prefs.setDefaultRule(it) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.settings_notify_new), Modifier.weight(1f))
            Switch(checked = notifyNew, onCheckedChange = vm.prefs::setNotifyNewApps)
        }

        SectionLabel(R.string.settings_setup)
        Card {
            Text(stringResource(R.string.always_on_title), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(stringResource(R.string.always_on_body), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = { context.startActivity(Intent(Settings.ACTION_VPN_SETTINGS)) }) {
                Text(stringResource(R.string.open_vpn_settings))
            }
        }
        Card {
            Text(stringResource(R.string.usage_access_title), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(stringResource(R.string.usage_access_body), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (hasAccess) {
                Text(stringResource(R.string.usage_access_done), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            } else {
                Button(onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }) {
                    Text(stringResource(R.string.grant))
                }
            }
        }

        SectionLabel(R.string.privacy_title)
        Text(stringResource(R.string.privacy_body), fontSize = 14.sp)
        Text(
            stringResource(R.string.version, BuildConfig.VERSION_NAME),
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
