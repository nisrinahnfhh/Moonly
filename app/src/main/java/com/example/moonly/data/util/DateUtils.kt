package com.example.moonly.util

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