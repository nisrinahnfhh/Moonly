package com.example.moonly.screen.navigation

object Routes {
    // Autentikasi
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Menu utama (bottom navigation)
    const val HOME = "home"
    const val CYCLES = "cycles"
    const val LOGS = "logs"
    const val REMINDERS = "reminders"
    const val PROFILE = "profile"

    // Layar tambahan
    const val SYMPTOMS = "symptoms"
    const val EXPORTS = "exports"
    const val CALENDAR = "calendar"
    const val STATS = "stats"

    // Form siklus: id -1 berarti tambah baru
    const val CYCLE_FORM = "cycle_form/{cycleId}"
    fun cycleForm(id: Int? = null) = "cycle_form/${id ?: -1}"

    // Form log harian: id -1 berarti tambah baru, tanggal opsional
    const val LOG_FORM = "log_form/{logId}?date={date}"
    fun logForm(id: Int? = null, date: String? = null) = "log_form/${id ?: -1}?date=${date ?: ""}"
}