package ru.itis.webbyskytracker.ui.auth.verify

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.itis.webbyskytracker.data.model.ApiResult
import ru.itis.webbyskytracker.data.repository.AuthRepository

data class VerifyEmailUiState(
    val code: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isVerified: Boolean = false
)

class VerifyEmailViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow(VerifyEmailUiState())
    val uiState: StateFlow<VerifyEmailUiState> = _uiState.asStateFlow()

    fun onCodeChange(v: String) = _uiState.update { it.copy(code = v, error = null) }

    fun verifyEmail(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.verifyEmail(email, _uiState.value.code)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, isVerified = true) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun onNavigated() = _uiState.update { it.copy(isVerified = false) }
}
