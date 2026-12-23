package com.example.moonly.util

import com.example.moonly.data.model.MessageResponse
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

suspend fun <T> safeApiCall(call: suspend () -> Response<T>): ApiResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) ApiResult.Success(body)
            else ApiResult.Error("Respons server kosong", response.code())
        } else {
            ApiResult.Error(parseError(response.errorBody()?.string()), response.code())
        }
    } catch (e: IOException) {
        ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi dan pastikan backend menyala.")
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan")
    }
}

private fun parseError(json: String?): String {
    if (json.isNullOrBlank()) return "Terjadi kesalahan pada server"
    return try {
        Gson().fromJson(json, MessageResponse::class.java).message ?: "Terjadi kesalahan pada server"
    } catch (e: Exception) {
        "Terjadi kesalahan pada server"
    }
}