package app.datalatch.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.datalatch.R
import app.datalatch.ui.theme.DataLatchTheme
import app.datalatch.vpn.FirewallVpnService

class MainActivity : AppCompatActivity() {
    private val vm: MainViewModel by viewModels()

    private val vpnPermission = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) FirewallVpnService.start(this)
        else Toast.makeText(this, R.string.vpn_failed, Toast.LENGTH_LONG).show()
    }
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            DataLatchTheme {
                val wanted by vm.prefs.enabled.collectAsStateWithLifecycle()
                val state by vm.firewall.collectAsStateWithLifecycle()
                // The user left it on but it isn't running (for example after an
                // app update): start it again if Android still allows us.
                LaunchedEffect(Unit) {
                    if (wanted && !state.running && VpnService.prepare(this@MainActivity) == null) {
                        FirewallVpnService.start(this@MainActivity)
                    }
                }
                DataLatchRoot(vm, onToggleFirewall = ::toggleFirewall)
            }
        }
    }

    private fun toggleFirewall(on: Boolean) {
        if (!on) {
            FirewallVpnService.stop(this)
            return
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        val ask = VpnService.prepare(this)
        if (ask != null) vpnPermission.launch(ask) else FirewallVpnService.start(this)
    }
}
