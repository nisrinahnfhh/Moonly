package com.example.moonly.util

import android.content.Context
import com.example.moonly.model.Cycle
import com.example.moonly.model.DailyLog
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    private const val BOM = "\uFEFF"
    private const val FOLDER = "exports"

    // Folder khusus aplikasi, tidak membutuhkan izin penyimpanan (REQ-EXP-02)
    private fun exportDir(context: Context): File {
        val base = context.getExternalFilesDir(FOLDER) ?: File(context.filesDir, FOLDER)
        if (!base.exists()) base.mkdirs()
        return base
    }

    // REQ-EXP-01: ekspor data siklus dan log harian ke satu file CSV
    fun export(context: Context, cycles: List<Cycle>, logs: List<DailyLog>): File {
        val now = Date()
        val fileName = "moonly_laporan_" +
                SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(now) + ".csv"
        val file = File(exportDir(context), fileName)

        val sb = StringBuilder()
        sb.append(BOM)
        sb.appendLine("Laporan Moonly")
        sb.appendLine("Dibuat," + SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(now))
        sb.appendLine()

        sb.appendLine("SIKLUS")
        sb.appendLine(
            row(
                "Tanggal Mulai", "Tanggal Selesai", "Durasi Haid (hari)",
                "Panjang Siklus (hari)", "Intensitas Aliran", "Catatan"
            )
        )
        cycles.sortedBy { it.startDate }.forEach { c ->
            sb.appendLine(
                row(
                    c.startDate,
                    c.endDate,
                    c.periodDuration?.toString() ?: "",
                    c.cycleLength?.toString() ?: "",
                    c.flowIntensity ?: "",
                    c.notes ?: ""
                )
            )
        }
        sb.appendLine()

        sb.appendLine("LOG HARIAN")
        sb.appendLine(row("Tanggal", "Mood", "Tingkat Nyeri", "Kram", "Gejala", "Catatan"))
        logs.sortedBy { it.logDate }.forEach { l ->
            sb.appendLine(
                row(
                    l.logDate,
                    l.mood ?: "",
                    l.painLevel?.toString() ?: "",
                    when (l.cramp) {
                        true -> "Ya"
                        false -> "Tidak"
                        null -> ""
                    },
                    l.symptoms?.joinToString("; ") { it.name } ?: "",
                    l.notes ?: ""
                )
            )
        }

        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    // REQ-EXP-03 dan REQ-PRF-10: daftar berkas, bisa dicari berdasarkan nama
    fun listFiles(context: Context, query: String = ""): List<File> {
        val files = exportDir(context).listFiles { f -> f.isFile && f.name.endsWith(".csv") }
            ?: return emptyList()
        return files
            .filter { query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) }
            .sortedByDescending { it.lastModified() }
    }

    // REQ-EXP-03: baca kembali isi berkas
    fun readText(file: File): String =
        file.readText(Charsets.UTF_8).removePrefix(BOM)

    private fun row(vararg fields: String): String =
        fields.joinToString(",") { escape(it) }

    // Isi yang mengandung koma, tanda kutip, atau baris baru dibungkus tanda kutip
    private fun escape(value: String): String {
        val needsQuote = value.contains(',') || value.contains('"') ||
                value.contains('\n') || value.contains('\r')
        val safe = value.replace("\"", "\"\"")
        return if (needsQuote) "\"$safe\"" else safe
    }
}