package com.example.moonly.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val DAY_MS = 24L * 60 * 60 * 1000

private val MONTHS_SHORT = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

val MONTH_NAMES = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

private fun utcFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}

private fun toMillis(date: String): Long = utcFormat().parse(date)!!.time

fun todayString(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun millisToDateString(millis: Long): String =
    utcFormat().format(Date(millis))

fun daysBetween(from: String, to: String): Int =
    ((toMillis(to) - toMillis(from)) / DAY_MS).toInt()

fun addDays(date: String, days: Int): String =
    millisToDateString(toMillis(date) + days * DAY_MS)

fun formatDisplay(date: String?): String {
    if (date.isNullOrBlank()) return "-"
    val p = date.take(10).split("-")
    if (p.size != 3) return date
    val month = p[1].toIntOrNull() ?: return date
    val day = p[2].toIntOrNull() ?: return date
    return "$day ${MONTHS_SHORT.getOrElse(month - 1) { p[1] }} ${p[0]}"
}

// ---------- Kalender bulanan ----------

fun daysInMonth(year: Int, month: Int): Int {
    val c = Calendar.getInstance()
    c.clear()
    c.set(year, month - 1, 1)
    return c.getActualMaximum(Calendar.DAY_OF_MONTH)
}

// Minggu dimulai hari Senin: Senin = 0 sampai Minggu = 6
fun firstDayOffset(year: Int, month: Int): Int {
    val c = Calendar.getInstance()
    c.clear()
    c.set(year, month - 1, 1)
    return (c.get(Calendar.DAY_OF_WEEK) + 5) % 7
}

fun dateString(year: Int, month: Int, day: Int): String =
    String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

// ---------- Pengingat (tanggal dan jam) ----------

private val ISO_PATTERNS = listOf("yyyy-MM-dd'T'HH:mm:ss.SSSX", "yyyy-MM-dd'T'HH:mm:ssX")

private fun parseIso(iso: String): Date? {
    for (pattern in ISO_PATTERNS) {
        try {
            return SimpleDateFormat(pattern, Locale.US).parse(iso)
        } catch (e: Exception) {
            // coba pola berikutnya
        }
    }
    return null
}

fun isoToLocalDate(iso: String): String =
    parseIso(iso)?.let { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(it) } ?: iso.take(10)

fun isoToLocalTime(iso: String): String =
    parseIso(iso)?.let { SimpleDateFormat("HH:mm", Locale.US).format(it) } ?: "00:00"

fun toIsoWithOffset(date: String, time: String): String {
    val d = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse("$date $time")!!
    return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(d)
}

fun formatDateTimeDisplay(iso: String): String =
    "${formatDisplay(isoToLocalDate(iso))}, ${isoToLocalTime(iso)}"

fun isValidDate(date: String): Boolean {
    if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(date)) return false
    return try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(date) != null
    } catch (e: Exception) {
        false
    }
}

fun isValidTime(time: String): Boolean =
    Regex("""([01]\d|2[0-3]):[0-5]\d""").matches(time)