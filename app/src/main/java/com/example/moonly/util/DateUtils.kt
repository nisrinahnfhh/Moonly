package com.example.moonly.util

import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun todayString(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun millisToDateString(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))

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