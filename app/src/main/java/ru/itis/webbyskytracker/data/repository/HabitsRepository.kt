package ru.itis.webbyskytracker.data.repository

import com.google.gson.Gson
import retrofit2.Response
import ru.itis.webbyskytracker.data.api.RetrofitClient
import ru.itis.webbyskytracker.data.model.ApiResult
import ru.itis.webbyskytracker.data.model.CompletionResponse
import ru.itis.webbyskytracker.data.model.CreateCompletionRequest
import ru.itis.webbyskytracker.data.model.CreateHabitRequest
import ru.itis.webbyskytracker.data.model.ErrorResponse
import ru.itis.webbyskytracker.data.model.HabitResponse
import java.time.LocalDate

class HabitsRepository {
    private val api = RetrofitClient.habitsApi
    private val gson = Gson()

    suspend fun getHabitById(id: Long): ApiResult<HabitResponse> =
        safeApiCall { api.getHabitById(id) }

    suspend fun getAllHabits(): ApiResult<List<HabitResponse>> =
        safeApiCall { api.getAllHabits() }

    suspend fun createHabit(name: String, color: String): ApiResult<HabitResponse> =
        safeApiCall { api.createHabit(CreateHabitRequest(name, color)) }

    suspend fun deleteHabit(id: Long): ApiResult<Unit> =
        safeApiCallUnit { api.deleteHabit(id) }

    suspend fun markCompletion(habitId: Long, note: String?): ApiResult<CompletionResponse> =
        safeApiCall { api.createCompletion(CreateCompletionRequest(habitId, LocalDate.now().toString(), note)) }

    suspend fun removeCompletion(habitId: Long): ApiResult<Unit> =
        safeApiCallUnit { api.deleteCompletion(habitId, LocalDate.now().toString()) }

    private suspend fun <T> safeApiCall(call: suspend () -> Response<T>): ApiResult<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                response.body()?.let { ApiResult.Success(it) }
                    ?: ApiResult.Error("Пустой ответ сервера")
            } else {
                ApiResult.Error(parseError(response.errorBody()?.string()))
            }
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Ошибка сети")
        }
    }

    private suspend fun safeApiCallUnit(call: suspend () -> Response<*>): ApiResult<Unit> {
        return try {
            val response = call()
            if (response.isSuccessful) ApiResult.Success(Unit)
            else ApiResult.Error(parseError(response.errorBody()?.string()))
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Ошибка сети")
        }
    }

    private fun parseError(errorBody: String?): String {
        return try {
            gson.fromJson(errorBody, ErrorResponse::class.java)?.message ?: "Неизвестная ошибка"
        } catch (e: Exception) {
            "Неизвестная ошибка"
        }
    }
}
