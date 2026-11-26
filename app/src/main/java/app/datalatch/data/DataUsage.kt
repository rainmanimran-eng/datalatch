package app.datalatch.data

import android.app.AppOpsManager
import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.net.ConnectivityManager
import android.os.Process
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId

data class AppUsage(
    /** Null for Android's own system traffic, hotspot and removed apps. */
    val packageName: String?,
    val uid: Int,
    val bytes: Long,
)

data class UsageToday(val totalBytes: Long, val apps: List<AppUsage>)

/** Mobile data use per app, from Android's own counters. Needs usage access. */
class DataUsage(private val context: Context) {

    fun hasAccess(): Boolean {
        val ops = context.getSystemService(AppOpsManager::class.java)
        return ops.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
        ) == AppOpsManager.MODE_ALLOWED
    }

    suspend fun mobileToday(): UsageToday? = withContext(Dispatchers.IO) {
        if (!hasAccess()) return@withContext null
        val nsm = context.getSystemService(NetworkStatsManager::class.java)
        val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val end = System.currentTimeMillis()
        runCatching {
            val perUid = HashMap<Int, Long>()
            nsm.querySummary(ConnectivityManager.TYPE_MOBILE, null, start, end).use { stats ->
                val bucket = NetworkStats.Bucket()
                while (stats.hasNextBucket()) {
                    stats.getNextBucket(bucket)
                    perUid.merge(bucket.uid, bucket.rxBytes + bucket.txBytes, Long::plus)
                }
            }
            val pm = context.packageManager
            val apps = perUid.filterValues { it > 0 }.map { (uid, bytes) ->
                AppUsage(pm.getPackagesForUid(uid)?.firstOrNull(), uid, bytes)
            }.sortedByDescending { it.bytes }
            UsageToday(apps.sumOf { it.bytes }, apps)
        }.getOrNull()
    }
}
