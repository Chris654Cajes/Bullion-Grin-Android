package com.bulliongrin.app.ui.dialogs

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.Window
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.bulliongrin.app.R
import com.bulliongrin.app.data.database.AppDatabase
import com.bulliongrin.app.data.repository.SavingsRepository
import com.bulliongrin.app.utils.ClassicPdfReportGenerator
import com.bulliongrin.app.utils.CsvReportGenerator
import com.bulliongrin.app.utils.ExcelReportGenerator
import com.bulliongrin.app.utils.FileDownloader
import com.bulliongrin.app.utils.InsetsUtils
import com.bulliongrin.app.utils.PdfReportGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Lets the user pick a period, design style, and file type, then downloads the report locally. */
object ReportOptionsDialog {

    fun show(activity: androidx.appcompat.app.AppCompatActivity) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = LayoutInflater.from(activity).inflate(R.layout.dialog_report_options, null)
        dialog.setContentView(view)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        InsetsUtils.applySystemBarInsetsToDialog(dialog)

        val chipGroup = view.findViewById<com.google.android.material.chip.ChipGroup>(R.id.cgReportPeriod)
        val designChipGroup = view.findViewById<com.google.android.material.chip.ChipGroup>(R.id.cgDesignStyle)
        val fileTypeChipGroup = view.findViewById<com.google.android.material.chip.ChipGroup>(R.id.cgFileType)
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

            val isClassic = designChipGroup.checkedChipId == R.id.chipDesignClassic
            val fileTypeId = fileTypeChipGroup.checkedChipId

            activity.lifecycleScope.launch {
                val dao = AppDatabase.getDatabase(activity).savingsDao()
                val repository = SavingsRepository(dao)
                val total = repository.getTotalSavedInRange(start, end)
                val records = repository.getRecordsInRange(start, end)

                val (file, mimeType) = withContext(Dispatchers.IO) {
                    when (fileTypeId) {
                        R.id.chipFileCsv -> {
                            CsvReportGenerator.generate(activity, label, rangeLabel, total, records) to "text/csv"
                        }
                        R.id.chipFileExcel -> {
                            ExcelReportGenerator.generate(activity, label, rangeLabel, total, records) to "application/vnd.ms-excel"
                        }
                        else -> {
                            if (isClassic) {
                                ClassicPdfReportGenerator.generate(activity, label, rangeLabel, total, records) to "application/pdf"
                            } else {
                                PdfReportGenerator.generate(activity, label, rangeLabel, total, records) to "application/pdf"
                            }
                        }
                    }
                }

                val saved = withContext(Dispatchers.IO) {
                    FileDownloader.saveToDownloads(activity, file, mimeType)
                }

                dialog.dismiss()

                if (saved) {
                    Toast.makeText(activity, activity.getString(R.string.report_downloaded), Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(activity, activity.getString(R.string.report_download_failed), Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private data class ReportRange(val label: String, val monthsBack: Int, val daysBack: Int, val yearsBack: Int)
}
