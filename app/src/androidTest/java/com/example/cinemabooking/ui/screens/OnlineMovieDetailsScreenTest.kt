package com.example.cinemabooking.ui.screens
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.cinemabooking.data.model.OnlineMovie
import org.junit.Rule
import org.junit.Test

class OnlineMovieDetailsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val movie = OnlineMovie(
        id = "film-1",
        title = "My Online Film",
        description = "A film description for testing.",
        releaseDate = "2001-01-01",
        runningTime = "119",
        image = null
    )

    @Test
    fun displaysMovieInformation() {
        composeRule.setContent {
            OnlineMovieDetailsScreen(movie = movie, onBack = {})
        }

        composeRule.onNodeWithText("My Online Film").assertExists()
        composeRule.onNodeWithText("Release date: 2001-01-01").assertExists()
        composeRule.onNodeWithText("Running time: 119").assertExists()
        composeRule.onNodeWithText(
            "A film description for testing."
        ).assertExists()
    }
    @Test
    fun displaysPlaceholderWhenPosterUrlIsMissing() {
        composeRule.setContent {
            OnlineMovieDetailsScreen(movie = movie, onBack = {})
        }

        composeRule.onNodeWithText(
            "My Online Film\nPoster unavailable"
        ).assertExists()
    }

    @Test
    fun doesNotOfferSeatBookingForOnlineMovie() {
        composeRule.setContent {
            OnlineMovieDetailsScreen(movie = movie, onBack = {})
        }

        composeRule
            .onNodeWithText("Choose Seats")
            .assertDoesNotExist()

        composeRule
            .onNodeWithText("Book seats")
            .assertDoesNotExist()
    }
    @Test
    fun backButtonCallsCallback() {
        var returned = false

        composeRule.setContent {
            OnlineMovieDetailsScreen(
                movie = movie,
                onBack = { returned = true }
            )
        }

        composeRule
            .onNodeWithText("← Back to Discover")
            .performClick()

        composeRule.runOnIdle {
            assertTrue(returned)
        }
    }
    @Test
    fun displaysLongDescription() {
        val longDescription = "A detailed movie description. ".repeat(20)
        val movieWithLongDescription = movie.copy(
            description = longDescription
        )

        composeRule.setContent {
            OnlineMovieDetailsScreen(
                movie = movieWithLongDescription,
                onBack = {}
            )
        }

        composeRule.onNodeWithText(longDescription).assertExists()
    }
}