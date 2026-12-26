package com.example.moonly.screen.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moonly.MoonlyApp
import com.example.moonly.screen.components.EmptyState
import com.example.moonly.screen.components.ErrorState
import com.example.moonly.screen.components.LoadingBox
import com.example.moonly.screen.components.PrimaryButton
import com.example.moonly.util.Prediction
import com.example.moonly.util.formatDisplay
import com.example.moonly.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onAddCycle: () -> Unit,
    onOpenLog: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenStats: () -> Unit
) {
    val container = (LocalContext.current.applicationContext as MoonlyApp).container
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(container))
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        when {
            state.isLoading -> LoadingBox(Modifier.padding(padding))
            state.error != null -> ErrorState(
                message = state.error ?: "",
                onRetry = { viewModel.load() },
                modifier = Modifier.padding(padding)
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Halo, ${state.name}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                val prediction = state.prediction
                if (prediction == null) {
                    EmptyState(
                        title = "Belum ada data siklus",
                        message = "Catat siklus pertamamu untuk melihat prediksi haid dan masa subur."
                    )
                } else {
                    PredictionContent(
                        prediction = prediction,
                        lastCycleText = state.lastCycle?.let {
                            "${formatDisplay(it.startDate)} - ${formatDisplay(it.endDate)}"
                        }
                    )
                }

                Spacer(Modifier.height(4.dp))
                PrimaryButton(text = "Catat siklus", onClick = onAddCycle)
                OutlinedButton(
                    onClick = onOpenLog,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) { Text("Isi log hari ini") }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onOpenCalendar,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) { Text("Kalender") }
                    OutlinedButton(
                        onClick = onOpenStats,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) { Text("Statistik") }
                }

                // REQ-PRD-04
                Text(
                    text = "Prediksi hanya estimasi dan bukan saran medis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PredictionContent(prediction: Prediction, lastCycleText: String?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = "Hari ini",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = "Hari ke-${prediction.cycleDay} siklus",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = "Fase: ${prediction.phase}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoCard(
            label = "Haid berikutnya",
            value = formatDisplay(prediction.nextPeriod),
            sub = when {
                prediction.daysUntilNext > 0 -> "dalam ${prediction.daysUntilNext} hari"
                prediction.daysUntilNext == 0 -> "hari ini"
                else -> "terlambat ${-prediction.daysUntilNext} hari"
            },
            modifier = Modifier.weight(1f)
        )
        InfoCard(
            label = "Rata-rata siklus",
            value = "${prediction.avgCycleLength} hari",
            modifier = Modifier.weight(1f)
        )
    }

    InfoCard(
        label = "Masa subur",
        value = "${formatDisplay(prediction.fertileStart)} - ${formatDisplay(prediction.fertileEnd)}",
        sub = "Ovulasi sekitar ${formatDisplay(prediction.ovulation)}",
        modifier = Modifier.fillMaxWidth()
    )

    if (lastCycleText != null) {
        InfoCard(
            label = "Siklus terakhir",
            value = lastCycleText,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun InfoCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    sub: String? = null
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (sub != null) {
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}