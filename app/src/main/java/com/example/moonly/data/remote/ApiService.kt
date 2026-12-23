package com.example.moonly.data.remote

import com.example.moonly.data.model.Cycle
import com.example.moonly.data.model.CycleRequest
import com.example.moonly.data.model.CreatedResponse
import com.example.moonly.data.model.DailyLog
import com.example.moonly.data.model.LoginRequest
import com.example.moonly.data.model.LoginResponse
import com.example.moonly.data.model.LogRequest
import com.example.moonly.data.model.MessageResponse
import com.example.moonly.data.model.PasswordRequest
import com.example.moonly.data.model.ProfileRequest
import com.example.moonly.data.model.RefreshRequest
import com.example.moonly.data.model.RefreshResponse
import com.example.moonly.data.model.Reminder
import com.example.moonly.data.model.ReminderRequest
import com.example.moonly.data.model.RegisterRequest
import com.example.moonly.data.model.Symptom
import com.example.moonly.data.model.SymptomRequest
import com.example.moonly.data.model.UserProfile
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // Auth
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<MessageResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<RefreshResponse>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<MessageResponse>

    // Siklus
    @GET("cycles")
    suspend fun getCycles(
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null
    ): Response<List<Cycle>>

    @GET("cycles/{id}")
    suspend fun getCycle(@Path("id") id: Int): Response<Cycle>

    @POST("cycles")
    suspend fun createCycle(@Body body: CycleRequest): Response<CreatedResponse>

    @PUT("cycles/{id}")
    suspend fun updateCycle(@Path("id") id: Int, @Body body: CycleRequest): Response<MessageResponse>

    @DELETE("cycles/{id}")
    suspend fun deleteCycle(@Path("id") id: Int): Response<MessageResponse>

    // Gejala
    @GET("symptoms")
    suspend fun getSymptoms(@Query("q") q: String? = null): Response<List<Symptom>>

    @GET("symptoms/{id}")
    suspend fun getSymptom(@Path("id") id: Int): Response<Symptom>

    @POST("symptoms")
    suspend fun createSymptom(@Body body: SymptomRequest): Response<CreatedResponse>

    @PUT("symptoms/{id}")
    suspend fun updateSymptom(@Path("id") id: Int, @Body body: SymptomRequest): Response<MessageResponse>

    @DELETE("symptoms/{id}")
    suspend fun deleteSymptom(@Path("id") id: Int): Response<MessageResponse>

    // Log harian
    @GET("logs")
    suspend fun getLogs(
        @Query("date") date: String? = null,
        @Query("symptom_id") symptomId: Int? = null
    ): Response<List<DailyLog>>

    @GET("logs/{id}")
    suspend fun getLog(@Path("id") id: Int): Response<DailyLog>

    @POST("logs")
    suspend fun createLog(@Body body: LogRequest): Response<CreatedResponse>

    @PUT("logs/{id}")
    suspend fun updateLog(@Path("id") id: Int, @Body body: LogRequest): Response<MessageResponse>

    @DELETE("logs/{id}")
    suspend fun deleteLog(@Path("id") id: Int): Response<MessageResponse>

    // Pengingat
    @GET("reminders")
    suspend fun getReminders(): Response<List<Reminder>>

    @PUT("reminders/{id}")
    suspend fun updateReminder(@Path("id") id: Int, @Body body: ReminderRequest): Response<MessageResponse>

    // Profil
    @GET("profile")
    suspend fun getProfile(): Response<UserProfile>

    @PUT("profile")
    suspend fun updateProfile(@Body body: ProfileRequest): Response<MessageResponse>

    @PUT("profile/password")
    suspend fun changePassword(@Body body: PasswordRequest): Response<MessageResponse>
}