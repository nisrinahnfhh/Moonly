package com.example.moonly.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.local.TokenStore
import com.example.moonly.model.ProfileRequest
import com.example.moonly.repository.AuthRepository
import com.example.moonly.repository.ProfileRepository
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

data class ProfileState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val loadError: String? = null,
    val name: String = "",
    val email: String = "",
    val birthDate: String = "",
    val avgCycle: String = "",
    val avgPeriod: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val birthDateError: String? = null,
    val avgCycleError: String? = null,
    val avgPeriodError: String? = null
)

data class PasswordState(
    val oldPassword: String = "",
    val newPassword: String = "",
    val oldError: String? = null,
    val newError: String? = null,
    val isSaving: Boolean = false
)

sealed interface ProfileEvent {
    data class Message(val text: String) : ProfileEvent
    data object LoggedOut : ProfileEvent
}

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository,
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileState())
    val uiState: StateFlow<ProfileState> = _uiState.asStateFlow()

    private val _password = MutableStateFlow(PasswordState())
    val password: StateFlow<PasswordState> = _password.asStateFlow()

    private val _events = MutableSharedFlow<ProfileEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ProfileEvent> = _events.asSharedFlow()

    // REQ-PRF-03
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            when (val result = profileRepository.getProfile()) {
                is ApiResult.Success -> {
                    val p = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            name = p.name,
                            email = p.email,
                            birthDate = p.birthDate ?: "",
                            avgCycle = p.avgCycleLength?.toString() ?: "",
                            avgPeriod = p.avgPeriodLength?.toString() ?: ""
                        )
                    }
                }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, loadError = result.message) }
            }
        }
    }

    fun onNameChange(v: String) = _uiState.update { it.copy(name = v, nameError = null) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, emailError = null) }
    fun onBirthDateChange(v: String) = _uiState.update { it.copy(birthDate = v, birthDateError = null) }
    fun onAvgCycleChange(v: String) =
        _uiState.update { it.copy(avgCycle = v.filter { c -> c.isDigit() }, avgCycleError = null) }
    fun onAvgPeriodChange(v: String) =
        _uiState.update { it.copy(avgPeriod = v.filter { c -> c.isDigit() }, avgPeriodError = null) }

    // REQ-PRF-01, 02, 04, 05 (data profil awal diisi lewat form yang sama)
    fun save() {
        val s = _uiState.value

        val nameError = if (s.name.isBlank()) "Nama wajib diisi" else null
        val emailError = when {
            s.email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(s.email.trim()).matches() -> "Format email tidak valid"
            else -> null
        }
        val birthDateError = when {
            s.birthDate.isBlank() -> "Tanggal lahir wajib diisi"
            s.birthDate > todayString() -> "Tanggal lahir tidak boleh di masa depan"
            else -> null
        }
        val cycle = s.avgCycle.toIntOrNull()
        val period = s.avgPeriod.toIntOrNull()
        val avgCycleError =
            if (s.avgCycle.isNotBlank() && (cycle == null || cycle <= 0)) "Harus berupa angka positif" else null
        val avgPeriodError =
            if (s.avgPeriod.isNotBlank() && (period == null || period <= 0)) "Harus berupa angka positif" else null

        if (nameError != null || emailError != null || birthDateError != null ||
            avgCycleError != null || avgPeriodError != null
        ) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    birthDateError = birthDateError,
                    avgCycleError = avgCycleError,
                    avgPeriodError = avgPeriodError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val request = ProfileRequest(
                name = s.name.trim(),
                email = s.email.trim().lowercase(),
                birthDate = s.birthDate,
                avgCycleLength = cycle,
                avgPeriodLength = period
            )
            when (val result = profileRepository.updateProfile(request)) {
                is ApiResult.Success -> {
                    tokenStore.saveUser(request.name, request.email)
                    _uiState.update { it.copy(isSaving = false) }
                    _events.emit(ProfileEvent.Message("Profil berhasil diperbarui"))
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            emailError = if (result.code == 409) result.message else null
                        )
                    }
                    _events.emit(ProfileEvent.Message(result.message))
                }
            }
        }
    }

    fun onOldPasswordChange(v: String) = _password.update { it.copy(oldPassword = v, oldError = null) }
    fun onNewPasswordChange(v: String) = _password.update { it.copy(newPassword = v, newError = null) }

    // REQ-PRF-06 dan REQ-PRF-07
    fun changePassword() {
        val p = _password.value
        val oldError = if (p.oldPassword.isEmpty()) "Password lama wajib diisi" else null
        val newError = when {
            p.newPassword.isEmpty() -> "Password baru wajib diisi"
            p.newPassword.length < 8 -> "Password baru minimal 8 karakter"
            else -> null
        }
        if (oldError != null || newError != null) {
            _password.update { it.copy(oldError = oldError, newError = newError) }
            return
        }

        viewModelScope.launch {
            _password.update { it.copy(isSaving = true) }
            when (val result = profileRepository.changePassword(p.oldPassword, p.newPassword)) {
                is ApiResult.Success -> {
                    _password.value = PasswordState()
                    _events.emit(ProfileEvent.Message("Password berhasil diganti"))
                }
                is ApiResult.Error -> {
                    _password.update {
                        it.copy(
                            isSaving = false,
                            oldError = if (result.code == 400) result.message else null
                        )
                    }
                    _events.emit(ProfileEvent.Message(result.message))
                }
            }
        }
    }

    // REQ-LGO-01 sampai REQ-LGO-03
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _events.emit(ProfileEvent.LoggedOut)
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                ProfileViewModel(
                    ProfileRepository(container.api),
                    AuthRepository(container.api, container.tokenStore),
                    container.tokenStore
                )
            }
        }
    }
}