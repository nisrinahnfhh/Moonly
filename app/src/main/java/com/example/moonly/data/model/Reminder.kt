package com.example.moonly.data.model

import com.google.gson.annotations.SerializedName

data class Reminder(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val title: String,
    val type: String,
    @SerializedName("remind_at") val remindAt: String,
    @SerializedName("is_active") val isActive: Boolean
)

data class ReminderRequest(
    val title: String,
    val type: String,
    @SerializedName("remind_at") val remindAt: String,
    @SerializedName("is_active") val isActive: Boolean
)