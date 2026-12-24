package com.example.moonly.repository

import com.example.moonly.model.CreatedResponse
import com.example.moonly.model.DailyLog
import com.example.moonly.model.LogRequest
import com.example.moonly.model.MessageResponse
import com.example.moonly.service.ApiService
import com.example.moonly.util.ApiResult
import com.example.moonly.util.safeApiCall

class LogRepository(private val api: ApiService) {

    suspend fun getLogs(date: String? = null, symptomId: Int? = null): ApiResult<List<DailyLog>> =
        safeApiCall { api.getLogs(date, symptomId) }

    suspend fun getLog(id: Int): ApiResult<DailyLog> =
        safeApiCall { api.getLog(id) }

    suspend fun create(request: LogRequest): ApiResult<CreatedResponse> =
        safeApiCall { api.createLog(request) }

    suspend fun update(id: Int, request: LogRequest): ApiResult<MessageResponse> =
        safeApiCall { api.updateLog(id, request) }

    suspend fun delete(id: Int): ApiResult<MessageResponse> =
        safeApiCall { api.deleteLog(id) }
}