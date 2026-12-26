package com.example.moonly.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.local.TokenStore
import com.example.moonly.model.Cycle
import com.example.moonly.repository.CycleRepository
import com.example.moonly.repository.ProfileRepository
import com.example.moonly.util.ApiResult
import com.example.moonly.util.Prediction
import com.example.moonly.util.PredictionCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val name: String = "",
    val prediction: Prediction? = null,
    val lastCycle: Cycle? = null,
    val error: String? = null
)

class HomeViewModel(
    private val cycleRepository: CycleRepository,
    private val profileRepository: ProfileRepository,
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // REQ-PRD-01 sampai REQ-PRD-04
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val name = tokenStore.userName.first() ?: ""

            when (val result = cycleRepository.getCycles()) {
                is ApiResult.Success -> {
                    val profileAvg = (profileRepository.getProfile() as? ApiResult.Success)
                        ?.data?.avgCycleLength
                    val list = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            name = name,
                            prediction = PredictionCalculator.calculate(list, profileAvg),
                            lastCycle = list.maxByOrNull { c -> c.startDate }
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, name = name, error = result.message) }
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                HomeViewModel(
                    CycleRepository(container.api),
                    ProfileRepository(container.api),
                    container.tokenStore
                )
            }
        }
    }
}