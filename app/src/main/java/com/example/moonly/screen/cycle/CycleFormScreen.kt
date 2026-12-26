package com.example.moonly.screen.cycle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.screen.components.DateField
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.screen.components.PrimaryButton
import com.example.moonly.viewmodel.CycleFormEvent
import com.example.moonly.viewmodel.CycleFormViewModel

private val FLOW_OPTIONS = listOf("Sedikit", "Sedang", "Banyak")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CycleFormScreen(
    cycleId: Int?,
    onBack: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: CycleFormViewModel = viewModel(factory = CycleFormViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(cycleId) { viewModel.load(cycleId) }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                CycleFormEvent.Saved -> onBack()
                is CycleFormEvent.Message -> snackbar.showSnackbar(event.text)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (cycleId == null) "Catat Siklus" else "Ubah Siklus") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (state.isLoading) {
            LoadingBox(Modifier.padding(padding))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateField(
                    value = state.startDate,
                    onDateSelected = viewModel::onStartChange,
                    label = "Tanggal mulai haid",
                    error = state.startError
                )
                DateField(
                    value = state.endDate,
                    onDateSelected = viewModel::onEndChange,
                    label = "Tanggal selesai haid",
                    error = state.endError
                )

                Text(
                    text = "Intensitas aliran (opsional)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FLOW_OPTIONS.forEach { option ->
                        FilterChip(
                            selected = state.flow == option,
                            onClick = {
                                viewModel.onFlowChange(if (state.flow == option) "" else option)
                            },
                            label = { Text(option) }
                        )
                    }
                }

                OutlinedTextField(
                    value = state.notes,
                    onValueChange = viewModel::onNotesChange,
                    label = { Text("Catatan (opsional)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                state.formError?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(Modifier.height(8.dp))
                PrimaryButton(
                    text = "Simpan",
                    isLoading = state.isSaving,
                    onClick = { viewModel.save(cycleId) }
                )
            }
        }
    }
}