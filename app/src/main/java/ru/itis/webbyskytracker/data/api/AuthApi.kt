package ru.itis.webbyskytracker.data.api

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import ru.itis.webbyskytracker.data.model.BaseResponse
import ru.itis.webbyskytracker.data.model.JwtAuthResponse
import ru.itis.webbyskytracker.data.model.LoginRequest
import ru.itis.webbyskytracker.data.model.RegisterRequest
import ru.itis.webbyskytracker.data.model.ResetPasswordRequest
import ru.itis.webbyskytracker.data.model.VerifyEmailRequest

interface AuthApi {

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<BaseResponse>

    @POST("api/v1/auth/verify-email")
    suspend fun verifyEmail(@Body request: VerifyEmailRequest): Response<BaseResponse>

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<JwtAuthResponse>

    @POST("api/v1/auth/forgot-password")
    suspend fun forgotPassword(@Query("email") email: String): Response<ResponseBody>

    @POST("api/v1/auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<ResponseBody>
}
