package com.example.cinemabooking.data.export

import com.example.cinemabooking.data.model.TicketExportData
import com.example.cinemabooking.data.repository.BookingsCsvWriter
import java.io.OutputStream

class BookingCsvExporter : BookingsCsvWriter {

    override fun export(
        bookings: List<TicketExportData>,
        output: OutputStream
    ) {
        val writer = output.bufferedWriter(Charsets.UTF_8)

        writer.write(
            "booking_id,movie_title,showtime_id,showtime,hall,seats,total_kzt"
        )
        writer.write("\r\n")

        bookings.forEach { booking ->
            val row = listOf(
                booking.bookingId.toString(),
                escapeCsv(booking.movieTitle),
                booking.showtimeId.toString(),
                escapeCsv(booking.showtime),
                booking.hall.toString(),
                escapeCsv(booking.seats.joinToString(", ")),
                booking.totalKzt.toString()
            )

            writer.write(row.joinToString(","))
            writer.write("\r\n")
        }

        writer.flush()
    }

    private fun escapeCsv(value: String): String {
        val firstCharacter = value.trimStart().firstOrNull()

        val safeValue = if (
            firstCharacter in listOf('=', '+', '-', '@') ||
            value.startsWith("\t") ||
            value.startsWith("\r") ||
            value.startsWith("\n")
        ) {
            "'$value"
        } else {
            value
        }

        val escaped = safeValue.replace("\"", "\"\"")

        return if (
            escaped.contains(",") ||
            escaped.contains("\"") ||
            escaped.contains("\n") ||
            escaped.contains("\r")
        ) {
            "\"$escaped\""
        } else {
            escaped
        }
    }
}
