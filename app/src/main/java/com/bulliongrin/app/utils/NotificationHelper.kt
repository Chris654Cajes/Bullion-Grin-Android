package com.bulliongrin.app.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.bulliongrin.app.R
import com.bulliongrin.app.ui.activities.MainActivity

object NotificationHelper {

    const val CHANNEL_REMINDERS = "savings_reminders"
    const val CHANNEL_REPORTS = "progress_reports"

    const val NOTIF_ID_REMINDER = 1
    const val NOTIF_ID_DAILY = 2
    const val NOTIF_ID_WEEKLY = 3
    const val NOTIF_ID_MONTHLY = 4
    const val NOTIF_ID_YEARLY = 5

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_REMINDERS,
                    "Deposit Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply { description = "Nudges to keep your saving streak alive" },
            )
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_REPORTS,
                    "Progress Reports",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply { description = "Summaries of how much you've saved" },
            )
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    fun showNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        message: String,
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_coin)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        if (!hasNotificationPermission(context)) return
        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }
}
