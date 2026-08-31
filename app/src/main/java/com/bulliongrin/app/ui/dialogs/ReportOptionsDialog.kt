package com.bulliongrin.app.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.Window
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.bulliongrin.app.R
import com.bulliongrin.app.data.database.AppDatabase
import com.bulliongrin.app.data.repository.SavingsRepository
import com.bulliongrin.app.utils.InsetsUtils
import com.bulliongrin.app.utils.PdfReportGenerator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Lets the user pick Daily / Weekly / Monthly / Yearly, then generates & shares a PDF vault report. */
object ReportOptionsDialog {

    fun show(activity: androidx.appcompat.app.AppCompatActivity) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = LayoutInflater.from(activity).inflate(R.layout.dialog_report_options, null)
        dialog.setContentView(view)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        InsetsUtils.applySystemBarInsetsToDialog(dialog)

        val chipGroup = view.findViewById<com.google.android.material.chip.ChipGroup>(R.id.cgReportPeriod)
        val generateBtn = view.findViewById<android.widget.Button>(R.id.btnGenerateReport)

        generateBtn.setOnClickListener {
            val checkedId = chipGroup.checkedChipId
            val (label, monthsBack, daysBack, yearsBack) = when (checkedId) {
                R.id.chipReportWeekly -> ReportRange("Weekly", 0, 7, 0)
                R.id.chipReportMonthly -> ReportRange("Monthly", 1, 0, 0)
                R.id.chipReportYearly -> ReportRange("Yearly", 0, 0, 1)
                else -> ReportRange("Daily", 0, 1, 0)
            }

            val calendar = Calendar.getInstance()
            val end = calendar.timeInMillis
            if (daysBack > 0) calendar.add(Calendar.DAY_OF_YEAR, -daysBack)
            if (monthsBack > 0) calendar.add(Calendar.MONTH, -monthsBack)
            if (yearsBack > 0) calendar.add(Calendar.YEAR, -yearsBack)
            val start = calendar.timeInMillis

            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            val rangeLabel = "${sdf.format(java.util.Date(start))} - ${sdf.format(java.util.Date(end))}"

            activity.lifecycleScope.launch {
                val dao = AppDatabase.getDatabase(activity).savingsDao()
                val repository = SavingsRepository(dao)
                val total = repository.getTotalSavedInRange(start, end)
                val records = repository.getRecordsInRange(start, end)

                val file = PdfReportGenerator.generate(activity, label, rangeLabel, total, records)
                val uri = PdfReportGenerator.getShareUri(activity, file)

                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                dialog.dismiss()
                Toast.makeText(activity, activity.getString(R.string.report_ready), Toast.LENGTH_SHORT).show()
                activity.startActivity(Intent.createChooser(shareIntent, activity.getString(R.string.export_pdf)))
            }
        }

        dialog.show()
    }

    private data class ReportRange(val label: String, val monthsBack: Int, val daysBack: Int, val yearsBack: Int)
}
