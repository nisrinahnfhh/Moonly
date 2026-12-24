package com.example.moonly.repository

import com.example.moonly.model.CreatedResponse
import com.example.moonly.model.Cycle
import com.example.moonly.model.CycleRequest
import com.example.moonly.model.MessageResponse
import com.example.moonly.service.ApiService
import com.example.moonly.util.ApiResult
import com.example.moonly.util.safeApiCall

class CycleRepository(private val api: ApiService) {

    suspend fun getCycles(month: Int? = null, year: Int? = null): ApiResult<List<Cycle>> =
        safeApiCall { api.getCycles(month, year) }

    suspend fun getCycle(id: Int): ApiResult<Cycle> =
        safeApiCall { api.getCycle(id) }

    suspend fun create(request: CycleRequest): ApiResult<CreatedResponse> =
        safeApiCall { api.createCycle(request) }

    suspend fun update(id: Int, request: CycleRequest): ApiResult<MessageResponse> =
        safeApiCall { api.updateCycle(id, request) }

    suspend fun delete(id: Int): ApiResult<MessageResponse> =
        safeApiCall { api.deleteCycle(id) }
}