package com.example.cinemabooking.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinemabooking.data.repository.ExportException
import com.example.cinemabooking.data.repository.TicketExporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExportViewModel(private val exporter: TicketExporter) : ViewModel() {

    private val _uiState = MutableStateFlow<ExportUiState>(ExportUiState.Idle)
    val uiState: StateFlow<ExportUiState> = _uiState.asStateFlow()

    private var exportJob: Job? = null

    /** Called by the UI after the system file picker returns a non-null Uri. */
    fun exportTicket(bookingId: Int, uri: Uri) {
        launchExport { exporter.exportTicket(bookingId, uri) }
    }

    fun exportBookings(uri: Uri) {
        launchExport { exporter.exportBookings(uri) }
    }

    /** UI calls this after showing the Snackbar so the message is not repeated on recomposition. */
    fun consumeResult() {
        _uiState.update { if (it is ExportUiState.Success || it is ExportUiState.Error) ExportUiState.Idle else it }
    }

    /** Returns false (and does nothing) if another export is already running. */
    internal fun launchExport(operation: suspend () -> Unit): Boolean {
        if (exportJob?.isActive == true) return false
        _uiState.value = ExportUiState.Exporting
        exportJob = viewModelScope.launch {
            try {
                operation()
                _uiState.value = ExportUiState.Success // only after the stream was written AND closed
            } catch (e: CancellationException) {
                _uiState.value = ExportUiState.Idle    // cancellation is not an error
                throw e
            } catch (e: ExportException) {
                _uiState.value = ExportUiState.Error(e.message ?: GENERIC_ERROR)
            } catch (e: Exception) {
                _uiState.value = ExportUiState.Error(GENERIC_ERROR)
            }
        }
        return true
    }

    private companion object {
        const val GENERIC_ERROR = "Could not save the file. Please try again."
    }
}