package com.example.moonly.screen.symptom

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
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
import com.example.moonly.model.Symptom
import com.example.moonly.screen.components.ConfirmDialog
import com.example.moonly.screen.components.EmptyState
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.screen.components.MoonlyTextField
import com.example.moonly.viewmodel.SymptomViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymptomListScreen(onBack: () -> Unit) {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: SymptomViewModel = viewModel(factory = SymptomViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()
    val dialog by viewModel.dialog.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var pendingDelete by remember { mutableStateOf<Symptom?>(null) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(Unit) { viewModel.events.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gejala Kustom") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.openAdd() }) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah gejala")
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
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MoonlyTextField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    label = "Cari nama gejala"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { viewModel.search() }, modifier = Modifier.weight(1f)) {
                        Text("Cari")
                    }
                    OutlinedButton(onClick = { viewModel.resetSearch() }, modifier = Modifier.weight(1f)) {
                        Text("Reset")
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when {
                    state.isLoading -> LoadingBox()
                    state.error != null -> ErrorState(
                        message = state.error ?: "",
                        onRetry = { viewModel.load() }
                    )
                    state.symptoms.isEmpty() -> EmptyState(
                        title = if (state.isFiltered) "Data tidak ditemukan" else "Belum ada gejala",
                        message = if (state.isFiltered) {
                            "Tidak ada gejala dengan nama tersebut."
                        } else {
                            "Ketuk tombol + untuk menambah gejala."
                        }
                    )
                    else -> LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.symptoms, key = { it.id }) { symptom ->
                            SymptomItem(
                                symptom = symptom,
                                onEdit = { viewModel.openEdit(symptom) },
                                onDelete = { pendingDelete = symptom }
                            )
                        }
                    }
                }
            }
        }
    }

    dialog?.let { d ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissDialog() },
            title = { Text(if (d.id == null) "Tambah Gejala" else "Ubah Gejala") },
            text = {
                MoonlyTextField(
                    value = d.name,
                    onValueChange = viewModel::onNameChange,
                    label = "Nama gejala",
                    error = d.error,
                    enabled = !d.isSaving
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.save() }, enabled = !d.isSaving) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDialog() }) { Text("Batal") }
            }
        )
    }

    pendingDelete?.let { symptom ->
        ConfirmDialog(
            title = "Hapus gejala?",
            message = "Gejala \"${symptom.name}\" akan dihapus. Gejala ini juga dilepas dari semua log harian yang memakainya, sedangkan lognya tetap tersimpan.",
            onConfirm = {
                viewModel.delete(symptom.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun SymptomItem(symptom: Symptom, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = symptom.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Ubah gejala")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Hapus gejala",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}