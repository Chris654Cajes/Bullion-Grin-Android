package com.bulliongrin.app.utils

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.bulliongrin.app.worker.ReminderWorker
import com.bulliongrin.app.worker.SummaryReportWorker
import java.util.Calendar
import java.util.concurrent.TimeUnit

enum class SummaryPeriod(val label: String, val prefKey: String, val workTag: String, val days: Long) {
    DAILY("Daily", "summary_daily_enabled", "work_summary_daily", 1),
    WEEKLY("Weekly", "summary_weekly_enabled", "work_summary_weekly", 7),
    MONTHLY("Monthly", "summary_monthly_enabled", "work_summary_monthly", 30),
    YEARLY("Yearly", "summary_yearly_enabled", "work_summary_yearly", 365),
}

/**
 * Owns all WorkManager scheduling for Bullion Grin: the daily "make a deposit" nudge and the
 * four Daily/Weekly/Monthly/Yearly savings-summary reports. Everything fires at one
 * user-configurable time of day (default 8:00 PM).
 */
object ReminderScheduler {

    private const val PREFS_NAME = "BullionGrinPrefs"
    const val KEY_REMINDERS_ENABLED = "notifications"
    const val KEY_NOTIF_HOUR = "notif_hour"
    const val KEY_NOTIF_MINUTE = "notif_minute"

    private const val WORK_REMINDER = "work_deposit_reminder"

    fun getHour(context: Context): Int = prefs(context).getInt(KEY_NOTIF_HOUR, 20)
    fun getMinute(context: Context): Int = prefs(context).getInt(KEY_NOTIF_MINUTE, 0)

    fun setTime(context: Context, hour: Int, minute: Int) {
        prefs(context).edit().putInt(KEY_NOTIF_HOUR, hour).putInt(KEY_NOTIF_MINUTE, minute).apply()
        rescheduleAllEnabled(context)
    }

    fun isReminderEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_REMINDERS_ENABLED, false)

    fun setReminderEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_REMINDERS_ENABLED, enabled).apply()
        if (enabled) scheduleReminder(context) else cancelReminder(context)
    }

    fun isSummaryEnabled(context: Context, period: SummaryPeriod): Boolean =
        prefs(context).getBoolean(period.prefKey, false)

    fun setSummaryEnabled(context: Context, period: SummaryPeriod, enabled: Boolean) {
        prefs(context).edit().putBoolean(period.prefKey, enabled).apply()
        if (enabled) scheduleSummary(context, period) else cancelSummary(context, period)
    }

    fun rescheduleAllEnabled(context: Context) {
        if (isReminderEnabled(context)) scheduleReminder(context)
        SummaryPeriod.values().forEach { period ->
            if (isSummaryEnabled(context, period)) scheduleSummary(context, period)
        }
    }

    private fun scheduleReminder(context: Context) {
        val delay = initialDelayMillis(context)
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_REMINDER, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    private fun cancelReminder(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_REMINDER)
    }

    private fun scheduleSummary(context: Context, period: SummaryPeriod) {
        val delay = initialDelayMillis(context)
        val inputData = Data.Builder().putString(SummaryReportWorker.KEY_PERIOD, period.name).build()
        val request = PeriodicWorkRequestBuilder<SummaryReportWorker>(period.days, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(period.workTag, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    private fun cancelSummary(context: Context, period: SummaryPeriod) {
        WorkManager.getInstance(context).cancelUniqueWork(period.workTag)
    }

    /** Milliseconds from now until the next occurrence of the configured hour:minute. */
    private fun initialDelayMillis(context: Context): Long {
        val hour = getHour(context)
        val minute = getMinute(context)
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.before(now)) target.add(Calendar.DAY_OF_YEAR, 1)
        return target.timeInMillis - now.timeInMillis
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
