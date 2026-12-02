package com.example.cinemabooking.data.repository

import com.example.cinemabooking.data.model.Booking
import com.example.cinemabooking.data.model.TicketExportData
import kotlinx.coroutines.flow.first

class RepositoryExportDataSource(
    private val bookingRepository: BookingRepository,
    private val movieRepository: MovieRepository,
    private val showtimeRepository: ShowtimeRepository
) : ExportDataSource {

    override suspend fun loadTicket(bookingId: Int): TicketExportData {
        val booking = bookingRepository.getBookingById(bookingId)
            ?: throw ExportException.BookingNotFound(bookingId)
        return toTicket(booking)
    }

    override suspend fun loadAllTickets(): List<TicketExportData> =
        // Snapshot: one emission of the Room Flow, not a live subscription.
        bookingRepository.observeAllBookings().first().map { toTicket(it) }

    private suspend fun toTicket(booking: Booking): TicketExportData {
        val movie = movieRepository.getMovieById(booking.movieId)
            ?: throw ExportException.MissingData("movie ${booking.movieId}")
        val showtime = showtimeRepository.getShowtimeById(booking.showtimeId)
            ?: throw ExportException.MissingData("showtime ${booking.showtimeId}")
        if (showtime.movieId != booking.movieId) {
            throw ExportException.MissingData("showtime ${showtime.id} does not belong to movie ${booking.movieId}")
        }
        return TicketExportData(
            bookingId = booking.id,
            movieTitle = movie.title,
            showtimeId = showtime.id,
            showtime = showtime.time,
            hall = showtime.hall,
            seats = booking.seatIds,
            totalKzt = booking.totalKzt
        )
    }
}