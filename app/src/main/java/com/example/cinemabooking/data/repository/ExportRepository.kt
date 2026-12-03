package com.example.cinemabooking.data.repository

import android.net.Uri
import com.example.cinemabooking.data.model.TicketExportData
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream

class ExportRepository(
    private val dataSource: ExportDataSource,
    private val pdfWriter: TicketPdfWriter,
    private val csvWriter: BookingsCsvWriter? = null,
    private val streamOpener: UriStreamOpener,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : TicketExporter {

    override suspend fun exportTicket(bookingId: Int, uri: Uri): Unit =
        exportTicket(bookingId) { streamOpener.open(uri) }

    override suspend fun exportBookings(uri: Uri): Unit =
        exportBookings { streamOpener.open(uri) }

    // Internal overloads take a lambda instead of a Uri so they can be unit-tested on the JVM.
    internal suspend fun exportTicket(bookingId: Int, openStream: () -> OutputStream?): Unit =
        withContext(ioDispatcher) {
            // Load data BEFORE opening the stream: a missing booking must not touch the file.
            val ticket: TicketExportData = dataSource.loadTicket(bookingId)
            ensureActive()
            writeTo(openStream) { out -> pdfWriter.generate(ticket, out) }
        }

    internal suspend fun exportBookings(openStream: () -> OutputStream?): Unit =
        withContext(ioDispatcher) {
            val writer = checkNotNull(csvWriter) { "CSV export is not configured." }
            val tickets = dataSource.loadAllTickets()
            if (tickets.isEmpty()) throw ExportException.NothingToExport()
            ensureActive()
            writeTo(openStream) { out -> writer.export(tickets, out) }
        }

    private fun writeTo(openStream: () -> OutputStream?, write: (OutputStream) -> Unit) {
        val stream = try {
            openStream()
        } catch (e: IOException) {
            throw ExportException.CannotOpenFile(e)
        } catch (e: SecurityException) {
            throw ExportException.CannotOpenFile(e)
        } ?: throw ExportException.CannotOpenFile()

        try {
            // `use` closes (and flushes) the stream. Success is reported only after this block ends.
            stream.use(write)
        } catch (e: IOException) {
            throw ExportException.WriteFailed(e)
        }
    }
}
