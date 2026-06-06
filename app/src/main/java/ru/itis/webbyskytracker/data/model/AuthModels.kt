package ru.itis.webbyskytracker.data.model

data class RegisterRequest(val username: String, val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class VerifyEmailRequest(val email: String, val code: String)
data class ResetPasswordRequest(
    val email: String,
    val code: String,
    val newPassword: String,
    val confirmPassword: String
)

data class JwtAuthResponse(val accessToken: String, val refreshToken: String)
data class BaseResponse(val userId: Long, val username: String, val email: String, val message: String)
data class ErrorResponse(val status: String?, val message: String?, val path: String?)

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
}
