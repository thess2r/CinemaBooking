package com.example.cinemabooking.data.export

import android.graphics.Canvas
import android.graphics.Typeface
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.cinemabooking.data.model.TicketExportData
import com.example.cinemabooking.data.repository.TicketPdfWriter
import java.io.OutputStream

class TicketPdfGenerator : TicketPdfWriter {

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

    override fun generate(ticket: TicketExportData, output: OutputStream) {
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            drawBackground(canvas)
            drawHeader(canvas, ticket)
            drawDetails(canvas, ticket)
            drawFooter(canvas)
            document.finishPage(page)
            document.writeTo(output)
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
    private fun drawDetails(canvas: Canvas, ticket: TicketExportData) {
        var y = HEADER_HEIGHT + 48f
        y = drawRow(canvas, "MOVIE", ticket.movieTitle, y)
        y = drawRow(canvas, "SHOWTIME / HALL", "${ticket.showtime} / Hall ${ticket.hall}", y)
        y = drawRow(canvas, "SEATS", ticket.seats.joinToString(", "), y)
        y = drawRow(canvas, "TOTAL", "${ticket.totalKzt} \u20B8", y)
        drawRow(canvas, "NOTICE", "Not valid for admission", y)
    }

    private fun drawRow(canvas: Canvas, label: String, value: String, y: Float): Float {
        canvas.drawText(label, MARGIN, y, labelPaint)
        canvas.drawText(value, MARGIN, y + 22f, valuePaint)
        return y + 64f
    }
    private fun drawFooter(canvas: Canvas) {
        val lineY = PAGE_HEIGHT - 70f
        canvas.drawLine(MARGIN, lineY, PAGE_WIDTH - MARGIN, lineY, dividerPaint)
        canvas.drawText(
            "DEMO TICKET \u2014 NOT VALID FOR ADMISSION",
            PAGE_WIDTH / 2f,
            lineY + 32f,
            noticePaint
        )
    }


    private companion object {
        const val PAGE_WIDTH = 420
        const val PAGE_HEIGHT = 595

        const val MARGIN = 32f
        const val HEADER_HEIGHT = 56f

        val COLOR_BACKGROUND = Color.parseColor("#F5EBDD")
        val COLOR_TEXT = Color.parseColor("#2B2118")
        val COLOR_ACCENT = Color.parseColor("#C6512D")
    }
}