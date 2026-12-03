package com.example.cinemabooking.data.export

import android.graphics.Canvas
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.text.NumberFormat
import java.util.Locale
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.cinemabooking.data.model.TicketExportData
import java.io.OutputStream

class TicketPdfGenerator {

    private data class Row(val label: String, val lines: List<String>)

    private val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = COLOR_ACCENT
        style = Paint.Style.FILL
    }

    private val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 16f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val headerBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 11f
        textAlign = Paint.Align.RIGHT
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = COLOR_ACCENT
        textSize = 10f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = COLOR_TEXT
        textSize = 16f
    }

    private val noticePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = COLOR_ACCENT
        textSize = 11f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = COLOR_ACCENT
        strokeWidth = 1.5f
    }

    /**
     * Генерирует демо-билет в PDF и пишет его в [OutputStream].
     *
     * Ошибки записи не перехватываются: [IOException] уходит вызывающему коду
     * (ExportRepository), чтобы он показал ошибку, а не ложный Success.
     * [PdfDocument] всегда закрывается, а сам поток закрывает Repository.
     */

    @Throws(IOException::class)

    fun generate(ticket: TicketExportData, output: OutputStream) {
        val rows = buildRows(ticket)
        val pageHeight = calculatePageHeight(rows)
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, pageHeight, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            drawBackground(canvas)
            drawHeader(canvas, ticket)
            drawRows(canvas, rows)
            drawFooter(canvas, pageHeight)
            document.finishPage(page)
            // Keep destination writes on the JVM so a provider's IOException reaches the caller.
            val pdf = ByteArrayOutputStream()
            document.writeTo(pdf)
            pdf.writeTo(output)
            output.flush()
        } finally {
            document.close()
        }
    }

    private fun drawBackground(canvas: Canvas) {
        canvas.drawColor(COLOR_BACKGROUND)
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), HEADER_HEIGHT, accentPaint)
    }

    private fun drawHeader(canvas: Canvas, ticket: TicketExportData) {
        canvas.drawText("CINEMA KIT  /  Booking #${ticket.bookingId}", MARGIN, 34f, headerTitlePaint)
        canvas.drawText("DEMO TICKET", PAGE_WIDTH - MARGIN, 34f, headerBadgePaint)
    }

    private fun buildRows(ticket: TicketExportData): List<Row> = listOf(
        Row("MOVIE", wrapText(ticket.movieTitle, valuePaint, CONTENT_WIDTH)),
        Row(
            "SHOWTIME / HALL",
            wrapText("${ticket.showtime} / Hall ${ticket.hall}", valuePaint, CONTENT_WIDTH)
        ),
        Row("SEATS", wrapText(ticket.seats.joinToString(", "), valuePaint, CONTENT_WIDTH)),
        Row("TOTAL", wrapped(formatTotal(ticket.totalKzt))),
        Row("NOTICE", wrapText("Not valid for admission", valuePaint, CONTENT_WIDTH))
    )

    private fun drawRows(canvas: Canvas, rows: List<Row>) {
        var y = ROWS_TOP
        for (row in rows) {
            canvas.drawText(row.label, MARGIN, y, labelPaint)
            y += LABEL_TO_VALUE
            for (line in row.lines) {
                canvas.drawText(line, MARGIN, y, valuePaint)
                y += LINE_HEIGHT
            }
            y += ROW_SPACING
        }
    }

    private fun drawFooter(canvas: Canvas, pageHeight: Int) {
        val lineY = pageHeight - FOOTER_HEIGHT
        canvas.drawLine(MARGIN, lineY, PAGE_WIDTH - MARGIN, lineY, dividerPaint)
        canvas.drawText(
            "DEMO TICKET \u2014 NOT VALID FOR ADMISSION",
            PAGE_WIDTH / 2f,
            lineY + 32f,
            noticePaint
        )
    }
    private fun calculatePageHeight(rows: List<Row>): Int {
        val rowsHeight = rows.fold(0f) { acc, row ->
            acc + LABEL_TO_VALUE + row.lines.size * LINE_HEIGHT + ROW_SPACING
        }
        val height = ROWS_TOP + rowsHeight + FOOTER_HEIGHT
        return maxOf(height.toInt(), MIN_PAGE_HEIGHT)
    }

    private fun wrapped(text: String): List<String> =
        wrapText(sanitize(text), valuePaint, CONTENT_WIDTH)

    private fun sanitize(text: String): String =
        text.filterNot { it.isISOControl() && !it.isWhitespace() }

    private fun formatTotal(amount: Int): String {
        val grouped = NumberFormat.getIntegerInstance(Locale.US).format(amount).replace(',', ' ')
        val currency = if (valuePaint.hasGlyph("\u20B8")) "\u20B8" else "KZT"
        return "$grouped $currency"
    }
    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (text.isBlank()) return listOf("-")
        val lines = mutableListOf<String>()
        var current = ""
        for (word in text.trim().split(Regex("\\s+"))) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = candidate
            } else {
                if (current.isNotEmpty()) {
                    lines.add(current)
                    current = ""
                }
                var rest = word
                while (paint.measureText(rest) > maxWidth) {
                    val count = paint.breakText(rest, true, maxWidth, null).coerceAtLeast(1)
                    lines.add(rest.substring(0, count))
                    rest = rest.substring(count)
                }
                current = rest
            }
        }
        if (current.isNotEmpty()) lines.add(current)
        return lines
    }

    private companion object {
        const val PAGE_WIDTH = 420
        const val MIN_PAGE_HEIGHT = 480
        const val FOOTER_HEIGHT = 70f
        const val HEADER_HEIGHT = 56f
        const val MARGIN = 32f
        const val CONTENT_WIDTH = 356f
        const val ROWS_TOP = 104f
        const val LABEL_TO_VALUE = 22f
        const val LINE_HEIGHT = 22f
        const val ROW_SPACING = 16f

        val COLOR_BACKGROUND = Color.parseColor("#F5EBDD")
        val COLOR_TEXT = Color.parseColor("#2B2118")
        val COLOR_ACCENT = Color.parseColor("#C6512D")
    }
}
