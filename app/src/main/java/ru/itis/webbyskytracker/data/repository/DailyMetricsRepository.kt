package ru.itis.webbyskytracker.data.repository

import com.google.gson.Gson
import retrofit2.Response
import ru.itis.webbyskytracker.data.api.RetrofitClient
import ru.itis.webbyskytracker.data.model.ApiResult
import ru.itis.webbyskytracker.data.model.DailyMetricResponse
import ru.itis.webbyskytracker.data.model.ErrorResponse
import ru.itis.webbyskytracker.data.model.SaveDailyMetricRequest

class DailyMetricsRepository {
    private val api  = RetrofitClient.habitsApi
    private val gson = Gson()

    suspend fun getTodayMetric(): ApiResult<DailyMetricResponse?> {
        return try {
            val response = api.getTodayMetric()
            when {
                response.isSuccessful        -> ApiResult.Success(response.body())
                response.code() == 404       -> ApiResult.Success(null)
                else                         -> ApiResult.Error(parseError(response.errorBody()?.string()))
            }
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Ошибка сети")
        }
    }

    suspend fun getAllMetrics(): ApiResult<List<DailyMetricResponse>> =
        safeApiCall { api.getAllMetrics() }

    suspend fun saveMetric(request: SaveDailyMetricRequest): ApiResult<DailyMetricResponse> =
        safeApiCall { api.saveDailyMetric(request) }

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

    private fun parseError(errorBody: String?): String = try {
        gson.fromJson(errorBody, ErrorResponse::class.java)?.message ?: "Неизвестная ошибка"
    } catch (e: Exception) {
        "Неизвестная ошибка"
    }
}
