package ru.itis.webbyskytracker.ui.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.itis.webbyskytracker.data.model.ApiResult
import ru.itis.webbyskytracker.data.model.HabitResponse
import ru.itis.webbyskytracker.data.repository.HabitsRepository

data class HabitDetailUiState(
    val habit: HabitResponse? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class HabitDetailViewModel : ViewModel() {
    private val repository = HabitsRepository()

    private val _uiState = MutableStateFlow(HabitDetailUiState())
    val uiState: StateFlow<HabitDetailUiState> = _uiState.asStateFlow()

    fun loadHabit(habitId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getHabitById(habitId)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, habit = result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }
}
