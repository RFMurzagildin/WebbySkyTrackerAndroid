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

data class HabitsUiState(
    val habits: List<HabitResponse> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class HabitsViewModel : ViewModel() {
    private val repository = HabitsRepository()

    private val _uiState = MutableStateFlow(HabitsUiState())
    val uiState: StateFlow<HabitsUiState> = _uiState.asStateFlow()

    init {
        loadHabits()
    }

    fun loadHabits() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getAllHabits()) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, habits = result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun createHabit(name: String, color: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = repository.createHabit(name, color)) {
                is ApiResult.Success -> loadHabits()
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = repository.deleteHabit(habitId)) {
                is ApiResult.Success -> loadHabits()
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun markCompletion(habitId: Long, note: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = repository.markCompletion(habitId, note)) {
                is ApiResult.Success -> loadHabits()
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    fun removeCompletion(habitId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = repository.removeCompletion(habitId)) {
                is ApiResult.Success -> loadHabits()
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }
}
