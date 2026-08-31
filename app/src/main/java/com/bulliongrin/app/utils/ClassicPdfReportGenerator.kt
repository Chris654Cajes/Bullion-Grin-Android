package com.bulliongrin.app.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.bulliongrin.app.data.entity.SavingsRecord
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Renders an elegant, classic-style PDF report with a clean white/ivory aesthetic,
 * muted navy accents, subtle gold highlights, and thin rule lines — reminiscent of
 * traditional financial stationery.
 */
object ClassicPdfReportGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 50f

    private val COLOR_BG = Color.parseColor("#FAFAF6")
    private val COLOR_IVORY = Color.parseColor("#F5F3ED")
    private val COLOR_NAVY = Color.parseColor("#1B2A4A")
    private val COLOR_NAVY_LIGHT = Color.parseColor("#3D5A80")
    private val COLOR_GOLD = Color.parseColor("#B8860B")
    private val COLOR_GOLD_LIGHT = Color.parseColor("#D4A843")
    private val COLOR_CHARCOAL = Color.parseColor("#2C2C2C")
    private val COLOR_SLATE = Color.parseColor("#5A6575")
    private val COLOR_RULE = Color.parseColor("#C8C4BC")
    private val COLOR_WHITE = Color.WHITE

    fun generate(
        context: Context,
        periodLabel: String,
        rangeLabel: String,
        totalSaved: Double,
        records: List<SavingsRecord>,
    ): File {
        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas

        drawBackground(canvas)
        var y = drawHeader(canvas, periodLabel, rangeLabel, totalSaved)

        val rowPaint = textPaint(11f, COLOR_CHARCOAL)
        val rowPaintMuted = textPaint(10f, COLOR_SLATE)
        val headerPaint = textPaint(9f, COLOR_NAVY, bold = true)

        y = drawTableHeader(canvas, y, headerPaint)

        for (record in records) {
            if (y > PAGE_HEIGHT - 80) {
                document.finishPage(page)
                pageNumber++
                page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                canvas = page.canvas
                drawBackground(canvas)
                y = MARGIN + 20f
                y = drawTableHeader(canvas, y, headerPaint)
            }
            y = drawRecordRow(canvas, y, record, rowPaint, rowPaintMuted)
        }

        if (records.isEmpty()) {
            canvas.drawText("No deposits recorded in this period.", MARGIN, y + 20f, rowPaintMuted)
        }

        drawFooter(canvas, pageNumber)
        document.finishPage(page)

        val fileName = "BullionGrin_Classic_${periodLabel}_${System.currentTimeMillis()}.pdf"
        val outDir = File(context.filesDir, "reports").apply { mkdirs() }
        val outFile = File(outDir, fileName)
        FileOutputStream(outFile).use { document.writeTo(it) }
        document.close()
        return outFile
    }

    fun getShareUri(context: Context, file: File) =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    private fun drawBackground(canvas: Canvas) {
        canvas.drawColor(COLOR_BG)

        val accentPaint = Paint().apply { color = COLOR_NAVY; strokeWidth = 2f }
        canvas.drawLine(MARGIN, 38f, PAGE_WIDTH - MARGIN, 38f, accentPaint)

        val goldPaint = Paint().apply { color = COLOR_GOLD; strokeWidth = 0.5f }
        canvas.drawLine(MARGIN, 41f, PAGE_WIDTH - MARGIN, 41f, goldPaint)
    }

    private fun drawHeader(canvas: Canvas, periodLabel: String, rangeLabel: String, totalSaved: Double): Float {
        var y = MARGIN + 20f

        val titlePaint = textPaint(22f, COLOR_NAVY, bold = true)
            .apply { typeface = Typeface.create("serif", Typeface.BOLD) }
        canvas.drawText("BULLION GRIN", MARGIN, y + 10f, titlePaint)

        val subtitlePaint = textPaint(11f, COLOR_NAVY_LIGHT)
            .apply { typeface = Typeface.create("serif", Typeface.ITALIC) }
        canvas.drawText("$periodLabel Vault Report", MARGIN, y + 30f, subtitlePaint)

        val genPaint = textPaint(9f, COLOR_SLATE)
        val genDate = SimpleDateFormat("MMMM dd, yyyy  'at'  hh:mm a", Locale.getDefault()).format(Date())
        canvas.drawText("Generated $genDate", MARGIN, y + 46f, genPaint)
        canvas.drawText(rangeLabel, MARGIN, y + 60f, genPaint)

        y += 80f

        val separatorPaint = Paint().apply { color = COLOR_RULE; strokeWidth = 0.5f }
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, separatorPaint)
        y += 24f

        val labelPaint = textPaint(10f, COLOR_NAVY, bold = true)
            .apply { typeface = Typeface.create("serif", Typeface.BOLD); letterSpacing = 0.08f }
        canvas.drawText("TOTAL SAVED THIS ${periodLabel.uppercase()}", MARGIN, y, labelPaint)

        y += 12f

        val amountPaint = textPaint(28f, COLOR_GOLD, bold = true)
            .apply { typeface = Typeface.create("serif", Typeface.BOLD) }
        canvas.drawText(String.format(Locale.getDefault(), "$%,.2f", totalSaved), MARGIN, y + 22f, amountPaint)

        y += 44f

        val bottomRulePaint = Paint().apply { color = COLOR_RULE; strokeWidth = 0.5f }
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, bottomRulePaint)

        return y + 30f
    }

    private fun drawTableHeader(canvas: Canvas, yStart: Float, headerPaint: Paint): Float {
        val y = yStart
        canvas.drawText("DATE", MARGIN, y, headerPaint)
        canvas.drawText("FREQUENCY", MARGIN + 140f, y, headerPaint)
        canvas.drawText("NOTE", MARGIN + 260f, y, headerPaint)
        canvas.drawText("AMOUNT", PAGE_WIDTH - MARGIN - 72f, y, headerPaint)

        val linePaint = Paint().apply { color = COLOR_NAVY; strokeWidth = 0.8f }
        canvas.drawLine(MARGIN, y + 8f, PAGE_WIDTH - MARGIN, y + 8f, linePaint)
        return y + 24f
    }

    private fun drawRecordRow(
        canvas: Canvas,
        yStart: Float,
        record: SavingsRecord,
        rowPaint: Paint,
        mutedPaint: Paint,
    ): Float {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        canvas.drawText(sdf.format(Date(record.date)), MARGIN, yStart, rowPaint)
        canvas.drawText(record.frequency, MARGIN + 140f, yStart, mutedPaint)
        val note = record.note?.take(28) ?: "-"
        canvas.drawText(note, MARGIN + 260f, yStart, mutedPaint)
        val amountPaint = textPaint(11f, COLOR_GOLD, bold = true)
        canvas.drawText(String.format(Locale.getDefault(), "$%,.2f", record.amount), PAGE_WIDTH - MARGIN - 72f, yStart, amountPaint)

        val dottedPaint = Paint().apply { color = COLOR_RULE; strokeWidth = 0.3f }
        val path = Path()
        path.moveTo(MARGIN, yStart + 8f)
        path.lineTo(PAGE_WIDTH - MARGIN, yStart + 8f)
        canvas.drawPath(path, dottedPaint)

        return yStart + 22f
    }

    private fun drawFooter(canvas: Canvas, pageNumber: Int) {
        val paint = textPaint(8f, COLOR_SLATE)
            .apply { typeface = Typeface.create("serif", Typeface.ITALIC) }
        canvas.drawText("Bullion Grin  |  Page $pageNumber", MARGIN, PAGE_HEIGHT - 30f, paint)

        val rulePaint = Paint().apply { color = COLOR_RULE; strokeWidth = 0.5f }
        canvas.drawLine(MARGIN, PAGE_HEIGHT - 40f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 40f, rulePaint)
    }

    private fun textPaint(size: Float, color: Int, bold: Boolean = false): Paint = Paint().apply {
        this.color = color
        textSize = size
        isAntiAlias = true
        if (bold) this.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    }
}
