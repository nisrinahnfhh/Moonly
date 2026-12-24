package com.example.moonly.repository

import com.example.moonly.model.CreatedResponse
import com.example.moonly.model.MessageResponse
import com.example.moonly.model.Symptom
import com.example.moonly.model.SymptomRequest
import com.example.moonly.service.ApiService
import com.example.moonly.util.ApiResult
import com.example.moonly.util.safeApiCall

class SymptomRepository(private val api: ApiService) {

    suspend fun getSymptoms(query: String? = null): ApiResult<List<Symptom>> =
        safeApiCall { api.getSymptoms(query?.trim()?.ifBlank { null }) }

    suspend fun getSymptom(id: Int): ApiResult<Symptom> =
        safeApiCall { api.getSymptom(id) }

    suspend fun create(name: String): ApiResult<CreatedResponse> =
        safeApiCall { api.createSymptom(SymptomRequest(name.trim())) }

    suspend fun update(id: Int, name: String): ApiResult<MessageResponse> =
        safeApiCall { api.updateSymptom(id, SymptomRequest(name.trim())) }

    suspend fun delete(id: Int): ApiResult<MessageResponse> =
        safeApiCall { api.deleteSymptom(id) }
}