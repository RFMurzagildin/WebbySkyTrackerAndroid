package ru.itis.webbyskytracker.ui.metrics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.itis.webbyskytracker.data.model.ApiResult
import ru.itis.webbyskytracker.data.model.DailyMetricResponse
import ru.itis.webbyskytracker.data.model.SaveDailyMetricRequest
import ru.itis.webbyskytracker.data.repository.DailyMetricsRepository
import java.time.LocalDate

data class DailyMetricsUiState(
    val isLoading : Boolean = false,
    val isSaving  : Boolean = false,
    val isSaved   : Boolean = false,
    val error     : String? = null,
    val selectedDate  : LocalDate        = LocalDate.now(),
    val datesWithData : List<LocalDate>  = emptyList(),
    val sleepHours      : Float  = 7f,
    val mood            : Int    = 0,
    val productivity    : Int    = 0,
    val energy          : Int    = 0,
    val waterGlasses    : Int    = 0,
    val exerciseMinutes : Int    = -1,   // -1 = not selected
    val note            : String = ""
) {
    val isReadOnly: Boolean get() = selectedDate != LocalDate.now()

    val hasData: Boolean get() = datesWithData.contains(selectedDate)
}

class DailyMetricsViewModel : ViewModel() {

    private val repo = DailyMetricsRepository()

    private var cache: List<DailyMetricResponse> = emptyList()

    private val _uiState = MutableStateFlow(DailyMetricsUiState())
    val uiState: StateFlow<DailyMetricsUiState> = _uiState.asStateFlow()

    init { loadAll() }

    fun loadAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repo.getAllMetrics()) {
                is ApiResult.Success -> {
                    cache = result.data
                    val datesWithData = cache
                        .mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
                        .sortedDescending()

                    val todayEntry = cache.find { it.date == LocalDate.now().toString() }
                    _uiState.update { state ->
                        applyEntry(
                            state.copy(isLoading = false, datesWithData = datesWithData),
                            todayEntry
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }


    fun selectDate(date: LocalDate) {
        val entry = cache.find { it.date == date.toString() }
        _uiState.update { state ->
            applyEntry(state.copy(selectedDate = date), entry)
        }
    }


    fun onSleepHoursChange(v: Float) = _uiState.update { it.copy(sleepHours = v) }
    fun onMoodChange(v: Int)         = _uiState.update { it.copy(mood = v) }
    fun onProductivityChange(v: Int) = _uiState.update { it.copy(productivity = v) }
    fun onEnergyChange(v: Int)       = _uiState.update { it.copy(energy = v) }
    fun onWaterIncrease()            = _uiState.update { it.copy(waterGlasses = minOf(25, it.waterGlasses + 1)) }
    fun onWaterDecrease()            = _uiState.update { it.copy(waterGlasses = maxOf(0,  it.waterGlasses - 1)) }
    fun onExerciseChange(mins: Int)  = _uiState.update { it.copy(exerciseMinutes = mins) }
    fun onNoteChange(v: String)      = _uiState.update { it.copy(note = v) }
    fun clearSavedFlag()             = _uiState.update { it.copy(isSaved = false) }


    fun saveMetrics() {
        if (_uiState.value.isReadOnly) return   // safety guard
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            val request = SaveDailyMetricRequest(
                date            = LocalDate.now().toString(),
                sleepHours      = state.sleepHours,
                mood            = state.mood.takeIf            { it > 0  },
                productivity    = state.productivity.takeIf    { it > 0  },
                energy          = state.energy.takeIf          { it > 0  },
                waterGlasses    = state.waterGlasses,
                exerciseMinutes = state.exerciseMinutes.takeIf { it >= 0 },
                note            = state.note.ifBlank { null }
            )
            when (val result = repo.saveMetric(request)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, isSaved = true) }
                    loadAll()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSaving = false, error = result.message)
                }
            }
        }
    }


    private fun applyEntry(state: DailyMetricsUiState, entry: DailyMetricResponse?): DailyMetricsUiState =
        if (entry != null) state.copy(
            sleepHours      = entry.sleepHours      ?: 7f,
            mood            = entry.mood            ?: 0,
            productivity    = entry.productivity    ?: 0,
            energy          = entry.energy          ?: 0,
            waterGlasses    = entry.waterGlasses    ?: 0,
            exerciseMinutes = entry.exerciseMinutes ?: -1,
            note            = entry.note            ?: ""
        ) else state.copy(
            sleepHours = 7f, mood = 0, productivity = 0,
            energy = 0, waterGlasses = 0, exerciseMinutes = -1, note = ""
        )
}
