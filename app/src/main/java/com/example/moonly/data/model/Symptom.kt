package com.example.moonly.data.model

import com.google.gson.annotations.SerializedName

data class Symptom(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val name: String
)

data class SymptomRequest(
    val name: String
)