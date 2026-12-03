package com.example.cinemabooking

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.app.ActivityOptionsCompat
import androidx.test.core.app.ApplicationProvider
import com.example.cinemabooking.data.repository.ExportException
import com.example.cinemabooking.data.repository.TicketExporter
import com.example.cinemabooking.ui.components.TicketExportHost
import com.example.cinemabooking.ui.theme.CinemaBookingTheme
import com.example.cinemabooking.ui.viewmodel.ExportViewModel
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TicketExportHostTest {
    @get:Rule val composeRule = createComposeRule()

    private val picker = TestDocumentPicker(ApplicationProvider.getApplicationContext())
    private val exporter = RecordingExporter()
    private val viewModel = ExportViewModel(exporter)
    private val documentUri = Uri.parse("content://test.documents/ticket")
    private lateinit var download: (Int) -> Unit

    @Test
    fun createDocumentUsesPdfMimeTypeAndCancellationAllowsAnotherBooking() {
        composeRule.setContent { ExportContent() }

        composeRule.runOnIdle {
            download(14)
            download(21)

            val request = picker.requests.single()
            assertEquals(Intent.ACTION_CREATE_DOCUMENT, request.intent.action)
            assertEquals("application/pdf", request.intent.type)
            assertEquals("cinemakit_ticket_14.pdf", request.intent.getStringExtra(Intent.EXTRA_TITLE))
            assertTrue(exporter.tickets.isEmpty())
        }
        composeRule.onNodeWithText("Download 21").assertIsNotEnabled()

        composeRule.runOnIdle {
            picker.cancel()
            assertTrue(exporter.tickets.isEmpty())
        }

        composeRule.onNodeWithText("Download 21").assertIsEnabled().performClick()
        composeRule.runOnIdle {
            assertEquals(2, picker.requests.size)
            assertEquals(
                "cinemakit_ticket_21.pdf",
                picker.requests.last().intent.getStringExtra(Intent.EXTRA_TITLE)
            )
            picker.save(documentUri)
        }

        composeRule.runOnIdle { assertEquals(listOf(21 to documentUri), exporter.tickets) }
    }

    @Test
    fun pendingDocumentResultKeepsTheBookingAfterStateRestoration() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { ExportContent() }
        composeRule.onNodeWithText("Download 14").performClick()

        restoration.emulateSavedInstanceStateRestore()
        composeRule.onNodeWithText("Download 21").assertIsNotEnabled()
        composeRule.runOnIdle {
            assertEquals(1, picker.requests.size)
            picker.save(documentUri)
        }

        composeRule.runOnIdle { assertEquals(listOf(14 to documentUri), exporter.tickets) }
    }

    @Test
    fun progressBlocksAnotherDownloadUntilTheWriteSucceeds() {
        val finishWrite = CompletableDeferred<Unit>()
        exporter.finishExport = { finishWrite.await() }
        composeRule.setContent { ExportContent() }
        composeRule.onNodeWithText("Download 14").performClick()
        composeRule.runOnIdle { picker.save(documentUri) }

        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ProgressBarRangeInfo,
                ProgressBarRangeInfo.Indeterminate
            )
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Download 21").assertIsNotEnabled()
        composeRule.onNodeWithText("Ticket PDF saved.").assertDoesNotExist()
        composeRule.runOnIdle {
            download(21)
            assertEquals(1, picker.requests.size)
            finishWrite.complete(Unit)
        }

        composeRule.onNodeWithText("Ticket PDF saved.").assertIsDisplayed()
        composeRule.onNodeWithText("Download 21").assertIsEnabled()
    }

    @Test
    fun writeFailureShowsAnErrorAndLetsTheUserTryAgain() {
        exporter.finishExport = { throw ExportException.WriteFailed() }
        composeRule.setContent { ExportContent() }
        composeRule.onNodeWithText("Download 14").performClick()
        composeRule.runOnIdle { picker.save(documentUri) }

        composeRule.onNodeWithText("Could not write the file.", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Ticket PDF saved.").assertDoesNotExist()
        composeRule.onNodeWithText("Download 14").assertIsEnabled().performClick()
        composeRule.runOnIdle { assertEquals(2, picker.requests.size) }
    }

    @Test
    fun csvPickerUsesItsOwnMimeTypeAndRoutesTheUriAfterRotation() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { ExportContent() }
        composeRule.onNodeWithText("Export All Bookings").performClick()
        composeRule.runOnIdle {
            download(14)
            val request = picker.requests.single()
            assertEquals(Intent.ACTION_CREATE_DOCUMENT, request.intent.action)
            assertEquals("text/csv", request.intent.type)
            assertEquals("cinemakit_bookings.csv", request.intent.getStringExtra(Intent.EXTRA_TITLE))
            picker.cancel()
            assertTrue(exporter.csvDocuments.isEmpty())
        }

        composeRule.onNodeWithText("Export All Bookings").assertIsEnabled().performClick()
        restoration.emulateSavedInstanceStateRestore()
        composeRule.onNodeWithText("Download 14").assertIsNotEnabled()
        composeRule.runOnIdle { picker.save(documentUri) }

        composeRule.onNodeWithText("Bookings CSV saved.").assertIsDisplayed()
        composeRule.runOnIdle {
            assertEquals(listOf(documentUri), exporter.csvDocuments)
            assertTrue(exporter.tickets.isEmpty())
        }
    }

    @Test
    fun csvWriteFailureShowsAnErrorAndReenablesExport() {
        exporter.finishExport = { throw ExportException.WriteFailed() }
        composeRule.setContent { ExportContent() }
        composeRule.onNodeWithText("Export All Bookings").performClick()
        composeRule.runOnIdle { picker.save(documentUri) }

        composeRule.onNodeWithText("Could not write the file.", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Bookings CSV saved.").assertDoesNotExist()
        composeRule.onNodeWithText("Export All Bookings").assertIsEnabled()
    }

    @Composable
    private fun ExportContent() {
        CompositionLocalProvider(LocalActivityResultRegistryOwner provides picker) {
            CinemaBookingTheme {
                TicketExportHost(viewModel, Modifier.fillMaxSize()) { launch, exportCsv, enabled ->
                    SideEffect { download = launch }
                    Column {
                        Button(onClick = { launch(14) }, enabled = enabled) { Text("Download 14") }
                        Button(onClick = { launch(21) }, enabled = enabled) { Text("Download 21") }
                        Button(onClick = exportCsv, enabled = enabled) { Text("Export All Bookings") }
                    }
                }
            }
        }
    }

    private class TestDocumentPicker(private val context: Context) : ActivityResultRegistryOwner {
        val requests = mutableListOf<DocumentRequest>()

        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int,
                contract: ActivityResultContract<I, O>,
                input: I,
                options: ActivityOptionsCompat?
            ) {
                requests += DocumentRequest(requestCode, contract.createIntent(context, input))
            }
        }

        fun cancel() {
            assertTrue(activityResultRegistry.dispatchResult(requests.last().code, Activity.RESULT_CANCELED, null))
        }

        fun save(uri: Uri) {
            val result = Intent().setData(uri)
            assertTrue(activityResultRegistry.dispatchResult(requests.last().code, Activity.RESULT_OK, result))
        }
    }

    private data class DocumentRequest(val code: Int, val intent: Intent)

    private class RecordingExporter : TicketExporter {
        val tickets = mutableListOf<Pair<Int, Uri>>()
        val csvDocuments = mutableListOf<Uri>()
        var finishExport: suspend () -> Unit = {}

        override suspend fun exportTicket(bookingId: Int, uri: Uri) {
            tickets += bookingId to uri
            finishExport()
        }

        override suspend fun exportBookings(uri: Uri) {
            csvDocuments += uri
            finishExport()
        }
    }
}
