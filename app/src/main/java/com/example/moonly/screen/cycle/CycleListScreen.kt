package com.example.moonly.screen.cycle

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
import com.example.moonly.model.Cycle
import com.example.moonly.screen.components.ConfirmDialog
import com.example.moonly.screen.components.DropdownField
import com.example.moonly.screen.components.EmptyState
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.util.MONTH_NAMES
import com.example.moonly.util.formatDisplay
import com.example.moonly.util.todayString
import com.example.moonly.viewmodel.CycleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CycleListScreen(
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit
) {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: CycleViewModel = viewModel(factory = CycleViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var pendingDelete by remember { mutableStateOf<Cycle?>(null) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(Unit) { viewModel.events.collect { snackbar.showSnackbar(it) } }

    val thisYear = todayString().take(4).toInt()
    val years = (thisYear downTo thisYear - 5).toList()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Riwayat Siklus") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah siklus")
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DropdownField(
                        label = "Bulan",
                        value = state.filterMonth?.let { MONTH_NAMES[it - 1] } ?: "",
                        options = MONTH_NAMES,
                        onSelected = { viewModel.setMonth(it + 1) },
                        modifier = Modifier.weight(1f)
                    )
                    DropdownField(
                        label = "Tahun",
                        value = state.filterYear?.toString() ?: "",
                        options = years.map { it.toString() },
                        onSelected = { viewModel.setYear(years[it]) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { viewModel.search() },
                        modifier = Modifier.weight(1f)
                    ) { Text("Cari") }
                    OutlinedButton(
                        onClick = { viewModel.resetFilter() },
                        modifier = Modifier.weight(1f)
                    ) { Text("Reset") }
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
                    state.cycles.isEmpty() -> EmptyState(
                        title = if (state.isFiltered) "Data tidak ditemukan" else "Belum ada data siklus",
                        message = if (state.isFiltered) {
                            "Tidak ada siklus pada bulan dan tahun yang dipilih."
                        } else {
                            "Ketuk tombol + untuk mencatat siklus pertamamu."
                        }
                    )
                    else -> LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.cycles, key = { it.id }) { cycle ->
                            CycleItem(
                                cycle = cycle,
                                onEdit = { onEdit(cycle.id) },
                                onDelete = { pendingDelete = cycle }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { cycle ->
        ConfirmDialog(
            title = "Hapus siklus?",
            message = "Siklus ${formatDisplay(cycle.startDate)} - ${formatDisplay(cycle.endDate)} akan dihapus.",
            onConfirm = {
                viewModel.delete(cycle.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun CycleItem(
    cycle: Cycle,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
                    text = "${formatDisplay(cycle.startDate)} - ${formatDisplay(cycle.endDate)}",
                    style = MaterialTheme.typography.titleMedium
                )
                cycle.periodDuration?.let {
                    Text(
                        text = "Durasi haid: $it hari",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                cycle.cycleLength?.let {
                    Text(
                        text = "Panjang siklus: $it hari",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!cycle.flowIntensity.isNullOrBlank()) {
                    Text(
                        text = "Aliran: ${cycle.flowIntensity}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!cycle.notes.isNullOrBlank()) {
                    Text(
                        text = cycle.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Ubah siklus")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Hapus siklus",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}