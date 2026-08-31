package com.bulliongrin.app.utils

import android.content.Context
import com.bulliongrin.app.data.entity.SavingsRecord
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates a CSV report of vault activity.
 */
object CsvReportGenerator {

    fun generate(
        context: Context,
        periodLabel: String,
        rangeLabel: String,
        totalSaved: Double,
        records: List<SavingsRecord>,
    ): File {
        val fileName = "BullionGrin_Report_${periodLabel}_${System.currentTimeMillis()}.csv"
        val outDir = File(context.filesDir, "reports").apply { mkdirs() }
        val outFile = File(outDir, fileName)

        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val genDate = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault()).format(Date())

        FileOutputStream(outFile).use { fos ->
            val sb = StringBuilder()
            sb.appendLine("Bullion Grin - $periodLabel Vault Report")
            sb.appendLine("Generated,$genDate")
            sb.appendLine("Period,$rangeLabel")
            sb.appendLine("Total Saved,${String.format(Locale.getDefault(), "$%,.2f", totalSaved)}")
            sb.appendLine()
            sb.appendLine("Date,Frequency,Note,Amount")

            for (record in records) {
                val date = sdf.format(Date(record.date))
                val note = record.note?.replace(",", ";")?.take(50) ?: ""
                val amount = String.format(Locale.getDefault(), "%.2f", record.amount)
                sb.appendLine("$date,${record.frequency},$note,$amount")
            }

            if (records.isEmpty()) {
                sb.appendLine("No deposits recorded in this period,,,")
            }

            fos.write(sb.toString().toByteArray(Charsets.UTF_8))
        }

        return outFile
    }
}
