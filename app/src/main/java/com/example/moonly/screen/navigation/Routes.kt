package com.example.moonly.screen.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val CYCLES = "cycles"
    const val LOGS = "logs"
    const val REMINDERS = "reminders"
    const val PROFILE = "profile"
    const val SYMPTOMS = "symptoms"
    const val EXPORTS = "exports"

    const val CYCLE_FORM = "cycle_form/{cycleId}"
    fun cycleForm(id: Int? = null) = "cycle_form/${id ?: -1}"

    const val LOG_FORM = "log_form/{logId}?date={date}"
    fun logForm(id: Int? = null, date: String? = null) = "log_form/${id ?: -1}?date=${date ?: ""}"
}