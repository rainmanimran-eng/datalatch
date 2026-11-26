package app.datalatch.tile

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

/** Finds the app the user was looking at just before pulling down the shade. */
object ForegroundApp {

    fun last(context: Context): String? {
        val usm = context.getSystemService(UsageStatsManager::class.java) ?: return null
        val now = System.currentTimeMillis()
        val events = runCatching { usm.queryEvents(now - 30 * 60_000, now) }.getOrNull() ?: return null
        val ignore = ignored(context)
        val event = UsageEvents.Event()
        var last: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED && event.packageName !in ignore) {
                last = event.packageName
            }
        }
        return last
    }

    /** Ourselves, the system UI and the home screen are never "the app you are using". */
    private fun ignored(context: Context): Set<String> {
        val home = context.packageManager
            .resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName
        return setOfNotNull(context.packageName, "com.android.systemui", "android", home)
    }
}
