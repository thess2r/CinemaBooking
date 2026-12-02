package com.example.cinemabooking.data.repository

sealed class ExportException(message: String, cause: Throwable? = null) : Exception(message, cause) {

    class BookingNotFound(bookingId: Int) :
        ExportException("Booking #$bookingId was not found. It may have been deleted.")

    class MissingData(what: String) :
        ExportException("Some booking data is missing ($what), so the file cannot be created.")

    class NothingToExport :
        ExportException("No bookings to export.")

    class CannotOpenFile(cause: Throwable? = null) :
        ExportException("Could not open the selected file. Please choose another location.", cause)

    class WriteFailed(cause: Throwable? = null) :
        ExportException(
            "Could not write the file. A partial file may have been created - please try saving again.",
            cause
        )
}