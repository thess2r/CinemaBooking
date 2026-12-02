package com.example.cinemabooking.data.repository

import com.example.cinemabooking.data.model.TicketExportData
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream

fun sampleTicket(id: Int = 1042) = TicketExportData(
    bookingId = id, movieTitle = "Dune: Part Two", showtimeId = 402,
    showtime = "18:00", hall = 2, seats = listOf("C4"), totalKzt = 2500
)

class FakeDataSource(
    private val tickets: Map<Int, TicketExportData> = emptyMap(),
    private val beforeLoad: suspend () -> Unit = {}
) : ExportDataSource {
    override suspend fun loadTicket(bookingId: Int): TicketExportData {
        beforeLoad()
        return tickets[bookingId] ?: throw ExportException.BookingNotFound(bookingId)
    }
    override suspend fun loadAllTickets(): List<TicketExportData> {
        beforeLoad()
        return tickets.values.toList()
    }
}

class FakePdfWriter(private val failWith: IOException? = null) : TicketPdfWriter {
    var received: TicketExportData? = null
    override fun generate(ticket: TicketExportData, output: OutputStream) {
        received = ticket
        failWith?.let { throw it }
        output.write("PDF:${ticket.bookingId}".toByteArray())
    }
}

class FakeCsvWriter : BookingsCsvWriter {
    var received: List<TicketExportData>? = null
    override fun export(bookings: List<TicketExportData>, output: OutputStream) {
        received = bookings
        output.write("CSV:${bookings.size}".toByteArray())
    }
}

class TrackingStream : ByteArrayOutputStream() {
    var closed = false
    override fun close() { closed = true; super.close() }
}