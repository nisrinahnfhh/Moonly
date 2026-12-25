package com.example.moonly.screen.log

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.screen.components.DateField
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.screen.components.PrimaryButton
import com.example.moonly.viewmodel.LogFormEvent
import com.example.moonly.viewmodel.LogFormViewModel

private val MOODS = listOf("Senang", "Biasa", "Sedih", "Cemas")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogFormScreen(
    logId: Int?,
    presetDate: String?,
    onBack: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: LogFormViewModel = viewModel(factory = LogFormViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(logId, presetDate) { viewModel.load(logId, presetDate) }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                LogFormEvent.Saved -> onBack()
                is LogFormEvent.Message -> snackbar.showSnackbar(event.text)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (logId == null) "Isi Log Harian" else "Ubah Log Harian") },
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
                    value = state.logDate,
                    onDateSelected = viewModel::onDateChange,
                    label = "Tanggal",
                    error = state.dateError
                )

                SectionLabel("Mood")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MOODS.forEach { mood ->
                        FilterChip(
                            selected = state.mood == mood,
                            onClick = { viewModel.onMoodChange(mood) },
                            label = { Text(mood) }
                        )
                    }
                }

                SectionLabel("Tingkat nyeri (0 sampai 10)")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (0..10).forEach { level ->
                        FilterChip(
                            selected = state.painLevel == level,
                            onClick = {
                                viewModel.onPainChange(if (state.painLevel == level) null else level)
                            },
                            label = { Text("$level") }
                        )
                    }
                }
                state.painError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Kram", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = state.cramp, onCheckedChange = viewModel::onCrampChange)
                }

                SectionLabel("Gejala")
                if (state.symptoms.isEmpty()) {
                    Text(
                        text = "Belum ada gejala. Tambahkan lewat tombol Gejala di halaman Log.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.symptoms.forEach { symptom ->
                            FilterChip(
                                selected = symptom.id in state.selectedIds,
                                onClick = { viewModel.toggleSymptom(symptom.id) },
                                label = { Text(symptom.name) }
                            )
                        }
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
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(8.dp))
                PrimaryButton(
                    text = "Simpan",
                    isLoading = state.isSaving,
                    onClick = { viewModel.save(logId) }
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}