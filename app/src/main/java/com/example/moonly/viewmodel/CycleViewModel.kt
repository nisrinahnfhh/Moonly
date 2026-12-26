package com.example.moonly.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.model.Cycle
import com.example.moonly.repository.CycleRepository
import com.example.moonly.util.ApiResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CycleListState(
    val isLoading: Boolean = true,
    val cycles: List<Cycle> = emptyList(),
    val error: String? = null,
    val filterMonth: Int? = null,
    val filterYear: Int? = null,
    val filterError: String? = null,
    val isFiltered: Boolean = false
)

class CycleViewModel(private val repository: CycleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CycleListState())
    val uiState: StateFlow<CycleListState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    // REQ-CYC-03 dan REQ-CYC-04
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val s = _uiState.value
            val month = if (s.isFiltered) s.filterMonth else null
            val year = if (s.isFiltered) s.filterYear else null
            when (val result = repository.getCycles(month, year)) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(isLoading = false, cycles = result.data) }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun setMonth(month: Int?) {
        _uiState.update { it.copy(filterMonth = month, filterError = null) }
    }

    fun setYear(year: Int?) {
        _uiState.update { it.copy(filterYear = year, filterError = null) }
    }

    // REQ-CYC-09 dan REQ-CYC-10
    fun search() {
        val s = _uiState.value
        if (s.filterMonth == null || s.filterYear == null) {
            _uiState.update { it.copy(filterError = "Bulan dan tahun harus dipilih") }
            return
        }
        _uiState.update { it.copy(isFiltered = true, filterError = null) }
        load()
    }

    fun resetFilter() {
        _uiState.update {
            it.copy(filterMonth = null, filterYear = null, isFiltered = false, filterError = null)
        }
        load()
    }

    // REQ-CYC-07 dan REQ-CYC-08 (konfirmasi dilakukan di layar)
    fun delete(id: Int) {
        viewModelScope.launch {
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> {
                    _events.emit("Siklus berhasil dihapus")
                    load()
                }
                is ApiResult.Error -> _events.emit(result.message)
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { CycleViewModel(CycleRepository(container.api)) }
        }
    }
}