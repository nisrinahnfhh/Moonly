package com.example.moonly.data.remote

import com.example.moonly.data.local.TokenStore
import com.example.moonly.data.model.RefreshRequest
import com.example.moonly.util.SessionEvents
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val refreshApi: ApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.url.encodedPath.contains("/auth/")) return null
        if (responseCount(response) >= 2) return null

        synchronized(this) {
            val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ")
            val currentToken = runBlocking { tokenStore.accessToken.first() }

            // Token sudah diperbarui oleh request lain, cukup ulangi dengan token baru.
            if (!currentToken.isNullOrEmpty() && currentToken != sentToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshToken = runBlocking { tokenStore.refreshToken.first() }
            if (refreshToken.isNullOrEmpty()) {
                SessionEvents.expired.tryEmit(Unit)
                return null
            }

            val result = try {
                runBlocking { refreshApi.refresh(RefreshRequest(refreshToken)) }
            } catch (e: Exception) {
                return null // gagal jaringan: jangan hapus sesi
            }

            val body = result.body()
            if (result.isSuccessful && body != null) {
                runBlocking { tokenStore.saveAccessToken(body.accessToken) }
                return response.request.newBuilder()
                    .header("Authorization", "Bearer ${body.accessToken}")
                    .build()
            }

            // Refresh token kedaluwarsa atau dicabut: sesi berakhir.
            runBlocking { tokenStore.clear() }
            SessionEvents.expired.tryEmit(Unit)
            return null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}