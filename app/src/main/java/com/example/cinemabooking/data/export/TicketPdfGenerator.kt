package com.example.cinemabooking.data.export

import android.graphics.pdf.PdfDocument
import com.example.cinemabooking.data.model.TicketExportData
import com.example.cinemabooking.data.repository.TicketPdfWriter
import java.io.OutputStream

class TicketPdfGenerator : TicketPdfWriter {

    override fun generate(ticket: TicketExportData, output: OutputStream) {
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            document.finishPage(page)
            document.writeTo(output)
            output.flush()
        } finally {
            document.close()
        }
    }

    private companion object {
        const val PAGE_WIDTH = 420
        const val PAGE_HEIGHT = 595
    }
}