package com.example.cinemabooking

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.cinemabooking.data.model.Booking
import com.example.cinemabooking.data.model.BookingSortOrder
import com.example.cinemabooking.ui.screens.MyBookingsScreen
import com.example.cinemabooking.ui.theme.CinemaBookingTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MyBookingsExportTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun downloadActionNamesAndExportsTheSelectedBooking() {
        val downloads = mutableListOf<Int>()

        composeRule.setContent {
            CinemaBookingTheme {
                MyBookingsScreen(
                    bookings = listOf(
                        Booking(14, 4, 402, listOf("C4"), 2500),
                        Booking(21, 1, 101, listOf("C3", "C4"), 5000)
                    ),
                    onUpdateSeats = { _, _, _ -> },
                    onDelete = {},
                    onBack = {},
                    onDownloadTicket = { downloads.add(it) },
                    onExportBookings = {},
                    isExportEnabled = true,
                    sortOrder = BookingSortOrder.PRICE_HIGH_TO_LOW
                )
            }
        }

        composeRule.onNodeWithContentDescription("Download PDF for booking #21").performClick()
        composeRule.onNodeWithContentDescription("Download PDF for booking #14")
            .performScrollTo()
            .performClick()

        composeRule.runOnIdle { assertEquals(listOf(21, 14), downloads) }
    }

    @Test
    fun exportAllBookingsIsDisabledWhenHistoryIsEmpty() {
        composeRule.setContent {
            CinemaBookingTheme {
                MyBookingsScreen(
                    bookings = emptyList(),
                    onUpdateSeats = { _, _, _ -> },
                    onDelete = {},
                    onBack = {},
                    onDownloadTicket = {},
                    onExportBookings = { error("There are no bookings to export") },
                    isExportEnabled = true
                )
            }
        }

        composeRule.onNodeWithText("Export All Bookings").assertIsNotEnabled()
    }
}
