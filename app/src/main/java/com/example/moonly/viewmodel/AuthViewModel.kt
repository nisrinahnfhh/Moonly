package com.example.moonly.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.repository.AuthRepository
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

data class AuthUiState(
    val isLoading: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val birthDateError: String? = null,
    val passwordError: String? = null
)

sealed interface AuthEvent {
    data object LoginSuccess : AuthEvent
    data object RegisterSuccess : AuthEvent
    data class Message(val text: String) : AuthEvent
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AuthEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<AuthEvent> = _events.asSharedFlow()

    fun clearErrors() {
        _uiState.update {
            it.copy(nameError = null, emailError = null, birthDateError = null, passwordError = null)
        }
    }

    // REQ-LGN-01, REQ-LGN-02, REQ-LGN-06
    fun login(email: String, password: String) {
        val emailError = if (email.isBlank()) "Email wajib diisi" else null
        val passwordError = if (password.isEmpty()) "Password wajib diisi" else null
        if (emailError != null || passwordError != null) {
            _uiState.value = AuthUiState(emailError = emailError, passwordError = passwordError)
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = repository.login(email, password)) {
                is ApiResult.Success -> {
                    _uiState.value = AuthUiState()
                    _events.emit(AuthEvent.LoginSuccess)
                }
                is ApiResult.Error -> {
                    _uiState.value = AuthUiState()
                    _events.emit(AuthEvent.Message(result.message))
                }
            }
        }
    }

    // REQ-REG-01 sampai REQ-REG-05
    fun register(name: String, email: String, birthDate: String, password: String) {
        val nameError = if (name.isBlank()) "Nama wajib diisi" else null
        val emailError = when {
            email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email tidak valid"
            else -> null
        }
        val birthDateError = when {
            birthDate.isBlank() -> "Tanggal lahir wajib diisi"
            birthDate > todayString() -> "Tanggal lahir tidak boleh di masa depan"
            else -> null
        }
        val passwordError = when {
            password.isEmpty() -> "Password wajib diisi"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }

        if (nameError != null || emailError != null || birthDateError != null || passwordError != null) {
            _uiState.value = AuthUiState(
                nameError = nameError,
                emailError = emailError,
                birthDateError = birthDateError,
                passwordError = passwordError
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val result = repository.register(name, email, birthDate, password)) {
                is ApiResult.Success -> {
                    _uiState.value = AuthUiState()
                    _events.emit(AuthEvent.RegisterSuccess)
                }
                is ApiResult.Error -> {
                    _uiState.value = if (result.code == 409) {
                        AuthUiState(emailError = result.message)
                    } else {
                        AuthUiState()
                    }
                    _events.emit(AuthEvent.Message(result.message))
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                AuthViewModel(AuthRepository(container.api, container.tokenStore))
            }
        }
    }
}