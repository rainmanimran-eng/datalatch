package app.datalatch.data

import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class InstalledApp(
    val packageName: String,
    val label: String,
    val uid: Int,
    val isSystem: Boolean,
    /** Blocking this can break calls, SMS, updates or the phone itself. */
    val important: Boolean,
)

/** Reads the installed apps that are able to use the internet. */
class InstalledApps(private val context: Context) {

    suspend fun load(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        pm.getInstalledPackages(PackageManager.GET_PERMISSIONS).mapNotNull { pi ->
            val ai = pi.applicationInfo ?: return@mapNotNull null
            if (pi.packageName == context.packageName) return@mapNotNull null
            // Apps that can't use the internet don't need a rule.
            if (pi.requestedPermissions?.contains(Manifest.permission.INTERNET) != true) return@mapNotNull null
            InstalledApp(
                packageName = pi.packageName,
                label = ai.loadLabel(pm).toString(),
                uid = ai.uid,
                isSystem = ai.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0,
                important = isImportant(pi.packageName),
            )
        }.sortedBy { it.label.lowercase() }
    }

    fun usesInternet(pkg: String): Boolean = runCatching {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(pkg, PackageManager.GET_PERMISSIONS)
            .requestedPermissions?.contains(Manifest.permission.INTERNET) == true
    }.getOrDefault(false)

    fun label(pkg: String): String = runCatching {
        val pm = context.packageManager
        pm.getApplicationInfo(pkg, 0).loadLabel(pm).toString()
    }.getOrDefault(pkg)

    companion object {
        private val IMPORTANT = setOf(
            "android",
            "com.android.phone",
            "com.android.providers.telephony",
            "com.android.mms.service",
            "com.android.server.telecom",
            "com.android.networkstack",
            "com.google.android.networkstack",
            "com.android.ims",
            "com.google.android.ims",
            "com.android.carrierconfig",
            "com.google.android.gms",
            "com.google.android.gsf",
            "com.android.vending",
            "com.android.providers.downloads",
        )

        fun isImportant(pkg: String) = pkg in IMPORTANT || pkg.startsWith("com.android.networkstack")
    }
}
