package com.example.cinemabooking.data.model

data class TicketExportData(
    val bookingId: Int,
    val movieTitle: String,
    val showtimeId: Int,
    val showtime: String,
    val hall: Int,
    val seats: List<String>,
    val totalKzt: Int
)