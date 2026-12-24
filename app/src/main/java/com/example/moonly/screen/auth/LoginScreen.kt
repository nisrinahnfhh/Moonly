package com.example.moonly.screen.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.screen.components.MoonlyTextField
import com.example.moonly.screen.components.PasswordField
import com.example.moonly.screen.components.PrimaryButton
import com.example.moonly.viewmodel.AuthEvent
import com.example.moonly.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onGoToRegister: () -> Unit,
    infoMessage: String?,
    onInfoShown: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: AuthViewModel = viewModel(factory = AuthViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(infoMessage) {
        if (infoMessage != null) {
            onInfoShown()
            snackbar.showSnackbar(infoMessage)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                AuthEvent.LoginSuccess -> onLoginSuccess()
                AuthEvent.RegisterSuccess -> Unit
                is AuthEvent.Message -> snackbar.showSnackbar(event.text)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Moonly",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Pantau siklus dan gejala harianmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(32.dp))

            MoonlyTextField(
                value = email,
                onValueChange = { email = it; viewModel.clearErrors() },
                label = "Email",
                error = state.emailError,
                keyboardType = KeyboardType.Email,
                enabled = !state.isLoading
            )
            Spacer(Modifier.height(8.dp))
            PasswordField(
                value = password,
                onValueChange = { password = it; viewModel.clearErrors() },
                label = "Kata sandi",
                error = state.passwordError,
                enabled = !state.isLoading
            )
            Spacer(Modifier.height(16.dp))

            PrimaryButton(
                text = "Masuk",
                isLoading = state.isLoading,
                onClick = { viewModel.login(email, password) }
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onGoToRegister, enabled = !state.isLoading) {
                Text("Belum punya akun? Daftar")
            }
        }
    }
}