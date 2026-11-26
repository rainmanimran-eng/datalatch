package app.datalatch

import android.app.Application
import android.content.Context
import app.datalatch.data.AppDatabase
import app.datalatch.data.DataUsage
import app.datalatch.data.InstalledApps
import app.datalatch.data.Prefs

class DataLatchApp : Application() {
    val db: AppDatabase by lazy { AppDatabase.build(this) }
    val prefs: Prefs by lazy { Prefs(this) }
    val installedApps: InstalledApps by lazy { InstalledApps(this) }
    val dataUsage: DataUsage by lazy { DataUsage(this) }

    override fun onCreate() {
        super.onCreate()
        Notifications.createChannels(this)
    }
}

val Context.app: DataLatchApp get() = applicationContext as DataLatchApp
