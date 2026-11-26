package app.datalatch.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import app.datalatch.R
import app.datalatch.ui.screens.AppDetailScreen
import app.datalatch.ui.screens.AppsScreen
import app.datalatch.ui.screens.HomeScreen
import app.datalatch.ui.screens.SettingsScreen

private enum class Tab(@StringRes val label: Int, val icon: ImageVector) {
    HOME(R.string.tab_home, Icons.Filled.Home),
    APPS(R.string.tab_apps, Icons.AutoMirrored.Filled.List),
    SETTINGS(R.string.tab_settings, Icons.Filled.Settings),
}

@Composable
fun DataLatchRoot(vm: MainViewModel, onToggleFirewall: (Boolean) -> Unit) {
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    var detailFor by rememberSaveable { mutableStateOf<String?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }

    val open = detailFor
    if (open != null) {
        BackHandler { detailFor = null }
        AppDetailScreen(vm, open, onBack = { detailFor = null })
        return
    }
    if (tab != Tab.HOME) BackHandler { tab = Tab.HOME }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = t == tab,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = null) },
                        label = { Text(stringResource(t.label)) },
                    )
                }
            }
        },
    ) { padding ->
        val m = Modifier.padding(padding)
        when (tab) {
            Tab.HOME -> HomeScreen(vm, onToggleFirewall, onOpenApp = { detailFor = it }, modifier = m)
            Tab.APPS -> AppsScreen(vm, onOpenApp = { detailFor = it }, modifier = m)
            Tab.SETTINGS -> SettingsScreen(vm, modifier = m)
        }
    }
}
