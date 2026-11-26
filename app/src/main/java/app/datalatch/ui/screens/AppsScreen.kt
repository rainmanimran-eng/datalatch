package app.datalatch.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.datalatch.R
import app.datalatch.data.Rule
import app.datalatch.ui.AppIcon
import app.datalatch.ui.AppRow
import app.datalatch.ui.MainViewModel
import app.datalatch.ui.RuleSelector
import app.datalatch.ui.theme.LocalRuleColors

private enum class Filter(@StringRes val label: Int) {
    INSTALLED(R.string.filter_installed),
    SYSTEM(R.string.filter_system),
    RESTRICTED(R.string.filter_restricted),
}

@Composable
fun AppsScreen(vm: MainViewModel, onOpenApp: (String) -> Unit, modifier: Modifier = Modifier) {
    val apps by vm.apps.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(Filter.INSTALLED) }

    Column(modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.tab_apps), fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_apps)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
        )
        val list = apps
        val counts = remember(list) {
            Filter.entries.associateWith { f -> list?.count { it.matches(f) } ?: 0 }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Filter.entries) { f ->
                FilterChip(
                    selected = f == filter,
                    onClick = { filter = f },
                    label = { Text("${stringResource(f.label)} · ${counts[f]}") },
                )
            }
        }
        if (list == null) {
            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Column
        }
        val shown = remember(list, query, filter) {
            list.filter { it.matches(filter) && (query.isBlank() || it.app.label.contains(query.trim(), ignoreCase = true)) }
        }
        if (shown.isEmpty()) {
            Text(stringResource(R.string.empty_search), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(Modifier.fillMaxSize()) {
            items(shown, key = { it.app.packageName }) { row ->
                AppListRow(row, onRule = { vm.setRule(row.app.packageName, it) }, onClick = { onOpenApp(row.app.packageName) })
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

private fun AppRow.matches(f: Filter) = when (f) {
    Filter.INSTALLED -> !app.isSystem
    Filter.SYSTEM -> app.isSystem
    Filter.RESTRICTED -> rule != Rule.BOTH || offline
}

@Composable
private fun AppListRow(row: AppRow, onRule: (Rule) -> Unit, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppIcon(row.app.packageName)
        Column(Modifier.weight(1f)) {
            Text(row.app.label, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val sub = when {
                row.offline -> stringResource(R.string.offline_on)
                row.app.important -> stringResource(R.string.important_short)
                row.app.isSystem -> stringResource(R.string.system_app)
                else -> null
            }
            if (sub != null) {
                Text(
                    sub, fontSize = 12.sp, maxLines = 1,
                    color = if (row.offline || row.app.important) LocalRuleColors.current.wifi else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        RuleSelector(row.rule, onRule)
    }
}
