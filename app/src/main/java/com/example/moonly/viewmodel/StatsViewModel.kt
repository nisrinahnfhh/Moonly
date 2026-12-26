package com.example.moonly.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.repository.CycleRepository
import com.example.moonly.util.ApiResult
import com.example.moonly.util.formatDisplay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class CycleBar(val label: String, val length: Int)

data class StatsState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val bars: List<CycleBar> = emptyList(),
    val avgCycle: Int? = null,
    val avgPeriod: Int? = null,
    val totalCycles: Int = 0
)

class StatsViewModel(private val repository: CycleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsState())
    val uiState: StateFlow<StatsState> = _uiState.asStateFlow()

    // REQ-VIS-05 sampai REQ-VIS-07
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getCycles()) {
                is ApiResult.Success -> {
                    val sorted = result.data.sortedBy { it.startDate }

                    val withLength = sorted.filter { it.cycleLength != null }
                    val bars = withLength.takeLast(6).map {
                        CycleBar(
                            label = formatDisplay(it.startDate).substringBeforeLast(" "),
                            length = it.cycleLength ?: 0
                        )
                    }
                    val avgCycle = withLength.takeIf { it.isNotEmpty() }
                        ?.map { it.cycleLength ?: 0 }?.average()?.roundToInt()
                    val avgPeriod = sorted.mapNotNull { it.periodDuration }
                        .takeIf { it.isNotEmpty() }?.average()?.roundToInt()

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            bars = bars,
                            avgCycle = avgCycle,
                            avgPeriod = avgPeriod,
                            totalCycles = sorted.size
                        )
                    }
                }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { StatsViewModel(CycleRepository(container.api)) }
        }
    }
}