package app.datalatch.ui.screens

import android.content.Intent
import android.app.usage.NetworkStats
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.datalatch.R
import app.datalatch.data.AppUsage
import app.datalatch.data.NetType
import app.datalatch.ui.AppIcon
import app.datalatch.ui.Card
import app.datalatch.ui.MainViewModel
import app.datalatch.ui.formatBytes
import app.datalatch.ui.theme.LocalRuleColors

@Composable
fun HomeScreen(vm: MainViewModel, onToggle: (Boolean) -> Unit, onOpenApp: (String) -> Unit, modifier: Modifier = Modifier) {
    val state by vm.firewall.collectAsStateWithLifecycle()
    val wanted by vm.prefs.enabled.collectAsStateWithLifecycle()
    val net by vm.netType.collectAsStateWithLifecycle()
    val usage by vm.usage.collectAsStateWithLifecycle()
    val hasAccess by vm.hasUsageAccess.collectAsStateWithLifecycle()
    val blocked by vm.blockedToday.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val hero = LocalRuleColors.current

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(if (state.running) R.string.firewall_on else R.string.firewall_off),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(stringResource(R.string.app_name), fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            val switchLabel = stringResource(R.string.firewall_switch)
            Switch(
                checked = state.running || wanted,
                onCheckedChange = onToggle,
                modifier = Modifier.semantics { contentDescription = switchLabel },
            )
        }

        Surface(shape = RoundedCornerShape(20.dp), color = hero.hero, contentColor = hero.onHero) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val where = when (net) {
                    NetType.MOBILE -> R.string.on_mobile
                    NetType.WIFI -> R.string.on_wifi
                    NetType.NONE -> R.string.no_network
                }
                Text(stringResource(where), color = hero.heroMuted, fontSize = 14.sp)
                if (state.running) {
                    Text(
                        pluralStringResource(R.plurals.apps_count, state.blockedApps, state.blockedApps),
                        fontSize = 40.sp, fontWeight = FontWeight.Bold,
                    )
                    Text(stringResource(R.string.blocked_right_now), color = hero.heroMuted)
                } else {
                    Text(stringResource(R.string.firewall_off), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.firewall_off_hint), color = hero.heroMuted)
                }
            }
        }

        Card {
            Text(stringResource(R.string.today_mobile), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            val u = usage
            if (!hasAccess) {
                Text(stringResource(R.string.usage_access_needed), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }) {
                    Text(stringResource(R.string.grant))
                }
            } else if (u != null) {
                Text(formatBytes(u.totalBytes), fontSize = 30.sp, fontWeight = FontWeight.Bold)
                val top = u.apps.take(5)
                val max = top.firstOrNull()?.bytes?.coerceAtLeast(1) ?: 1
                top.forEach { a -> UsageRow(a, max, label = usageLabel(vm, a), onClick = a.packageName?.let { p -> { onOpenApp(p) } }) }
            }
        }

        Card {
            Text(stringResource(R.string.blocked_today), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            val total = blocked.sumOf { it.count }
            if (total == 0) {
                Text(stringResource(R.string.no_blocks), color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Text(pluralStringResource(R.plurals.blocked_attempts, total, total), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                blocked.take(5).forEach { s ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpenApp(s.packageName) }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AppIcon(s.packageName, 36.dp)
                        Text(vm.label(s.packageName), Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        Text("${s.count}", color = LocalRuleColors.current.blocked, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun usageLabel(vm: MainViewModel, a: AppUsage): String = when {
    a.packageName != null -> vm.label(a.packageName)
    a.uid == NetworkStats.Bucket.UID_TETHERING -> stringResource(R.string.uid_tethering)
    a.uid == NetworkStats.Bucket.UID_REMOVED -> stringResource(R.string.uid_removed)
    a.uid < 10_000 -> stringResource(R.string.uid_system)
    else -> stringResource(R.string.uid_unknown)
}

@Composable
private fun UsageRow(a: AppUsage, max: Long, label: String, onClick: (() -> Unit)?) {
    val base = Modifier.fillMaxWidth()
    Row(
        (if (onClick != null) base.clickable(onClick = onClick) else base).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppIcon(a.packageName, 36.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row {
                Text(label, Modifier.weight(1f), fontWeight = FontWeight.Medium, maxLines = 1)
                Text(formatBytes(a.bytes), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LinearProgressIndicator(
                progress = { a.bytes.toFloat() / max },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                drawStopIndicator = {},
            )
        }
    }
}
