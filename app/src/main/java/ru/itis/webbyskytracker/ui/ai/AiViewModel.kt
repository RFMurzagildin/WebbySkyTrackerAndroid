package ru.itis.webbyskytracker.ui.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.itis.webbyskytracker.data.model.ApiResult
import ru.itis.webbyskytracker.data.model.RecommendationResponse
import ru.itis.webbyskytracker.data.repository.AiRepository

data class AiUiState(
    val isLoading     : Boolean                 = false,
    val isGenerating  : Boolean                 = false,
    val error         : String?                 = null,
    val recommendation: RecommendationResponse? = null
) {
    val limitReached: Boolean
        get() = recommendation != null &&
                recommendation.isToday &&
                recommendation.generatedTodayCount >= recommendation.dailyLimit
}

class AiViewModel : ViewModel() {

    private val repo = AiRepository()

    private val _uiState = MutableStateFlow(AiUiState())
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    init { loadLatest() }

    fun loadLatest() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repo.getLatest()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, recommendation = result.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    fun generate() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, error = null) }
            when (val result = repo.generate()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isGenerating = false, recommendation = result.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isGenerating = false, error = result.message)
                }
            }
        }
    }

    fun forceRegenerate() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, error = null) }
            when (val result = repo.forceRegenerate()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isGenerating = false, recommendation = result.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isGenerating = false, error = result.message)
                }
            }
        }
    }
}
