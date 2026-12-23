package com.example.moonly.data.repository

import com.example.moonly.data.local.TokenStore
import com.example.moonly.data.model.LoginRequest
import com.example.moonly.data.model.LoginResponse
import com.example.moonly.data.model.MessageResponse
import com.example.moonly.data.model.RefreshRequest
import com.example.moonly.data.model.RegisterRequest
import com.example.moonly.data.remote.ApiService
import com.example.moonly.util.ApiResult
import com.example.moonly.util.safeApiCall
import kotlinx.coroutines.flow.first

class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {

    suspend fun login(email: String, password: String): ApiResult<LoginResponse> {
        val result = safeApiCall {
            api.login(LoginRequest(email.trim().lowercase(), password))
        }
        if (result is ApiResult.Success) {
            val data = result.data
            tokenStore.saveSession(
                data.accessToken,
                data.refreshToken,
                data.user.name,
                data.user.email
            )
        }
        return result
    }

    suspend fun register(
        name: String,
        email: String,
        birthDate: String,
        password: String
    ): ApiResult<MessageResponse> {
        return safeApiCall {
            api.register(
                RegisterRequest(name.trim(), email.trim().lowercase(), birthDate, password)
            )
        }
    }

    suspend fun logout() {
        val refresh = tokenStore.refreshToken.first()
        if (!refresh.isNullOrEmpty()) {
            safeApiCall { api.logout(RefreshRequest(refresh)) }
        }
        tokenStore.clear()
    }
}