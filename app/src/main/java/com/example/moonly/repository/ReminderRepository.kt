package com.example.moonly.repository

import com.example.moonly.model.MessageResponse
import com.example.moonly.model.Reminder
import com.example.moonly.model.ReminderRequest
import com.example.moonly.service.ApiService
import com.example.moonly.util.ApiResult
import com.example.moonly.util.safeApiCall

class ReminderRepository(private val api: ApiService) {

    suspend fun getReminders(): ApiResult<List<Reminder>> =
        safeApiCall { api.getReminders() }

    suspend fun update(id: Int, request: ReminderRequest): ApiResult<MessageResponse> =
        safeApiCall { api.updateReminder(id, request) }
}