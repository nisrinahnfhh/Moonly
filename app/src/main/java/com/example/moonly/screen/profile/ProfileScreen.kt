package com.example.moonly.screen.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.screen.components.ConfirmDialog
import com.example.moonly.screen.components.DateField
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.screen.components.MoonlyTextField
import com.example.moonly.screen.components.PasswordField
import com.example.moonly.screen.components.PrimaryButton
import com.example.moonly.viewmodel.ProfileEvent
import com.example.moonly.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onOpenSymptoms: () -> Unit,
    onOpenExport: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()
    val password by viewModel.password.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var confirmLogout by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ProfileEvent.Message -> snackbar.showSnackbar(event.text)
                ProfileEvent.LoggedOut -> onLoggedOut()
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Profil") }) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when {
            state.isLoading -> LoadingBox(Modifier.padding(padding))
            state.loadError != null -> ErrorState(
                message = state.loadError ?: "",
                onRetry = { viewModel.load() },
                modifier = Modifier.padding(padding)
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Data Pribadi",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                MoonlyTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    label = "Nama",
                    error = state.nameError,
                    enabled = !state.isSaving
                )
                MoonlyTextField(
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    label = "Email",
                    error = state.emailError,
                    keyboardType = KeyboardType.Email,
                    enabled = !state.isSaving
                )
                DateField(
                    value = state.birthDate,
                    onDateSelected = viewModel::onBirthDateChange,
                    label = "Tanggal lahir",
                    error = state.birthDateError
                )
                MoonlyTextField(
                    value = state.avgCycle,
                    onValueChange = viewModel::onAvgCycleChange,
                    label = "Rata-rata panjang siklus (hari)",
                    error = state.avgCycleError,
                    keyboardType = KeyboardType.Number,
                    enabled = !state.isSaving
                )
                MoonlyTextField(
                    value = state.avgPeriod,
                    onValueChange = viewModel::onAvgPeriodChange,
                    label = "Rata-rata durasi haid (hari)",
                    error = state.avgPeriodError,
                    keyboardType = KeyboardType.Number,
                    enabled = !state.isSaving
                )
                PrimaryButton(
                    text = "Simpan perubahan",
                    isLoading = state.isSaving,
                    onClick = { viewModel.save() }
                )

                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Ganti Password",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        PasswordField(
                            value = password.oldPassword,
                            onValueChange = viewModel::onOldPasswordChange,
                            label = "Password lama",
                            error = password.oldError,
                            enabled = !password.isSaving
                        )
                        PasswordField(
                            value = password.newPassword,
                            onValueChange = viewModel::onNewPasswordChange,
                            label = "Password baru (minimal 8 karakter)",
                            error = password.newError,
                            enabled = !password.isSaving
                        )
                        PrimaryButton(
                            text = "Ganti password",
                            isLoading = password.isSaving,
                            onClick = { viewModel.changePassword() }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenSymptoms,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) { Text("Kelola Gejala Kustom") }
                OutlinedButton(
                    onClick = onOpenExport,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) { Text("Ekspor Laporan dan Berkas CSV") }

                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = { confirmLogout = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Keluar", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (confirmLogout) {
        ConfirmDialog(
            title = "Keluar dari akun?",
            message = "Kamu perlu masuk lagi untuk memakai Moonly.",
            confirmText = "Keluar",
            onConfirm = {
                confirmLogout = false
                viewModel.logout()
            },
            onDismiss = { confirmLogout = false }
        )
    }
}