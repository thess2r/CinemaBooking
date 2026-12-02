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

    override fun generate(ticket: TicketExportData, output: OutputStream) {
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            drawBackground(canvas)
            drawHeader(canvas, ticket)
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