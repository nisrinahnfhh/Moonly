package com.example.moonly.data.model

import com.google.gson.annotations.SerializedName

data class SymptomRef(
    val id: Int,
    val name: String
)

data class DailyLog(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("cycle_id") val cycleId: Int?,
    @SerializedName("log_date") val logDate: String,
    val mood: String?,
    @SerializedName("pain_level") val painLevel: Int?,
    val cramp: Boolean?,
    val notes: String?,
    val symptoms: List<SymptomRef>?
)

data class LogRequest(
    @SerializedName("log_date") val logDate: String,
    val mood: String?,
    @SerializedName("pain_level") val painLevel: Int?,
    val cramp: Boolean?,
    val notes: String?,
    @SerializedName("symptom_ids") val symptomIds: List<Int>
)