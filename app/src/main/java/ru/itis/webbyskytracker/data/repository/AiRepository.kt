package ru.itis.webbyskytracker.data.repository

import com.google.gson.Gson
import retrofit2.Response
import ru.itis.webbyskytracker.data.api.RetrofitClient
import ru.itis.webbyskytracker.data.model.ApiResult
import ru.itis.webbyskytracker.data.model.ErrorResponse
import ru.itis.webbyskytracker.data.model.RecommendationResponse

class AiRepository {

    private val api  = RetrofitClient.aiApi
    private val gson = Gson()

    suspend fun getLatest(): ApiResult<RecommendationResponse?> = try {
        val r = api.getLatest()
        when {
            r.code() == 204    -> ApiResult.Success(null)
            r.isSuccessful     -> ApiResult.Success(r.body())
            else               -> ApiResult.Error(parseError(r.errorBody()?.string()))
        }
    } catch (e: Exception) {
        ApiResult.Error(e.localizedMessage ?: "Ошибка сети")
    }

    suspend fun generate(): ApiResult<RecommendationResponse> =
        safeCall { api.generate() }

    suspend fun forceRegenerate(): ApiResult<RecommendationResponse> =
        safeCall { api.forceRegenerate() }

    private suspend fun safeCall(call: suspend () -> Response<RecommendationResponse>)
            : ApiResult<RecommendationResponse> = try {
        val r = call()
        if (r.isSuccessful) r.body()?.let { ApiResult.Success(it) }
            ?: ApiResult.Error("Пустой ответ")
        else ApiResult.Error(parseError(r.errorBody()?.string()))
    } catch (e: Exception) {
        ApiResult.Error(e.localizedMessage ?: "Ошибка сети")
    }

    private fun parseError(body: String?): String = try {
        gson.fromJson(body, ErrorResponse::class.java)?.message ?: "Неизвестная ошибка"
    } catch (e: Exception) { "Неизвестная ошибка" }
}
