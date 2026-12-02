package com.example.cinemabooking.data.export

import com.example.cinemabooking.data.model.TicketExportData
import com.example.cinemabooking.data.repository.TicketPdfWriter
import java.io.OutputStream

class TicketPdfGenerator : TicketPdfWriter {

    override fun generate(ticket: TicketExportData, output: OutputStream) {
        // Реализация будет добавлена в следующих коммитах
    }
}