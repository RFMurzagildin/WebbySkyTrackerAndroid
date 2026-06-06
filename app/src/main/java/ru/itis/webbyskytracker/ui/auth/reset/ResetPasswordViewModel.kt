package ru.itis.webbyskytracker.ui.auth.reset

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.itis.webbyskytracker.data.model.ApiResult
import ru.itis.webbyskytracker.data.repository.AuthRepository

data class ResetPasswordUiState(
    val code: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isReset: Boolean = false
)

class ResetPasswordViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow(ResetPasswordUiState())
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    fun onCodeChange(v: String) = _uiState.update { it.copy(code = v, error = null) }
    fun onNewPasswordChange(v: String) = _uiState.update { it.copy(newPassword = v, error = null) }
    fun onConfirmPasswordChange(v: String) = _uiState.update { it.copy(confirmPassword = v, error = null) }

    fun resetPassword(email: String) {
        val state = _uiState.value
        if (state.newPassword != state.confirmPassword) {
            _uiState.update { it.copy(error = "Пароли не совпадают") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.resetPassword(email, state.code, state.newPassword, state.confirmPassword)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, isReset = true) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun onNavigated() = _uiState.update { it.copy(isReset = false) }
}
