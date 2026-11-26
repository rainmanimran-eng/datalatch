package app.datalatch

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import app.datalatch.data.NetType
import app.datalatch.data.Rule
import app.datalatch.receiver.NotificationActionReceiver
import app.datalatch.ui.MainActivity

object Notifications {
    const val CHANNEL_STATUS = "status"
    const val CHANNEL_NEW_APPS = "new_apps"
    const val ID_STATUS = 1

    fun createChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannels(
            listOf(
                NotificationChannel(
                    CHANNEL_STATUS, context.getString(R.string.channel_status), NotificationManager.IMPORTANCE_LOW
                ).apply { setShowBadge(false) },
                NotificationChannel(
                    CHANNEL_NEW_APPS, context.getString(R.string.channel_new_apps), NotificationManager.IMPORTANCE_DEFAULT
                ),
            )
        )
    }

    private fun openApp(context: Context): PendingIntent = PendingIntent.getActivity(
        context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
    )

    fun status(context: Context, net: NetType, blocked: Int): Notification {
        val text = when (net) {
            NetType.MOBILE -> context.resources.getQuantityString(R.plurals.notif_mobile, blocked, blocked)
            NetType.WIFI -> context.resources.getQuantityString(R.plurals.notif_wifi, blocked, blocked)
            NetType.NONE -> context.getString(R.string.no_network)
        }
        return NotificationCompat.Builder(context, CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_tile)
            .setContentTitle(context.getString(R.string.firewall_on))
            .setContentText(text)
            .setContentIntent(openApp(context))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    /** "Telegram was installed. Allow mobile data?" */
    fun newApp(context: Context, pkg: String, label: String, rule: Rule) {
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return
        val id = pkg.hashCode()
        fun action(r: Rule, requestCode: Int) = PendingIntent.getBroadcast(
            context, requestCode,
            Intent(context, NotificationActionReceiver::class.java)
                .putExtra(NotificationActionReceiver.EXTRA_PACKAGE, pkg)
                .putExtra(NotificationActionReceiver.EXTRA_RULE, r.name)
                .putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, id),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val ruleName = context.getString(ruleLabel(rule))
        val builder = NotificationCompat.Builder(context, CHANNEL_NEW_APPS)
            .setSmallIcon(R.drawable.ic_tile)
            .setContentTitle(context.getString(R.string.new_app_title, label))
            .setContentText(context.getString(R.string.new_app_body, ruleName))
            .setContentIntent(openApp(context))
            .setAutoCancel(true)
        if (rule != Rule.BOTH) {
            builder.addAction(0, context.getString(R.string.allow_mobile), action(Rule.BOTH, id))
        }
        builder.addAction(0, context.getString(R.string.keep_rule), action(rule, id + 1))
        try {
            nm.notify(id, builder.build())
        } catch (_: SecurityException) {
            // Notification permission was taken away.
        }
    }

    fun ruleLabel(rule: Rule): Int = when (rule) {
        Rule.BOTH -> R.string.rule_both
        Rule.WIFI_ONLY -> R.string.rule_wifi
        Rule.BLOCKED -> R.string.rule_blocked
    }
}
