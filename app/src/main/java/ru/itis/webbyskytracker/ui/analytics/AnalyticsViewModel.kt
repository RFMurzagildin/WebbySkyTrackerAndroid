package ru.itis.webbyskytracker.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.itis.webbyskytracker.data.model.ApiResult
import ru.itis.webbyskytracker.data.model.DailyMetricResponse
import ru.itis.webbyskytracker.data.repository.DailyMetricsRepository
import kotlin.math.abs
import kotlin.math.sqrt


enum class AnalyticsPeriod(
    val label     : String,
    val maxEntries: Int?
) {
    ENTRIES_14(label = "14 записей",  maxEntries = 14),
    ENTRIES_30(label = "30 записей",  maxEntries = 30),
    ENTRIES_90(label = "90 записей",  maxEntries = 90),
    ALL       (label = "Всё время",   maxEntries = null)
}


data class CorrelationItem(
    val emoji1     : String,
    val name1      : String,
    val emoji2     : String,
    val name2      : String,
    val value      : Double,
    val dataPoints : Int
)

data class AvgItem(
    val emoji : String,
    val label : String,
    val text  : String,
    val ratio : Double
)

data class SparkPoint(val label: String, val value: Double)

data class TrendLine(
    val emoji  : String,
    val label  : String,
    val points : List<SparkPoint>,
    val maxVal : Double,
    val color  : Long
)

data class AnalyticsUiState(
    val isLoading      : Boolean               = false,
    val error          : String?               = null,
    val selectedPeriod : AnalyticsPeriod       = AnalyticsPeriod.ENTRIES_30,
    val totalEntries   : Int                   = 0,
    val totalAll       : Int                   = 0,
    val averages       : List<AvgItem>         = emptyList(),
    val correlations   : List<CorrelationItem> = emptyList(),
    val trends         : List<TrendLine>       = emptyList()
)

private data class Extractor(
    val emoji : String,
    val name  : String,
    val fn    : (DailyMetricResponse) -> Double?
)

class AnalyticsViewModel : ViewModel() {

    private val repo = DailyMetricsRepository()

    private var rawCache: List<DailyMetricResponse> = emptyList()

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init { loadAnalytics() }

    fun loadAnalytics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repo.getAllMetrics()) {
                is ApiResult.Success -> {
                    rawCache = result.data.sortedByDescending { it.date }
                    recalculate(_uiState.value.selectedPeriod, isLoading = false)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    fun setPeriod(period: AnalyticsPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        recalculate(period)
    }

    private fun window(period: AnalyticsPeriod): List<DailyMetricResponse> =
        if (period.maxEntries == null) rawCache
        else rawCache.take(period.maxEntries)

    private fun recalculate(period: AnalyticsPeriod, isLoading: Boolean = false) {
        val data = window(period)
        _uiState.update {
            it.copy(
                isLoading    = isLoading,
                totalEntries = data.size,
                totalAll     = rawCache.size,
                averages     = buildAverages(data),
                correlations = buildCorrelations(data),
                trends       = buildTrends(data)
            )
        }
    }

    private fun buildAverages(data: List<DailyMetricResponse>): List<AvgItem> {
        val result = mutableListOf<AvgItem>()

        data.mapNotNull { it.sleepHours?.toDouble() }
            .takeIf { it.isNotEmpty() }?.average()
            ?.let { result += AvgItem("🌙", "Сон",           "%.1f ч".format(it),      it / 12.0) }

        data.mapNotNull { it.mood?.toDouble()?.takeIf { v -> v > 0 } }
            .takeIf { it.isNotEmpty() }?.average()
            ?.let { result += AvgItem("😊", "Настроение",    "%.1f / 10".format(it),   it / 10.0) }

        data.mapNotNull { it.productivity?.toDouble()?.takeIf { v -> v > 0 } }
            .takeIf { it.isNotEmpty() }?.average()
            ?.let { result += AvgItem("⚡", "Продуктивность","%.1f / 10".format(it),   it / 10.0) }

        data.mapNotNull { it.energy?.toDouble()?.takeIf { v -> v > 0 } }
            .takeIf { it.isNotEmpty() }?.average()
            ?.let { result += AvgItem("🔋", "Энергия",       "%.1f / 10".format(it),   it / 10.0) }

        data.mapNotNull { it.waterGlasses?.toDouble()?.takeIf { v -> v > 0 } }
            .takeIf { it.isNotEmpty() }?.average()
            ?.let { result += AvgItem("💧", "Вода",           "%.1f ст.".format(it),    it / 25.0) }

        return result
    }

    private fun buildCorrelations(data: List<DailyMetricResponse>): List<CorrelationItem> {
        val sleep    = Extractor("🌙", "Сон")            { it.sleepHours?.toDouble() }
        val mood     = Extractor("😊", "Настроение")     { it.mood?.toDouble()?.takeIf { v -> v > 0 } }
        val prod     = Extractor("⚡", "Продуктивность")  { it.productivity?.toDouble()?.takeIf { v -> v > 0 } }
        val energy   = Extractor("🔋", "Энергия")        { it.energy?.toDouble()?.takeIf { v -> v > 0 } }
        val water    = Extractor("💧", "Вода")            { it.waterGlasses?.toDouble()?.takeIf { v -> v > 0 } }
        val exercise = Extractor("🏃", "Активность")     { it.exerciseMinutes?.toDouble()?.takeIf { v -> v >= 0 } }

        val pairs = listOf(
            sleep to mood,   sleep to prod,  sleep to energy,
            mood  to prod,   mood  to energy,
            prod  to energy,
            exercise to mood,  exercise to energy,
            water    to energy, water to mood
        )

        return pairs.mapNotNull { (a, b) ->
            val xs = mutableListOf<Double>()
            val ys = mutableListOf<Double>()
            data.forEach { d ->
                val x = a.fn(d); val y = b.fn(d)
                if (x != null && y != null) { xs += x; ys += y }
            }
            if (xs.size < 3) return@mapNotNull null
            val r = pearson(xs, ys)
            if (r.isNaN()) null
            else CorrelationItem(a.emoji, a.name, b.emoji, b.name, r, xs.size)
        }.sortedByDescending { abs(it.value) }
    }

    private fun buildTrends(data: List<DailyMetricResponse>): List<TrendLine> {
        val sorted = data.sortedBy { it.date }
        if (sorted.size < 3) return emptyList()

        val labels = sorted.map { d ->
            runCatching {
                val date = java.time.LocalDate.parse(d.date)
                "${date.dayOfMonth} ${monthShort(date.monthValue)}"
            }.getOrDefault(d.date.takeLast(5))
        }

        fun points(extract: (DailyMetricResponse) -> Double?) =
            sorted.mapIndexedNotNull { i, d -> extract(d)?.let { SparkPoint(labels[i], it) } }

        val lines = mutableListOf<TrendLine>()

        points { it.mood?.toDouble()?.takeIf { v -> v > 0 } }
            .takeIf { it.size >= 3 }
            ?.let { lines += TrendLine("😊", "Настроение",    it, 10.0, 0xFFE8437AL) }

        points { it.productivity?.toDouble()?.takeIf { v -> v > 0 } }
            .takeIf { it.size >= 3 }
            ?.let { lines += TrendLine("⚡", "Продуктивность", it, 10.0, 0xFFFF8E53L) }

        points { it.energy?.toDouble()?.takeIf { v -> v > 0 } }
            .takeIf { it.size >= 3 }
            ?.let { lines += TrendLine("🔋", "Энергия",        it, 10.0, 0xFF2196F3L) }

        points { it.sleepHours?.toDouble()?.takeIf { v -> v > 0 } }
            .takeIf { it.size >= 3 }
            ?.let { lines += TrendLine("🌙", "Сон (ч)",        it, 12.0, 0xFF9C27B0L) }

        return lines
    }

    private fun pearson(xs: List<Double>, ys: List<Double>): Double {
        val n  = xs.size
        val mx = xs.average(); val my = ys.average()
        var num = 0.0; var d2x = 0.0; var d2y = 0.0
        for (i in 0 until n) {
            val dx = xs[i] - mx; val dy = ys[i] - my
            num += dx * dy; d2x += dx * dx; d2y += dy * dy
        }
        val denom = sqrt(d2x * d2y)
        return if (denom == 0.0) Double.NaN else num / denom
    }

    private fun monthShort(m: Int) = listOf(
        "", "янв", "фев", "мар", "апр", "май", "июн",
        "июл", "авг", "сен", "окт", "ноя", "дек"
    )[m]
}
