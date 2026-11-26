package app.datalatch.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.datalatch.R
import app.datalatch.data.Rule
import app.datalatch.ui.AppIcon
import app.datalatch.ui.Card
import app.datalatch.ui.MainViewModel
import app.datalatch.ui.RuleCards
import app.datalatch.ui.SectionLabel
import app.datalatch.ui.theme.LocalRuleColors

@Composable
fun AppDetailScreen(vm: MainViewModel, pkg: String, onBack: () -> Unit) {
    val apps by vm.apps.collectAsStateWithLifecycle()
    val blocked by vm.blockedToday.collectAsStateWithLifecycle()
    val row = apps?.firstOrNull { it.app.packageName == pkg }
    val label = row?.app?.label ?: vm.label(pkg)
    val rule = row?.rule ?: Rule.BOTH
    val offline = row?.offline ?: false
    val blockedCount = blocked.firstOrNull { it.packageName == pkg }?.count ?: 0

    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                }
                AppIcon(pkg, 44.dp)
                Column {
                    Text(label, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(pkg, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (row?.app?.important == true) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = LocalRuleColors.current.wifi)
                    Text(stringResource(R.string.important_system), fontSize = 13.sp)
                }
            }

            SectionLabel(R.string.detail_rule)
            RuleCards(rule) { vm.setRule(pkg, it) }

            Card {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(stringResource(R.string.offline_mode), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(stringResource(R.string.offline_mode_desc), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = offline, onCheckedChange = { vm.setOffline(pkg, it) }, enabled = rule == Rule.BOTH)
                }
                if (rule != Rule.BOTH) {
                    Text(stringResource(R.string.offline_not_needed), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Card {
                Text(stringResource(R.string.blocked_today), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(
                    if (blockedCount == 0) stringResource(R.string.no_blocks)
                    else pluralStringResource(R.plurals.blocked_attempts, blockedCount, blockedCount),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
