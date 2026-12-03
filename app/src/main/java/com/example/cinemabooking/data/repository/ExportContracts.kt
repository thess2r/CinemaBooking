package com.example.cinemabooking.data.repository

import android.content.ContentResolver
import android.net.Uri
import com.example.cinemabooking.data.model.TicketExportData
import java.io.OutputStream

fun interface TicketPdfWriter {
    fun generate(ticket: TicketExportData, output: OutputStream)
}

interface BookingsCsvWriter {
    fun export(bookings: List<TicketExportData>, output: OutputStream)
}

fun interface UriStreamOpener {
    fun open(uri: Uri): OutputStream?
}

fun ContentResolver.toStreamOpener(): UriStreamOpener = UriStreamOpener { uri -> openOutputStream(uri) }

interface TicketExporter {
    suspend fun exportTicket(bookingId: Int, uri: Uri)
    suspend fun exportBookings(uri: Uri)
}

interface ExportDataSource {
    suspend fun loadTicket(bookingId: Int): TicketExportData
    suspend fun loadAllTickets(): List<TicketExportData>
}
