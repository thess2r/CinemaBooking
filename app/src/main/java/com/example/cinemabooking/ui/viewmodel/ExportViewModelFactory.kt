package com.example.cinemabooking.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.cinemabooking.data.repository.TicketExporter

class ExportViewModelFactory(private val exporter: TicketExporter) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ExportViewModel::class.java)) { "Unknown ViewModel: $modelClass" }
        return ExportViewModel(exporter) as T
    }
}