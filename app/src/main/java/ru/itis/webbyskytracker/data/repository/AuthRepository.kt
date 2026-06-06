package ru.itis.webbyskytracker.data.repository

import com.google.gson.Gson
import retrofit2.Response
import ru.itis.webbyskytracker.data.api.RetrofitClient
import ru.itis.webbyskytracker.data.model.ApiResult
import ru.itis.webbyskytracker.data.model.BaseResponse
import ru.itis.webbyskytracker.data.model.ErrorResponse
import ru.itis.webbyskytracker.data.model.JwtAuthResponse
import ru.itis.webbyskytracker.data.model.LoginRequest
import ru.itis.webbyskytracker.data.model.RegisterRequest
import ru.itis.webbyskytracker.data.model.ResetPasswordRequest
import ru.itis.webbyskytracker.data.model.VerifyEmailRequest
import ru.itis.webbyskytracker.data.storage.TokenStorage

class AuthRepository {
    private val api = RetrofitClient.authApi
    private val gson = Gson()

    suspend fun register(username: String, email: String, password: String): ApiResult<BaseResponse> =
        safeApiCall { api.register(RegisterRequest(username, email, password)) }

    suspend fun verifyEmail(email: String, code: String): ApiResult<BaseResponse> =
        safeApiCall { api.verifyEmail(VerifyEmailRequest(email, code)) }

    suspend fun login(email: String, password: String): ApiResult<JwtAuthResponse> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        if (result is ApiResult.Success) {
            TokenStorage.accessToken = result.data.accessToken
        }
        return result
    }

    suspend fun forgotPassword(email: String): ApiResult<Unit> =
        safeApiCallUnit { api.forgotPassword(email) }

    suspend fun resetPassword(
        email: String, code: String, newPassword: String, confirmPassword: String
    ): ApiResult<Unit> =
        safeApiCallUnit { api.resetPassword(ResetPasswordRequest(email, code, newPassword, confirmPassword)) }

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
