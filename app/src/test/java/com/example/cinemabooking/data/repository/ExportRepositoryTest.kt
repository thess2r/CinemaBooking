package com.example.cinemabooking.data.repository

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import kotlinx.coroutines.CancellationException

@OptIn(ExperimentalCoroutinesApi::class)
class ExportRepositoryTest {

    private val pdf = FakePdfWriter()
    private val csv = FakeCsvWriter()

    private fun repoFor(
        scope: kotlinx.coroutines.test.TestScope,
        source: ExportDataSource,
        pdfWriter: TicketPdfWriter = pdf
    ) = ExportRepository(
        dataSource = source, pdfWriter = pdfWriter, csvWriter = csv,
        streamOpener = UriStreamOpener { error("Uri path is not used in unit tests") },
        ioDispatcher = StandardTestDispatcher(scope.testScheduler)
    )

    @Test
    fun exportTicket_writesPdf_andClosesStream() = runTest {
        val repo = repoFor(this, FakeDataSource(mapOf(1042 to sampleTicket())))
        val stream = TrackingStream()

        repo.exportTicket(1042) { stream }

        assertEquals("PDF:1042", stream.toString())
        assertTrue("stream must be closed before success", stream.closed)
        assertEquals(sampleTicket(), pdf.received)
    }

    @Test
    fun exportTicket_missingBooking_throws_andNeverOpensFile() = runTest {
        val repo = repoFor(this, FakeDataSource())
        var opened = false

        val e = runCatching { repo.exportTicket(999) { opened = true; TrackingStream() } }.exceptionOrNull()

        assertTrue(e is ExportException.BookingNotFound)
        assertFalse(opened)
        assertNull(pdf.received)
    }

    @Test
    fun exportTicket_ioErrorFromGenerator_becomesWriteFailed_andStreamClosed() = runTest {
        val failing = FakePdfWriter(failWith = IOException("disk full"))
        val repo = repoFor(this, FakeDataSource(mapOf(1 to sampleTicket(1))), failing)
        val stream = TrackingStream()

        val e = runCatching { repo.exportTicket(1) { stream } }.exceptionOrNull()

        assertTrue(e is ExportException.WriteFailed)
        assertTrue(stream.closed)
    }

    @Test
    fun exportTicket_nullStream_becomesCannotOpenFile() = runTest {
        val repo = repoFor(this, FakeDataSource(mapOf(1 to sampleTicket(1))))

        val e = runCatching { repo.exportTicket(1) { null } }.exceptionOrNull()

        assertTrue(e is ExportException.CannotOpenFile)
    }

    @Test
    fun exportBookings_emptyList_throwsNothingToExport_andNeverOpensFile() = runTest {
        val repo = repoFor(this, FakeDataSource())
        var opened = false

        val e = runCatching { repo.exportBookings { opened = true; TrackingStream() } }.exceptionOrNull()

        assertTrue(e is ExportException.NothingToExport)
        assertEquals("No bookings to export.", e?.message)
        assertFalse(opened)
    }

    @Test
    fun exportBookings_writesAllBookings_andClosesStream() = runTest {
        val repo = repoFor(this, FakeDataSource(mapOf(1 to sampleTicket(1), 2 to sampleTicket(2))))
        val stream = TrackingStream()

        repo.exportBookings { stream }

        assertEquals("CSV:2", stream.toString())
        assertTrue(stream.closed)
        assertEquals(2, csv.received?.size)
    }

    @Test
    fun exportTicket_cancelledWhileLoading_doesNotOpenFile() = runTest {
        val gate = CompletableDeferred<Unit>()
        val repo = repoFor(this, FakeDataSource(mapOf(1 to sampleTicket(1))) { gate.await() })
        var opened = false

        val job = async { repo.exportTicket(1) { opened = true; TrackingStream() } }
        testScheduler.runCurrent()
        job.cancel()

        val e = runCatching { job.await() }.exceptionOrNull()
        assertTrue(e is CancellationException)
        assertFalse(opened)
    }
}