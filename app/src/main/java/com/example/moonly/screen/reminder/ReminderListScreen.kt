package com.example.moonly.screen.reminder

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.moonly.model.Reminder
import com.example.moonly.screen.components.EmptyState
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.screen.components.MoonlyTextField
import com.example.moonly.util.formatDateTimeDisplay
import com.example.moonly.viewmodel.ReminderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderListScreen() {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: ReminderViewModel = viewModel(factory = ReminderViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()
    val edit by viewModel.edit.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(Unit) { viewModel.events.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Pengingat") }) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Text(
                text = "Pengingat disimpan sebagai data dan ditampilkan pada daftar ini, tanpa notifikasi di luar aplikasi.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Box(modifier = Modifier.weight(1f)) {
                when {
                    state.isLoading -> LoadingBox()
                    state.error != null -> ErrorState(
                        message = state.error ?: "",
                        onRetry = { viewModel.load() }
                    )
                    state.reminders.isEmpty() -> EmptyState(
                        title = "Belum ada pengingat",
                        message = "Pengingat bawaan dibuat otomatis saat kamu mendaftar."
                    )
                    else -> LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.reminders, key = { it.id }) { reminder ->
                            ReminderItem(
                                reminder = reminder,
                                onToggle = { viewModel.toggleActive(reminder) },
                                onEdit = { viewModel.openEdit(reminder) }
                            )
                        }
                    }
                }
            }
        }
    }

    edit?.let { e ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissEdit() },
            title = { Text("Ubah Pengingat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MoonlyTextField(
                        value = e.title,
                        onValueChange = viewModel::onTitleChange,
                        label = "Judul",
                        error = e.titleError,
                        enabled = !e.isSaving
                    )
                    MoonlyTextField(
                        value = e.type,
                        onValueChange = viewModel::onTypeChange,
                        label = "Jenis",
                        error = e.typeError,
                        enabled = !e.isSaving
                    )
                    MoonlyTextField(
                        value = e.date,
                        onValueChange = viewModel::onDateChange,
                        label = "Tanggal (YYYY-MM-DD)",
                        error = e.dateError,
                        enabled = !e.isSaving
                    )
                    MoonlyTextField(
                        value = e.time,
                        onValueChange = viewModel::onTimeChange,
                        label = "Jam (HH:mm)",
                        error = e.timeError,
                        enabled = !e.isSaving
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Aktif")
                        Switch(checked = e.isActive, onCheckedChange = viewModel::onActiveChange)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.save() }, enabled = !e.isSaving) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissEdit() }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun ReminderItem(
    reminder: Reminder,
    onToggle: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = reminder.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = formatDateTimeDisplay(reminder.remindAt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Jenis: ${reminder.type}  |  ${if (reminder.isActive) "Aktif" else "Nonaktif"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = reminder.isActive, onCheckedChange = { onToggle() })
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Ubah pengingat")
            }
        }
    }
}