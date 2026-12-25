package com.example.moonly.screen.log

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.model.DailyLog
import com.example.moonly.screen.components.ConfirmDialog
import com.example.moonly.screen.components.DateField
import com.example.moonly.screen.components.DropdownField
import com.example.moonly.screen.components.EmptyState
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.util.formatDisplay
import com.example.moonly.viewmodel.LogViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogListScreen(
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    onOpenSymptoms: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: LogViewModel = viewModel(factory = LogViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var pendingDelete by remember { mutableStateOf<DailyLog?>(null) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(Unit) { viewModel.events.collect { snackbar.showSnackbar(it) } }

    val symptomOptions = listOf("Semua gejala") + state.symptoms.map { it.name }
    val selectedSymptomName = state.filterSymptomId?.let { id ->
        state.symptoms.firstOrNull { it.id == id }?.name
    } ?: ""

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log Harian") },
                actions = { TextButton(onClick = onOpenSymptoms) { Text("Gejala") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah log")
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateField(
                    value = state.filterDate,
                    onDateSelected = viewModel::setFilterDate,
                    label = "Cari berdasarkan tanggal"
                )
                DropdownField(
                    label = "Cari berdasarkan gejala",
                    value = selectedSymptomName,
                    options = symptomOptions,
                    onSelected = { index ->
                        viewModel.setFilterSymptom(
                            if (index == 0) null else state.symptoms[index - 1].id
                        )
                    }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { viewModel.search() }, modifier = Modifier.weight(1f)) {
                        Text("Cari")
                    }
                    OutlinedButton(onClick = { viewModel.resetFilter() }, modifier = Modifier.weight(1f)) {
                        Text("Reset")
                    }
                }
                state.filterError?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when {
                    state.isLoading -> LoadingBox()
                    state.error != null -> ErrorState(
                        message = state.error ?: "",
                        onRetry = { viewModel.load() }
                    )
                    state.logs.isEmpty() -> EmptyState(
                        title = if (state.isFiltered) "Data tidak ditemukan" else "Belum ada log",
                        message = if (state.isFiltered) {
                            "Tidak ada log yang sesuai dengan kriteria."
                        } else {
                            "Ketuk tombol + untuk mengisi log harian pertamamu."
                        }
                    )
                    else -> LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.logs, key = { it.id }) { log ->
                            LogItem(
                                log = log,
                                onEdit = { onEdit(log.id) },
                                onDelete = { pendingDelete = log }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { log ->
        ConfirmDialog(
            title = "Hapus log?",
            message = "Log tanggal ${formatDisplay(log.logDate)} akan dihapus beserta relasi gejalanya.",
            onConfirm = {
                viewModel.delete(log.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun LogItem(log: DailyLog, onEdit: () -> Unit, onDelete: () -> Unit) {
    val summary = buildList {
        log.mood?.takeIf { it.isNotBlank() }?.let { add("Mood: $it") }
        log.painLevel?.let { add("Nyeri: $it/10") }
        if (log.cramp == true) add("Kram")
    }.joinToString("  |  ")
    val symptoms = log.symptoms?.joinToString(", ") { it.name }.orEmpty()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatDisplay(log.logDate),
                    style = MaterialTheme.typography.titleMedium
                )
                if (summary.isNotBlank()) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (symptoms.isNotBlank()) {
                    Text(
                        text = "Gejala: $symptoms",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!log.notes.isNullOrBlank()) {
                    Text(
                        text = log.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Ubah log")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Hapus log",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}