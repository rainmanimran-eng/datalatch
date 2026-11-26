package app.datalatch.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.datalatch.R

/**
 * The "Allow" button for usage access.
 *
 * On Android 13+, apps installed from outside the Play Store can't be given
 * usage access until the user turns on "Allow restricted settings" in the
 * app's info page. Android just says "App was denied access", so for those
 * installs we explain the extra step first.
 */
@Composable
fun UsageAccessButton() {
    val context = LocalContext.current
    var showGuide by rememberSaveable { mutableStateOf(false) }

    Button(onClick = {
        if (needsRestrictedSettings(context)) showGuide = true else openUsageAccess(context)
    }) { Text(stringResource(R.string.grant)) }

    if (showGuide) {
        AlertDialog(
            onDismissRequest = { showGuide = false },
            title = { Text(stringResource(R.string.restricted_title)) },
            text = { Text(stringResource(R.string.restricted_body)) },
            confirmButton = {
                Button(onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                    )
                }) { Text(stringResource(R.string.open_app_info)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showGuide = false
                    openUsageAccess(context)
                }) { Text(stringResource(R.string.open_usage_access)) }
            },
        )
    }
}

private fun openUsageAccess(context: Context) {
    // Opens DataLatch's own page directly where the phone supports it.
    val direct = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, Uri.fromParts("package", context.packageName, null))
    try {
        context.startActivity(direct)
    } catch (_: Exception) {
        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
    }
}

/** True when Android 13+ will refuse usage access until restricted settings are allowed. */
private fun needsRestrictedSettings(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < 33) return false
    val installer = runCatching {
        context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
    }.getOrNull()
    return installer != "com.android.vending"
}
