package com.example.cinemabooking.data.export

import androidx.test.platform.app.InstrumentationRegistry
import com.example.cinemabooking.data.model.TicketExportData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.OutputStream

class TicketPdfGeneratorTest {

    private val generator = TicketPdfGenerator()

    private val sample = TicketExportData(
        bookingId = 1042,
        movieTitle = "Dune: Part Two",
        showtimeId = 402,
        showtime = "18:00",
        hall = 2,
        seats = listOf("C4"),
        totalKzt = 2500
    )

    @Test
    fun generate_writesValidPdf() {
        val out = ByteArrayOutputStream()
        generator.generate(sample, out)
        val bytes = out.toByteArray()
        assertTrue(bytes.size > 100)
        assertEquals("%PDF", String(bytes, 0, 4, Charsets.US_ASCII))
    }

    @Test
    fun generate_handlesLongTitleManySeatsAndUnicode() {
        val ticket = sample.copy(
            movieTitle = "Очень длинное название фильма: Қазақша атауы — Part Two " + "X".repeat(80),
            seats = (1..30).map { "A$it" },
            totalKzt = 125000
        )
        val out = ByteArrayOutputStream()
        generator.generate(ticket, out)
        val bytes = out.toByteArray()
        assertTrue(bytes.size > 100)
        assertEquals("%PDF", String(bytes, 0, 4, Charsets.US_ASCII))
    }

    @Test
    fun generate_propagatesIOException() {
        val failing = object : OutputStream() {
            override fun write(b: Int) {
                throw IOException("disk full")
            }
        }
        try {
            generator.generate(sample, failing)
            fail("Expected IOException")
        } catch (e: IOException) {
            assertEquals("disk full", e.message)
        }
    }

    @Test
    fun generate_savesPdfForManualInspection() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File(context.getExternalFilesDir(null), "ticket_1042.pdf")
        file.outputStream().use { generator.generate(sample, it) }
        assertTrue(file.length() > 100)
    }
}