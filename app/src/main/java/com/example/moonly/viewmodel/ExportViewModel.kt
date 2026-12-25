package com.example.moonly.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.repository.CycleRepository
import com.example.moonly.repository.LogRepository
import com.example.moonly.util.ApiResult
import com.example.moonly.util.CsvExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExportFile(
    val name: String,
    val path: String,
    val modifiedText: String,
    val sizeText: String
)

data class ExportState(
    val files: List<ExportFile> = emptyList(),
    val query: String = "",
    val isFiltered: Boolean = false,
    val isExporting: Boolean = false,
    val viewerName: String? = null,
    val viewerText: String? = null
)

class ExportViewModel(
    private val appContext: Context,
    private val cycleRepository: CycleRepository,
    private val logRepository: LogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExportState())
    val uiState: StateFlow<ExportState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun load() {
        viewModelScope.launch { refreshFiles() }
    }

    private suspend fun refreshFiles() {
        val query = _uiState.value.query
        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)
        val list = withContext(Dispatchers.IO) {
            CsvExporter.listFiles(appContext, query).map { f ->
                ExportFile(
                    name = f.name,
                    path = f.absolutePath,
                    modifiedText = formatter.format(Date(f.lastModified())),
                    sizeText = String.format(Locale.US, "%.1f KB", f.length() / 1024.0)
                )
            }
        }
        _uiState.update { it.copy(files = list, isFiltered = query.isNotBlank()) }
    }

    // REQ-PRF-10 dan REQ-PRF-11: cari berkas berdasarkan nama
    fun onQueryChange(query: String) = _uiState.update { it.copy(query = query) }

    fun search() = load()

    fun resetSearch() {
        _uiState.update { it.copy(query = "") }
        load()
    }

    // REQ-EXP-01 dan REQ-EXP-04
    fun export() {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val cycles = cycleRepository.getCycles()
            val logs = logRepository.getLogs()

            if (cycles is ApiResult.Success && logs is ApiResult.Success) {
                try {
                    val file = withContext(Dispatchers.IO) {
                        CsvExporter.export(appContext, cycles.data, logs.data)
                    }
                    _uiState.update { it.copy(isExporting = false) }
                    _events.emit("Ekspor berhasil: ${file.name}")
                    refreshFiles()
                } catch (e: Exception) {
                    _uiState.update { it.copy(isExporting = false) }
                    _events.emit("Ekspor gagal: ${e.message ?: "kesalahan penyimpanan"}")
                }
            } else {
                val message = (cycles as? ApiResult.Error)?.message
                    ?: (logs as? ApiResult.Error)?.message
                    ?: "Ekspor gagal"
                _uiState.update { it.copy(isExporting = false) }
                _events.emit("Ekspor gagal: $message")
            }
        }
    }

    // REQ-EXP-03: baca dan tampilkan isi berkas
    fun openFile(file: ExportFile) {
        viewModelScope.launch {
            try {
                val text = withContext(Dispatchers.IO) { CsvExporter.readText(File(file.path)) }
                _uiState.update { it.copy(viewerName = file.name, viewerText = text) }
            } catch (e: Exception) {
                _events.emit("Berkas tidak dapat dibaca")
            }
        }
    }

    fun closeViewer() = _uiState.update { it.copy(viewerName = null, viewerText = null) }

    companion object {
        fun factory(container: AppContainer, context: Context) = viewModelFactory {
            initializer {
                ExportViewModel(
                    context.applicationContext,
                    CycleRepository(container.api),
                    LogRepository(container.api)
                )
            }
        }
    }
}