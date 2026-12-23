package com.example.moonly.data.model

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val name: String,
    val email: String,
    @SerializedName("birth_date") val birthDate: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    val refreshToken: String
)

data class RefreshResponse(
    val accessToken: String
)

data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserProfile
)

data class UserProfile(
    val id: Int,
    val name: String,
    val email: String,
    @SerializedName("birth_date") val birthDate: String?,
    @SerializedName("avg_cycle_length") val avgCycleLength: Int?,
    @SerializedName("avg_period_length") val avgPeriodLength: Int?
)

data class ProfileRequest(
    val name: String,
    val email: String,
    @SerializedName("birth_date") val birthDate: String,
    @SerializedName("avg_cycle_length") val avgCycleLength: Int?,
    @SerializedName("avg_period_length") val avgPeriodLength: Int?
)

data class PasswordRequest(
    @SerializedName("old_password") val oldPassword: String,
    @SerializedName("new_password") val newPassword: String
)

data class MessageResponse(
    val message: String?
)

data class CreatedResponse(
    val id: Int?,
    val message: String?
)