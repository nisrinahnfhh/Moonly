package com.example.moonly.repository

import com.example.moonly.model.MessageResponse
import com.example.moonly.model.PasswordRequest
import com.example.moonly.model.ProfileRequest
import com.example.moonly.model.UserProfile
import com.example.moonly.service.ApiService
import com.example.moonly.util.ApiResult
import com.example.moonly.util.safeApiCall

class ProfileRepository(private val api: ApiService) {

    suspend fun getProfile(): ApiResult<UserProfile> =
        safeApiCall { api.getProfile() }

    suspend fun updateProfile(request: ProfileRequest): ApiResult<MessageResponse> =
        safeApiCall { api.updateProfile(request) }

    suspend fun changePassword(oldPassword: String, newPassword: String): ApiResult<MessageResponse> =
        safeApiCall { api.changePassword(PasswordRequest(oldPassword, newPassword)) }
}