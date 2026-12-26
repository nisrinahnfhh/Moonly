package com.example.moonly.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.model.DailyLog
import com.example.moonly.model.Symptom
import com.example.moonly.repository.LogRepository
import com.example.moonly.repository.SymptomRepository
import com.example.moonly.util.ApiResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LogListState(
    val isLoading: Boolean = true,
    val logs: List<DailyLog> = emptyList(),
    val symptoms: List<Symptom> = emptyList(),
    val error: String? = null,
    val filterDate: String = "",
    val filterSymptomId: Int? = null,
    val filterError: String? = null,
    val isFiltered: Boolean = false
)

class LogViewModel(
    private val logRepository: LogRepository,
    private val symptomRepository: SymptomRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LogListState())
    val uiState: StateFlow<LogListState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    // REQ-LOG-03 dan REQ-LOG-04
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            (symptomRepository.getSymptoms() as? ApiResult.Success)?.let { r ->
                _uiState.update { it.copy(symptoms = r.data) }
            }

            val s = _uiState.value
            val date = if (s.isFiltered) s.filterDate.ifBlank { null } else null
            val symptomId = if (s.isFiltered) s.filterSymptomId else null

            when (val result = logRepository.getLogs(date, symptomId)) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(isLoading = false, logs = result.data) }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun setFilterDate(date: String) =
        _uiState.update { it.copy(filterDate = date, filterError = null) }

    fun setFilterSymptom(id: Int?) =
        _uiState.update { it.copy(filterSymptomId = id, filterError = null) }

    // REQ-LOG-09 dan REQ-LOG-10
    fun search() {
        val s = _uiState.value
        if (s.filterDate.isBlank() && s.filterSymptomId == null) {
            _uiState.update { it.copy(filterError = "Pilih tanggal atau gejala terlebih dahulu") }
            return
        }
        _uiState.update { it.copy(isFiltered = true, filterError = null) }
        load()
    }

    fun resetFilter() {
        _uiState.update {
            it.copy(filterDate = "", filterSymptomId = null, filterError = null, isFiltered = false)
        }
        load()
    }

    // REQ-LOG-07 dan REQ-LOG-08 (konfirmasi dilakukan di layar)
    fun delete(id: Int) {
        viewModelScope.launch {
            when (val result = logRepository.delete(id)) {
                is ApiResult.Success -> {
                    _events.emit("Log berhasil dihapus")
                    load()
                }
                is ApiResult.Error -> _events.emit(result.message)
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                LogViewModel(LogRepository(container.api), SymptomRepository(container.api))
            }
        }
    }
}