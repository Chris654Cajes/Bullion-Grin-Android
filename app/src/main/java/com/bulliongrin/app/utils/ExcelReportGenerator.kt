package com.bulliongrin.app.utils

import android.content.Context
import com.bulliongrin.app.data.entity.SavingsRecord
import jxl.Workbook
import jxl.format.Alignment
import jxl.format.Border
import jxl.format.BorderLineStyle
import jxl.format.Colour
import jxl.write.Label
import jxl.write.Number as JxlNumber
import jxl.write.WritableCellFormat
import jxl.write.WritableFont
import jxl.write.WritableWorkbook
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates an Excel (.xls) report of vault activity using JExcelAPI (jxl).
 * This library is used instead of Apache POI to avoid java.awt dependencies on Android.
 */
object ExcelReportGenerator {

    fun generate(
        context: Context,
        periodLabel: String,
        rangeLabel: String,
        totalSaved: Double,
        records: List<SavingsRecord>,
    ): File {
        val fileName = "BullionGrin_Report_${periodLabel}_${System.currentTimeMillis()}.xls"
        val outDir = File(context.filesDir, "reports").apply { mkdirs() }
        val outFile = File(outDir, fileName)

        val workbook: WritableWorkbook = Workbook.createWorkbook(outFile)
        val sheet = workbook.createSheet("Vault Report", 0)

        // Styles
        val titleFont = WritableFont(WritableFont.ARIAL, 14, WritableFont.BOLD)
        titleFont.colour = Colour.DARK_BLUE
        val titleFormat = WritableCellFormat(titleFont)

        val subtitleFont = WritableFont(WritableFont.ARIAL, 10, WritableFont.NO_BOLD, true)
        subtitleFont.colour = Colour.GRAY_50
        val subtitleFormat = WritableCellFormat(subtitleFont)

        val headerFont = WritableFont(WritableFont.ARIAL, 11, WritableFont.BOLD)
        headerFont.colour = Colour.WHITE
        val headerFormat = WritableCellFormat(headerFont)
        headerFormat.setBackground(Colour.DARK_BLUE)
        headerFormat.setAlignment(Alignment.LEFT)
        headerFormat.setBorder(Border.ALL, BorderLineStyle.THIN)

        val cellFormat = WritableCellFormat()
        cellFormat.setBorder(Border.ALL, BorderLineStyle.THIN)

        val amountFormat = WritableCellFormat(jxl.write.NumberFormats.FLOAT)
        amountFormat.setBorder(Border.ALL, BorderLineStyle.THIN)

        var rowNum = 0

        // Title and Info
        sheet.addCell(Label(0, rowNum++, "Bullion Grin - $periodLabel Vault Report", titleFormat))
        
        val genDate = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault()).format(Date())
        sheet.addCell(Label(0, rowNum++, "Generated: $genDate", subtitleFormat))
        sheet.addCell(Label(0, rowNum++, "Period: $rangeLabel", subtitleFormat))
        sheet.addCell(Label(0, rowNum++, "Total Saved: ${String.format(Locale.getDefault(), "$%,.2f", totalSaved)}", subtitleFormat))

        rowNum++ // Spacer

        // Headers
        val headers = arrayOf("Date", "Frequency", "Note", "Amount")
        for ((col, header) in headers.withIndex()) {
            sheet.addCell(Label(col, rowNum, header, headerFormat))
        }
        rowNum++

        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

        // Data
        for (record in records) {
            sheet.addCell(Label(0, rowNum, sdf.format(Date(record.date)), cellFormat))
            sheet.addCell(Label(1, rowNum, record.frequency, cellFormat))
            sheet.addCell(Label(2, rowNum, record.note?.take(50) ?: "-", cellFormat))
            sheet.addCell(JxlNumber(3, rowNum, record.amount, amountFormat))
            rowNum++
        }

        if (records.isEmpty()) {
            sheet.addCell(Label(0, rowNum++, "No deposits recorded in this period.", cellFormat))
        }

        // Adjust column widths (jxl uses characters/256 as unit, roughly)
        sheet.setColumnView(0, 20)
        sheet.setColumnView(1, 15)
        sheet.setColumnView(2, 40)
        sheet.setColumnView(3, 15)

        workbook.write()
        workbook.close()

        return outFile
    }
}
