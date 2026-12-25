package com.example.moonly.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.repository.CycleRepository
import com.example.moonly.repository.ProfileRepository
import com.example.moonly.util.ApiResult
import com.example.moonly.util.Prediction
import com.example.moonly.util.PredictionCalculator
import com.example.moonly.util.addDays
import com.example.moonly.util.daysBetween
import com.example.moonly.util.todayString
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalendarState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val year: Int = todayString().take(4).toInt(),
    val month: Int = todayString().substring(5, 7).toInt(),
    val periodDates: Set<String> = emptySet(),
    val prediction: Prediction? = null
)

class CalendarViewModel(
    private val cycleRepository: CycleRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarState())
    val uiState: StateFlow<CalendarState> = _uiState.asStateFlow()

    // REQ-VIS-02: hari haid dari data siklus, masa subur dan ovulasi dari prediksi
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = cycleRepository.getCycles()) {
                is ApiResult.Success -> {
                    val cycles = result.data
                    val profileAvg = (profileRepository.getProfile() as? ApiResult.Success)
                        ?.data?.avgCycleLength

                    val dates = HashSet<String>()
                    cycles.forEach { c ->
                        val length = daysBetween(c.startDate, c.endDate).coerceIn(0, 31)
                        for (i in 0..length) dates.add(addDays(c.startDate, i))
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            periodDates = dates,
                            prediction = PredictionCalculator.calculate(cycles, profileAvg)
                        )
                    }
                }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    // REQ-VIS-03
    fun previousMonth() = _uiState.update {
        if (it.month == 1) it.copy(year = it.year - 1, month = 12) else it.copy(month = it.month - 1)
    }

    fun nextMonth() = _uiState.update {
        if (it.month == 12) it.copy(year = it.year + 1, month = 1) else it.copy(month = it.month + 1)
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                CalendarViewModel(
                    CycleRepository(container.api),
                    ProfileRepository(container.api)
                )
            }
        }
    }
}