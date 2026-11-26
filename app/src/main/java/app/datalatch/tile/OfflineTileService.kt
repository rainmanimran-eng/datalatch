package app.datalatch.tile

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import app.datalatch.R
import app.datalatch.app
import app.datalatch.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * "Offline mode" in the pulled-down quick settings: one tap cuts mobile data
 * for the app you were just using (for example Spotify while you listen to
 * downloaded songs). Tap again to give it back.
 */
class OfflineTileService : TileService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onStartListening() {
        super.onStartListening()
        scope.launch { refresh() }
    }

    override fun onClick() {
        super.onClick()
        val app = app
        if (!app.dataUsage.hasAccess()) {
            Toast.makeText(this, R.string.tile_need_access, Toast.LENGTH_LONG).show()
            openApp()
            return
        }
        val pkg = ForegroundApp.last(this)
        if (pkg == null) {
            Toast.makeText(this, R.string.tile_no_app, Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            val rules = app.db.rules()
            val nowOffline = withContext(Dispatchers.IO) {
                val offline = rules.get(pkg)?.offline != true
                rules.setOffline(pkg, offline)
                offline
            }
            val label = app.installedApps.label(pkg)
            val msg = if (nowOffline) R.string.tile_cut else R.string.tile_restored
            Toast.makeText(this@OfflineTileService, getString(msg, label), Toast.LENGTH_SHORT).show()
            if (!app.prefs.enabled.value) openApp()
            refresh()
        }
    }

    private suspend fun refresh() {
        val tile = qsTile ?: return
        val app = app
        val pkg = if (app.dataUsage.hasAccess()) ForegroundApp.last(this) else null
        val offline = pkg != null && withContext(Dispatchers.IO) { app.db.rules().get(pkg)?.offline == true }
        tile.state = if (offline) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_label)
        tile.subtitle = pkg?.let { app.installedApps.label(it) }
        tile.updateTile()
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun openApp() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE))
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
