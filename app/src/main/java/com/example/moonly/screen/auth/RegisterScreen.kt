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
import com.example.moonly.screen.components.DateField
import com.example.moonly.screen.components.MoonlyTextField
import com.example.moonly.screen.components.PasswordField
import com.example.moonly.screen.components.PrimaryButton
import com.example.moonly.viewmodel.AuthEvent
import com.example.moonly.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: AuthViewModel = viewModel(factory = AuthViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var birthDate by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                AuthEvent.RegisterSuccess -> onRegisterSuccess()
                AuthEvent.LoginSuccess -> Unit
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
                .padding(horizontal = 28.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Buat Akun",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Isi data berikut untuk mulai memakai Moonly.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(24.dp))

            MoonlyTextField(
                value = name,
                onValueChange = { name = it; viewModel.clearErrors() },
                label = "Nama",
                error = state.nameError,
                enabled = !state.isLoading
            )
            Spacer(Modifier.height(8.dp))
            MoonlyTextField(
                value = email,
                onValueChange = { email = it; viewModel.clearErrors() },
                label = "Email",
                error = state.emailError,
                keyboardType = KeyboardType.Email,
                enabled = !state.isLoading
            )
            Spacer(Modifier.height(8.dp))
            DateField(
                value = birthDate,
                onDateSelected = { birthDate = it; viewModel.clearErrors() },
                label = "Tanggal lahir",
                error = state.birthDateError
            )
            Spacer(Modifier.height(8.dp))
            PasswordField(
                value = password,
                onValueChange = { password = it; viewModel.clearErrors() },
                label = "Kata sandi (minimal 8 karakter)",
                error = state.passwordError,
                enabled = !state.isLoading
            )
            Spacer(Modifier.height(16.dp))

            PrimaryButton(
                text = "Daftar",
                isLoading = state.isLoading,
                onClick = { viewModel.register(name, email, birthDate, password) }
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onBack, enabled = !state.isLoading) {
                Text("Sudah punya akun? Masuk")
            }
        }
    }
}