package com.example.cinemabooking.data.export

import com.example.cinemabooking.data.model.TicketExportData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

class BookingCsvExporterTest {

    private val exporter = BookingCsvExporter()

    private val header =
        "booking_id,movie_title,showtime_id,showtime,hall,seats,total_kzt"

    private fun createBooking(
        id: Int = 1042,
        title: String = "Dune: Part Two",
        seats: List<String> = listOf("C4"),
        total: Int = 2500
    ): TicketExportData {
        return TicketExportData(
            bookingId = id,
            movieTitle = title,
            showtimeId = 402,
            showtime = "18:00",
            hall = 2,
            seats = seats,
            totalKzt = total
        )
    }

    private fun generateCsv(
        bookings: List<TicketExportData>
    ): String {
        val output = ByteArrayOutputStream()
        exporter.export(bookings, output)
        return output.toString("UTF-8")
    }

    @Test
    fun exportsSingleBookingCorrectly() {
        val csv = generateCsv(listOf(createBooking()))

        assertEquals(
            "$header\r\n" +
                    "1042,Dune: Part Two,402,18:00,2,C4,2500\r\n",
            csv
        )
    }

    @Test
    fun exportsMultipleBookings() {
        val csv = generateCsv(
            listOf(
                createBooking(),
                createBooking(id = 1043, title = "Interstellar")
            )
        )

        assertEquals(
            "$header\r\n" +
                    "1042,Dune: Part Two,402,18:00,2,C4,2500\r\n" +
                    "1043,Interstellar,402,18:00,2,C4,2500\r\n",
            csv
        )
    }

    @Test
    fun escapesMultipleSeats() {
        val csv = generateCsv(
            listOf(
                createBooking(
                    seats = listOf("A1", "C4"),
                    total = 5000
                )
            )
        )

        assertTrue(csv.contains("\"A1, C4\""))
    }

    @Test
    fun escapesCommasInMovieTitle() {
        val csv = generateCsv(
            listOf(createBooking(title = "Movie, Part Two"))
        )

        assertTrue(csv.contains("\"Movie, Part Two\""))
    }

    @Test
    fun escapesQuotesInMovieTitle() {
        val csv = generateCsv(
            listOf(createBooking(title = "Movie \"Special\""))
        )

        assertTrue(csv.contains("\"Movie \"\"Special\"\"\""))
    }

    @Test
    fun preservesUnicodeCharacters() {
        val csv = generateCsv(
            listOf(createBooking(title = "Қазақша фильм"))
        )

        assertTrue(csv.contains("Қазақша фильм"))
    }

    @Test
    fun protectsAgainstFormulaInjection() {
        listOf("=1+1", "+1", "-1", "@SUM(A1)", "  =1+1")
            .forEach { title ->
                val csv = generateCsv(
                    listOf(createBooking(title = title))
                )

                assertTrue(csv.contains("'$title"))
            }
    }

    @Test
    fun escapesNewlineInMovieTitle() {
        val csv = generateCsv(
            listOf(createBooking(title = "Movie\nPart Two"))
        )

        assertTrue(csv.contains("\"Movie\nPart Two\""))
    }

    @Test
    fun exportsHeaderForEmptyList() {
        val csv = generateCsv(emptyList())

        assertEquals("$header\r\n", csv)
    }
}
