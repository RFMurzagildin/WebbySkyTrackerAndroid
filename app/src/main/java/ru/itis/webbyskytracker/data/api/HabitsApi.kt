package ru.itis.webbyskytracker.data.api

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*
import ru.itis.webbyskytracker.data.model.CompletionResponse
import ru.itis.webbyskytracker.data.model.CreateCompletionRequest
import ru.itis.webbyskytracker.data.model.CreateHabitRequest
import ru.itis.webbyskytracker.data.model.DailyMetricResponse
import ru.itis.webbyskytracker.data.model.HabitResponse
import ru.itis.webbyskytracker.data.model.SaveDailyMetricRequest
import ru.itis.webbyskytracker.data.model.UpdateHabitRequest

interface HabitsApi {

    @GET("api/v1/metrics/habits")
    suspend fun getAllHabits(): Response<List<HabitResponse>>

    @POST("api/v1/metrics/habits")
    suspend fun createHabit(@Body request: CreateHabitRequest): Response<HabitResponse>

    @PUT("api/v1/metrics/habits/{id}")
    suspend fun updateHabit(
        @Path("id") id: Long,
        @Body request: UpdateHabitRequest
    ): Response<HabitResponse>

    @GET("api/v1/metrics/habits/{id}")
    suspend fun getHabitById(@Path("id") id: Long): Response<HabitResponse>

    @DELETE("api/v1/metrics/habits/{id}")
    suspend fun deleteHabit(@Path("id") id: Long): Response<ResponseBody?>

    @POST("api/v1/metrics/completions")
    suspend fun createCompletion(@Body request: CreateCompletionRequest): Response<CompletionResponse>

    @DELETE("api/v1/metrics/completions")
    suspend fun deleteCompletion(
        @Query("habitId") habitId: Long,
        @Query("date") date: String
    ): Response<ResponseBody?>

    @POST("api/v1/metrics/daily")
    suspend fun saveDailyMetric(@Body request: SaveDailyMetricRequest): Response<DailyMetricResponse>

    @GET("api/v1/metrics/daily/today")
    suspend fun getTodayMetric(): Response<DailyMetricResponse>

    @GET("api/v1/metrics/daily/all")
    suspend fun getAllMetrics(): Response<List<DailyMetricResponse>>
}
