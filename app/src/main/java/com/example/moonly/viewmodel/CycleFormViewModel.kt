package com.example.moonly.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.model.CycleRequest
import com.example.moonly.repository.CycleRepository
import com.example.moonly.util.ApiResult
import com.example.moonly.util.todayString
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CycleFormState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val startDate: String = "",
    val endDate: String = "",
    val flow: String = "",
    val notes: String = "",
    val startError: String? = null,
    val endError: String? = null,
    val formError: String? = null
)

sealed interface CycleFormEvent {
    data object Saved : CycleFormEvent
    data class Message(val text: String) : CycleFormEvent
}

class CycleFormViewModel(private val repository: CycleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CycleFormState())
    val uiState: StateFlow<CycleFormState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CycleFormEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<CycleFormEvent> = _events.asSharedFlow()

    private var loadedId: Int? = null

    // Dipakai saat mengubah siklus: ambil data lama ke dalam form
    fun load(id: Int?) {
        if (id == null || loadedId == id) return
        loadedId = id
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = repository.getCycle(id)) {
                is ApiResult.Success -> {
                    val c = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            startDate = c.startDate,
                            endDate = c.endDate,
                            flow = c.flowIntensity ?: "",
                            notes = c.notes ?: ""
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(CycleFormEvent.Message(result.message))
                }
            }
        }
    }

    fun onStartChange(value: String) =
        _uiState.update { it.copy(startDate = value, startError = null, formError = null) }

    fun onEndChange(value: String) =
        _uiState.update { it.copy(endDate = value, endError = null, formError = null) }

    fun onFlowChange(value: String) =
        _uiState.update { it.copy(flow = value) }

    fun onNotesChange(value: String) =
        _uiState.update { it.copy(notes = value) }

    // REQ-CYC-01, REQ-CYC-02, REQ-CYC-05, REQ-CYC-06
    fun save(id: Int?) {
        val s = _uiState.value

        var startError: String? = null
        var endError: String? = null
        if (s.startDate.isBlank()) startError = "Tanggal mulai wajib diisi"
        if (s.endDate.isBlank()) endError = "Tanggal selesai wajib diisi"
        if (startError == null && s.startDate > todayString()) {
            startError = "Tanggal mulai tidak boleh di masa depan"
        }
        if (startError == null && endError == null && s.endDate < s.startDate) {
            endError = "Tanggal selesai tidak boleh sebelum tanggal mulai"
        }
        if (startError != null || endError != null) {
            _uiState.update { it.copy(startError = startError, endError = endError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formError = null) }

            // Rentang siklus tidak boleh tumpang tindih
            val existing = repository.getCycles()
            if (existing is ApiResult.Success) {
                val overlap = existing.data.any { c ->
                    c.id != id && c.startDate <= s.endDate && c.endDate >= s.startDate
                }
                if (overlap) {
                    _uiState.update {
                        it.copy(isSaving = false, formError = "Rentang siklus tidak boleh tumpang tindih")
                    }
                    return@launch
                }
            }

            val request = CycleRequest(
                startDate = s.startDate,
                endDate = s.endDate,
                flowIntensity = s.flow.ifBlank { null },
                notes = s.notes.trim().ifBlank { null }
            )
            val errorMessage: String? = if (id == null) {
                (repository.create(request) as? ApiResult.Error)?.message
            } else {
                (repository.update(id, request) as? ApiResult.Error)?.message
            }

            _uiState.update { it.copy(isSaving = false) }
            if (errorMessage == null) {
                _events.emit(CycleFormEvent.Saved)
            } else {
                _events.emit(CycleFormEvent.Message(errorMessage))
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { CycleFormViewModel(CycleRepository(container.api)) }
        }
    }
}