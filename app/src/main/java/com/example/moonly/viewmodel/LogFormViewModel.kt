package com.example.moonly.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.model.LogRequest
import com.example.moonly.model.Symptom
import com.example.moonly.repository.LogRepository
import com.example.moonly.repository.SymptomRepository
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

data class LogFormState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val logDate: String = "",
    val mood: String = "",
    val painLevel: Int? = null,
    val cramp: Boolean = false,
    val notes: String = "",
    val symptoms: List<Symptom> = emptyList(),
    val selectedIds: Set<Int> = emptySet(),
    val dateError: String? = null,
    val painError: String? = null,
    val formError: String? = null
)

sealed interface LogFormEvent {
    data object Saved : LogFormEvent
    data class Message(val text: String) : LogFormEvent
}

class LogFormViewModel(
    private val logRepository: LogRepository,
    private val symptomRepository: SymptomRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LogFormState())
    val uiState: StateFlow<LogFormState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LogFormEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<LogFormEvent> = _events.asSharedFlow()

    private var loadedKey: String? = null

    fun load(id: Int?, presetDate: String?) {
        val key = "$id|$presetDate"
        if (loadedKey == key) return
        loadedKey = key

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val symptoms = (symptomRepository.getSymptoms() as? ApiResult.Success)?.data ?: emptyList()

            if (id == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        symptoms = symptoms,
                        logDate = presetDate?.takeIf { d -> d.isNotBlank() } ?: todayString()
                    )
                }
                return@launch
            }

            when (val result = logRepository.getLog(id)) {
                is ApiResult.Success -> {
                    val log = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            symptoms = symptoms,
                            logDate = log.logDate,
                            mood = log.mood ?: "",
                            painLevel = log.painLevel,
                            cramp = log.cramp ?: false,
                            notes = log.notes ?: "",
                            selectedIds = log.symptoms?.map { s -> s.id }?.toSet() ?: emptySet()
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, symptoms = symptoms) }
                    _events.emit(LogFormEvent.Message(result.message))
                }
            }
        }
    }

    fun onDateChange(value: String) =
        _uiState.update { it.copy(logDate = value, dateError = null, formError = null) }

    fun onMoodChange(value: String) =
        _uiState.update { it.copy(mood = if (it.mood == value) "" else value, formError = null) }

    fun onPainChange(value: Int?) =
        _uiState.update { it.copy(painLevel = value, painError = null, formError = null) }

    fun onCrampChange(value: Boolean) =
        _uiState.update { it.copy(cramp = value, formError = null) }

    fun onNotesChange(value: String) =
        _uiState.update { it.copy(notes = value, formError = null) }

    fun toggleSymptom(id: Int) = _uiState.update {
        val next = if (id in it.selectedIds) it.selectedIds - id else it.selectedIds + id
        it.copy(selectedIds = next, formError = null)
    }

    // REQ-LOG-01, 02, 05, 06
    fun save(id: Int?) {
        val s = _uiState.value

        val dateError = if (s.logDate.isBlank()) "Tanggal wajib diisi" else null
        val painError = s.painLevel?.let { if (it !in 0..10) "Tingkat nyeri harus antara 0 dan 10" else null }
        val filled = s.mood.isNotBlank() || s.painLevel != null || s.cramp ||
                s.notes.isNotBlank() || s.selectedIds.isNotEmpty()
        val formError = if (dateError == null && painError == null && !filled) {
            "Isi minimal satu data log"
        } else null

        if (dateError != null || painError != null || formError != null) {
            _uiState.update {
                it.copy(dateError = dateError, painError = painError, formError = formError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, formError = null) }
            val request = LogRequest(
                logDate = s.logDate,
                mood = s.mood.ifBlank { null },
                painLevel = s.painLevel,
                cramp = s.cramp,
                notes = s.notes.trim().ifBlank { null },
                symptomIds = s.selectedIds.toList()
            )
            val result: ApiResult<Any> =
                if (id == null) logRepository.create(request) else logRepository.update(id, request)

            when (result) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.emit(LogFormEvent.Saved)
                }
                is ApiResult.Error -> {
                    if (result.code == 400) {
                        _uiState.update { it.copy(isSaving = false, formError = result.message) }
                    } else {
                        _uiState.update { it.copy(isSaving = false) }
                        _events.emit(LogFormEvent.Message(result.message))
                    }
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                LogFormViewModel(LogRepository(container.api), SymptomRepository(container.api))
            }
        }
    }
}