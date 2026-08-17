package com.bulliongrin.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.bulliongrin.app.data.database.AppDatabase
import com.bulliongrin.app.data.repository.SavingsRepository
import com.bulliongrin.app.utils.CurrencyUtils
import com.bulliongrin.app.utils.NotificationHelper
import com.bulliongrin.app.utils.SummaryPeriod
import java.util.Calendar

/**
 * Computes how much was saved in the most recently completed Daily / Weekly / Monthly / Yearly
 * period and posts a "here's how much you saved" notification.
 */
class SummaryReportWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val periodName = inputData.getString(KEY_PERIOD) ?: return Result.failure()
        val period = SummaryPeriod.valueOf(periodName)

        val dao = AppDatabase.getDatabase(applicationContext).savingsDao()
        val repository = SavingsRepository(dao)

        val calendar = Calendar.getInstance()
        val end = calendar.timeInMillis
        when (period) {
            SummaryPeriod.DAILY -> calendar.add(Calendar.DAY_OF_YEAR, -1)
            SummaryPeriod.WEEKLY -> calendar.add(Calendar.DAY_OF_YEAR, -7)
            SummaryPeriod.MONTHLY -> calendar.add(Calendar.MONTH, -1)
            SummaryPeriod.YEARLY -> calendar.add(Calendar.YEAR, -1)
        }
        val start = calendar.timeInMillis

        val total = repository.getTotalSavedInRange(start, end)
        val amountText = CurrencyUtils.formatAmount(applicationContext, total)

        val (title, id) = when (period) {
            SummaryPeriod.DAILY -> "Daily Report" to NotificationHelper.NOTIF_ID_DAILY
            SummaryPeriod.WEEKLY -> "Weekly Report" to NotificationHelper.NOTIF_ID_WEEKLY
            SummaryPeriod.MONTHLY -> "Monthly Report" to NotificationHelper.NOTIF_ID_MONTHLY
            SummaryPeriod.YEARLY -> "Yearly Report" to NotificationHelper.NOTIF_ID_YEARLY
        }

        val message = if (total > 0) {
            "You saved $amountText this ${period.label.lowercase()}. Keep grinding!"
        } else {
            "No deposits logged this ${period.label.lowercase()}. Jump back in!"
        }

        NotificationHelper.showNotification(
            applicationContext,
            NotificationHelper.CHANNEL_REPORTS,
            id,
            title,
            message,
        )
        return Result.success()
    }

    companion object {
        const val KEY_PERIOD = "period"
    }
}
