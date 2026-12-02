package com.example.cinemabooking.ui.viewmodel

import com.example.cinemabooking.data.repository.ExportException
import com.example.cinemabooking.data.repository.TicketExporter
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ExportViewModelTest {

    private val unusedExporter = object : TicketExporter {
        override suspend fun exportTicket(bookingId: Int, uri: android.net.Uri) = error("unused")
        override suspend fun exportBookings(uri: android.net.Uri) = error("unused")
    }

    private lateinit var vm: ExportViewModel

    @Before fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        vm = ExportViewModel(unusedExporter)
    }

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun startsIdle() {
        assertEquals(ExportUiState.Idle, vm.uiState.value)
    }

    @Test
    fun success_isReportedOnlyAfterOperationFinishes() = runTest {
        val gate = CompletableDeferred<Unit>()
        vm.launchExport { gate.await() }
        assertEquals(ExportUiState.Exporting, vm.uiState.value)

        gate.complete(Unit)
        assertEquals(ExportUiState.Success, vm.uiState.value)
    }

    @Test
    fun exportException_becomesErrorWithItsMessage() = runTest {
        vm.launchExport { throw ExportException.NothingToExport() }
        assertEquals(ExportUiState.Error("No bookings to export."), vm.uiState.value)
    }

    @Test
    fun unexpectedIOException_becomesGenericError_notCrash() = runTest {
        vm.launchExport { throw IOException("boom") }
        assertTrue(vm.uiState.value is ExportUiState.Error)
    }

    @Test
    fun secondExport_whileFirstRuns_isIgnored() = runTest {
        val gate = CompletableDeferred<Unit>()
        var started = 0
        assertTrue(vm.launchExport { started++; gate.await() })
        assertFalse(vm.launchExport { started++ })

        gate.complete(Unit)
        assertEquals(1, started)
        assertEquals(ExportUiState.Success, vm.uiState.value)
    }

    @Test
    fun cancellation_isNotReportedAsError() = runTest {
        vm.launchExport { throw CancellationException("cancelled") }
        assertEquals(ExportUiState.Idle, vm.uiState.value)
    }

    @Test
    fun consumeResult_resetsSuccessAndError_butNotExporting() = runTest {
        vm.launchExport { }
        assertEquals(ExportUiState.Success, vm.uiState.value)
        vm.consumeResult()
        assertEquals(ExportUiState.Idle, vm.uiState.value)

        val gate = CompletableDeferred<Unit>()
        vm.launchExport { gate.await() }
        vm.consumeResult()
        assertEquals(ExportUiState.Exporting, vm.uiState.value)
        gate.complete(Unit)
    }

    @Test
    fun canExportAgain_afterError() = runTest {
        vm.launchExport { throw IOException() }
        assertTrue(vm.launchExport { })
        assertEquals(ExportUiState.Success, vm.uiState.value)
    }
}