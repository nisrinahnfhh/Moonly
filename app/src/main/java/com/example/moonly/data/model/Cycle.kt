package com.example.moonly.data.model

import com.google.gson.annotations.SerializedName

data class Cycle(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    @SerializedName("flow_intensity") val flowIntensity: String?,
    val notes: String?,
    @SerializedName("period_duration") val periodDuration: Int?,
    @SerializedName("cycle_length") val cycleLength: Int?
)

data class CycleRequest(
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    @SerializedName("flow_intensity") val flowIntensity: String?,
    val notes: String?
)