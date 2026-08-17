package com.bulliongrin.app.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.bulliongrin.app.data.entity.SavingsRecord
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Renders a dark, gold/orange "vault report" PDF using the platform PdfDocument API only —
 * no third-party PDF library required.
 */
object PdfReportGenerator {

    private const val PAGE_WIDTH = 595 // A4 @ 72dpi points
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f

    private val COLOR_BG = Color.parseColor("#0F0F14")
    private val COLOR_PANEL = Color.parseColor("#1E1E28")
    private val COLOR_ORANGE = Color.parseColor("#FF9100")
    private val COLOR_GOLD = Color.parseColor("#FFC107")
    private val COLOR_WHITE = Color.WHITE
    private val COLOR_GRAY = Color.parseColor("#B7B7C4")
    private val COLOR_BLACK_ON_GOLD = Color.parseColor("#1A1000")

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

        val rowPaint = textPaint(11f, COLOR_WHITE)
        val rowPaintMuted = textPaint(10f, COLOR_GRAY)
        val headerPaint = textPaint(10f, COLOR_GOLD, bold = true)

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

        val fileName = "BullionGrin_Report_${periodLabel}_${System.currentTimeMillis()}.pdf"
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
        val paint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, PAGE_WIDTH.toFloat(), 0f,
                COLOR_ORANGE, COLOR_GOLD, Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 10f, paint)
    }

    private fun drawHeader(canvas: Canvas, periodLabel: String, rangeLabel: String, totalSaved: Double): Float {
        var y = MARGIN + 10f

        val titlePaint = textPaint(24f, COLOR_ORANGE, bold = true)
        canvas.drawText("BULLION GRIN", MARGIN, y + 10f, titlePaint)

        val subtitlePaint = textPaint(12f, COLOR_GRAY)
        canvas.drawText("$periodLabel Vault Report", MARGIN, y + 32f, subtitlePaint)

        val genPaint = textPaint(9f, COLOR_GRAY)
        val genDate = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault()).format(Date())
        canvas.drawText("Generated $genDate  •  $rangeLabel", MARGIN, y + 48f, genPaint)

        y += 70f

        // Total saved panel
        val panelRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 70f)
        val panelPaint = Paint().apply {
            shader = LinearGradient(
                panelRect.left, panelRect.top, panelRect.right, panelRect.bottom,
                COLOR_ORANGE, COLOR_GOLD, Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRoundRect(panelRect, 14f, 14f, panelPaint)

        val labelPaint = textPaint(11f, COLOR_BLACK_ON_GOLD, bold = true)
        canvas.drawText("TOTAL SAVED THIS ${periodLabel.uppercase()}", panelRect.left + 18f, panelRect.top + 26f, labelPaint)

        val amountPaint = textPaint(26f, COLOR_BLACK_ON_GOLD, bold = true)
        canvas.drawText(String.format(Locale.getDefault(), "$%,.2f", totalSaved), panelRect.left + 18f, panelRect.top + 54f, amountPaint)

        return panelRect.bottom + 30f
    }

    private fun drawTableHeader(canvas: Canvas, yStart: Float, headerPaint: Paint): Float {
        val y = yStart
        canvas.drawText("DATE", MARGIN, y, headerPaint)
        canvas.drawText("FREQUENCY", MARGIN + 130f, y, headerPaint)
        canvas.drawText("NOTE", MARGIN + 250f, y, headerPaint)
        canvas.drawText("AMOUNT", PAGE_WIDTH - MARGIN - 70f, y, headerPaint)

        val linePaint = Paint().apply { color = COLOR_ORANGE; strokeWidth = 1f }
        canvas.drawLine(MARGIN, y + 8f, PAGE_WIDTH - MARGIN, y + 8f, linePaint)
        return y + 26f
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
        canvas.drawText(record.frequency, MARGIN + 130f, yStart, mutedPaint)
        val note = record.note?.take(28) ?: "-"
        canvas.drawText(note, MARGIN + 250f, yStart, mutedPaint)
        val amountPaint = textPaint(11f, COLOR_GOLD, bold = true)
        canvas.drawText(String.format(Locale.getDefault(), "$%,.2f", record.amount), PAGE_WIDTH - MARGIN - 70f, yStart, amountPaint)
        return yStart + 22f
    }

    private fun drawFooter(canvas: Canvas, pageNumber: Int) {
        val paint = textPaint(9f, COLOR_GRAY)
        canvas.drawText("Bullion Grin  •  Page $pageNumber", MARGIN, PAGE_HEIGHT - 24f, paint)
    }

    private fun textPaint(size: Float, color: Int, bold: Boolean = false): Paint = Paint().apply {
        this.color = color
        textSize = size
        isAntiAlias = true
        if (bold) this.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
    }
}
