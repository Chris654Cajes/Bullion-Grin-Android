package com.bulliongrin.app.worker

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.bulliongrin.app.utils.NotificationHelper

/** Daily nudge asking the player to log a deposit and keep their streak alive. */
class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        NotificationHelper.showNotification(
            applicationContext,
            NotificationHelper.CHANNEL_REMINDERS,
            NotificationHelper.NOTIF_ID_REMINDER,
            "Bullion Grin Reminder",
            "Time to add your deposit and keep your streak alive! \uD83D\uDD25",
        )
        return Result.success()
    }
}
