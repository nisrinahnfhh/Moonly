package com.example.moonly.util

import com.example.moonly.model.Cycle
import kotlin.math.roundToInt

data class Prediction(
    val nextPeriod: String,
    val ovulation: String,
    val fertileStart: String,
    val fertileEnd: String,
    val avgCycleLength: Int,
    val cycleDay: Int,
    val phase: String,
    val daysUntilNext: Int
)

object PredictionCalculator {

    private const val DEFAULT_CYCLE_LENGTH = 28

    // REQ-PRD-01 sampai REQ-PRD-03
    fun calculate(
        cycles: List<Cycle>,
        profileAvg: Int?,
        today: String = todayString()
    ): Prediction? {
        if (cycles.isEmpty()) return null

        val sorted = cycles.sortedBy { it.startDate }
        val last = sorted.last()

        // Panjang siklus = selisih tanggal mulai dua siklus berurutan.
        // Bila data kurang dari 2 siklus, pakai rata-rata dari profil.
        val rawAvg = if (sorted.size >= 2) {
            val lengths = sorted.zipWithNext { a, b -> daysBetween(a.startDate, b.startDate) }
            lengths.takeLast(3).average().roundToInt()
        } else {
            profileAvg ?: DEFAULT_CYCLE_LENGTH
        }
        val avg = rawAvg.coerceAtLeast(1)

        val nextPeriod = addDays(last.startDate, avg)
        val ovulation = addDays(nextPeriod, -14)
        val fertileStart = addDays(ovulation, -5)
        val fertileEnd = addDays(ovulation, 1)

        val phase = when {
            today >= last.startDate && today <= last.endDate -> "Menstruasi"
            today == ovulation -> "Ovulasi"
            today >= fertileStart && today <= fertileEnd -> "Masa subur"
            today < ovulation -> "Folikuler"
            else -> "Luteal"
        }

        return Prediction(
            nextPeriod = nextPeriod,
            ovulation = ovulation,
            fertileStart = fertileStart,
            fertileEnd = fertileEnd,
            avgCycleLength = avg,
            cycleDay = daysBetween(last.startDate, today) + 1,
            phase = phase,
            daysUntilNext = daysBetween(today, nextPeriod)
        )
    }
}