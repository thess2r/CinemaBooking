package com.example.cinemabooking.ui.components

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.cinemabooking.ui.viewmodel.ExportUiState
import com.example.cinemabooking.ui.viewmodel.ExportViewModel
import kotlinx.coroutines.launch

@Composable
internal fun TicketExportHost(
    viewModel: ExportViewModel,
    modifier: Modifier = Modifier,
    content: @Composable (
        downloadTicket: (Int) -> Unit,
        exportBookings: () -> Unit,
        isExportEnabled: Boolean
    ) -> Unit
) {
    val exportState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    var pendingTicketId by rememberSaveable { mutableStateOf<Int?>(null) }
    var isCsvPickerOpen by rememberSaveable { mutableStateOf(false) }
    var isCsvExport by rememberSaveable { mutableStateOf(false) }

    fun hasPendingDocument() = pendingTicketId != null || isCsvPickerOpen

    fun showPickerUnavailable() {
        snackbarScope.launch { snackbarHostState.showSnackbar("No file picker is available.") }
    }

    val createTicketDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val bookingId = pendingTicketId
        pendingTicketId = null
        if (uri != null && bookingId != null) {
            isCsvExport = false
            viewModel.exportTicket(bookingId, uri)
        }
    }
    val createCsvDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val csvWasRequested = isCsvPickerOpen
        isCsvPickerOpen = false
        if (uri != null && csvWasRequested) {
            isCsvExport = true
            viewModel.exportBookings(uri)
        }
    }

    val downloadTicket: (Int) -> Unit = { bookingId ->
        if (!hasPendingDocument() && viewModel.uiState.value == ExportUiState.Idle) {
            pendingTicketId = bookingId
            try {
                createTicketDocument.launch("cinemakit_ticket_$bookingId.pdf")
            } catch (_: ActivityNotFoundException) {
                pendingTicketId = null
                showPickerUnavailable()
            }
        }
    }
    val exportBookings: () -> Unit = {
        if (!hasPendingDocument() && viewModel.uiState.value == ExportUiState.Idle) {
            isCsvPickerOpen = true
            try {
                createCsvDocument.launch("cinemakit_bookings.csv")
            } catch (_: ActivityNotFoundException) {
                isCsvPickerOpen = false
                showPickerUnavailable()
            }
        }
    }
    val isExportEnabled = !hasPendingDocument() && exportState == ExportUiState.Idle
    LaunchedEffect(exportState) {
        val message = when (val result = exportState) {
            ExportUiState.Idle, ExportUiState.Exporting -> return@LaunchedEffect
            ExportUiState.Success -> if (isCsvExport) "Bookings CSV saved." else "Ticket PDF saved."
            is ExportUiState.Error -> result.message
        }
        snackbarScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
        viewModel.consumeResult()
    }

    Box(modifier) {
        content(downloadTicket, exportBookings, isExportEnabled)
        if (exportState == ExportUiState.Exporting) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter))
        }
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}
