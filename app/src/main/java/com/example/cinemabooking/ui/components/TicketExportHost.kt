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
    content: @Composable (downloadTicket: (Int) -> Unit, isDownloadEnabled: Boolean) -> Unit
) {
    val exportState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    var pendingTicketId by rememberSaveable { mutableStateOf<Int?>(null) }
    val createTicketDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val bookingId = pendingTicketId
        pendingTicketId = null
        if (uri != null && bookingId != null) viewModel.exportTicket(bookingId, uri)
    }
    val downloadTicket: (Int) -> Unit = { bookingId ->
        if (pendingTicketId == null && viewModel.uiState.value == ExportUiState.Idle) {
            pendingTicketId = bookingId
            try {
                createTicketDocument.launch("cinemakit_ticket_$bookingId.pdf")
            } catch (_: ActivityNotFoundException) {
                pendingTicketId = null
                snackbarScope.launch { snackbarHostState.showSnackbar("No file picker is available.") }
            }
        }
    }
    val isTicketDownloadEnabled = pendingTicketId == null && exportState == ExportUiState.Idle
    LaunchedEffect(exportState) {
        val message = when (val result = exportState) {
            ExportUiState.Idle, ExportUiState.Exporting -> return@LaunchedEffect
            ExportUiState.Success -> "Ticket PDF saved."
            is ExportUiState.Error -> result.message
        }
        snackbarScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
        viewModel.consumeResult()
    }

    Box(modifier) {
        content(downloadTicket, isTicketDownloadEnabled)
        if (exportState == ExportUiState.Exporting) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter))
        }
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}
