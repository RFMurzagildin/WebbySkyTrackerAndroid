package ru.itis.webbyskytracker.ui.metrics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate

private val Pink        = Color(0xFFE8437A)
private val Orange      = Color(0xFFFF8E53)
private val Yellow      = Color(0xFFFFCE5C)
private val appGradient = Brush.horizontalGradient(listOf(Pink, Orange, Yellow))
private val bgGradient  = Brush.verticalGradient(
    listOf(Color(0xFFFFF0F5), Color(0xFFFFFCF2), Color(0xFFFFFFFF))
)

private val scoreColors = listOf(
    Color(0xFFE53935), Color(0xFFEF5350), Color(0xFFFF7043), Color(0xFFFF8F00),
    Color(0xFFFFB300), Color(0xFFAFB42B), Color(0xFF7CB342), Color(0xFF4CAF50),
    Color(0xFF43A047), Color(0xFF2E7D32)
)

private val exerciseOptions = listOf(0, 15, 30, 45, 60, 90, 120)

private const val NOTE_MAX_CHARS = 500
private const val WATER_MAX      = 25

@Composable
fun DailyMetricsScreen(viewModel: DailyMetricsViewModel = viewModel()) {
    val uiState           by viewModel.uiState.collectAsState()
    val snackbarHostState  = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            snackbarHostState.showSnackbar("Метрики сохранены ✓")
            viewModel.clearSavedFlag()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(bgGradient)) {

        if (uiState.isLoading) {
            CircularProgressIndicator(
                color    = Pink,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyColumn(
                modifier       = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {

                item {
                    DateSelector(
                        selectedDate  = uiState.selectedDate,
                        datesWithData = uiState.datesWithData,
                        onDateSelected = viewModel::selectDate
                    )
                }

                if (uiState.isReadOnly) {
                    item { ReadOnlyBanner(uiState.selectedDate) }
                }

                if (uiState.isReadOnly && !uiState.hasData) {
                    item { NoDataState() }
                    return@LazyColumn
                }

                if (uiState.error != null) {
                    item {
                        Text(
                            uiState.error!!,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            color    = Pink,
                            fontSize = 13.sp
                        )
                    }
                }

                item {
                    MetricCard(title = "Сон", emoji = "🌙") {
                        SleepSlider(
                            value         = uiState.sleepHours,
                            isReadOnly    = uiState.isReadOnly,
                            onValueChange = viewModel::onSleepHoursChange
                        )
                    }
                }

                item {
                    MetricCard(title = "Настроение", emoji = "😊") {
                        ScorePicker(
                            value         = uiState.mood,
                            isReadOnly    = uiState.isReadOnly,
                            onValueChange = viewModel::onMoodChange
                        )
                    }
                }

                item {
                    MetricCard(title = "Продуктивность", emoji = "⚡") {
                        ScorePicker(
                            value         = uiState.productivity,
                            isReadOnly    = uiState.isReadOnly,
                            onValueChange = viewModel::onProductivityChange
                        )
                    }
                }

                item {
                    MetricCard(title = "Энергия", emoji = "🔋") {
                        ScorePicker(
                            value         = uiState.energy,
                            isReadOnly    = uiState.isReadOnly,
                            onValueChange = viewModel::onEnergyChange
                        )
                    }
                }

                item {
                    MetricCard(title = "Вода", emoji = "💧") {
                        WaterCounter(
                            value      = uiState.waterGlasses,
                            isReadOnly = uiState.isReadOnly,
                            onIncrease = viewModel::onWaterIncrease,
                            onDecrease = viewModel::onWaterDecrease
                        )
                    }
                }

                item {
                    MetricCard(title = "Активность", emoji = "🏃") {
                        ExerciseChips(
                            selected   = uiState.exerciseMinutes,
                            isReadOnly = uiState.isReadOnly,
                            onSelect   = viewModel::onExerciseChange
                        )
                    }
                }

                item {
                    MetricCard(title = "Заметка дня", emoji = "📝") {
                        NoteField(
                            value         = uiState.note,
                            isReadOnly    = uiState.isReadOnly,
                            onValueChange = viewModel::onNoteChange
                        )
                    }
                }

                if (!uiState.isReadOnly) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            GradientSaveButton(
                                isLoading = uiState.isSaving,
                                onClick   = viewModel::saveMetrics
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier  = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun DateSelector(
    selectedDate   : LocalDate,
    datesWithData  : List<LocalDate>,
    onDateSelected : (LocalDate) -> Unit
) {
    val today = LocalDate.now()
    val displayDates = listOf(today) + datesWithData.filter { it != today }

    LazyRow(
        modifier        = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        contentPadding  = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(displayDates) { date ->
            val isSelected = date == selectedDate
            val isToday    = date == today

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .shadow(
                        elevation = if (isSelected) 4.dp else 0.dp,
                        shape     = RoundedCornerShape(14.dp)
                    )
                    .background(
                        if (isSelected) appGradient
                        else Brush.horizontalGradient(listOf(Color(0xFFF0F0EE), Color(0xFFF0F0EE)))
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication        = null
                    ) { onDateSelected(date) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isToday) "Сегодня"
                               else "${date.dayOfMonth} ${monthShort(date.monthValue)}",
                        color      = if (isSelected) Color.White else Color(0xFF424242),
                        fontSize   = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                    if (isToday) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text     = if (isSelected) "✏️ редактирование" else "✏️",
                            fontSize = 10.sp,
                            color    = if (isSelected) Color.White.copy(alpha = 0.85f)
                                       else Color(0xFFAAAAAA)
                        )
                    } else {
                        Spacer(Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) Color.White.copy(alpha = 0.75f)
                                    else Pink.copy(alpha = 0.6f)
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadOnlyBanner(date: LocalDate) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF3F3F3))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("📅", fontSize = 16.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                text     = "${date.dayOfMonth} ${monthName(date.monthValue)} ${date.year}",
                fontSize = 14.sp,
                color    = Color(0xFF424242),
                fontWeight = FontWeight.Medium
            )
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFE8E8E8))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🔒", fontSize = 11.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                text     = "Только просмотр",
                fontSize = 11.sp,
                color    = Color(0xFF757575),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun NoDataState() {
    Column(
        modifier            = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🗓️", fontSize = 48.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            "Нет данных за этот день",
            fontSize   = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color      = Color(0xFF424242)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Метрики за этот день не были сохранены",
            fontSize = 14.sp,
            color    = Color(0xFF9E9E9E)
        )
    }
}

@Composable
private fun MetricCard(
    title      : String,
    emoji      : String,
    content    : @Composable () -> Unit
) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 20.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    title,
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = Color(0xFF1A1A1A)
                )
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SleepSlider(value: Float, isReadOnly: Boolean, onValueChange: (Float) -> Unit) {
    val display = if (value == value.toLong().toFloat()) "${value.toInt()} ч"
                  else "%.1f ч".format(value)

    Column {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text("0 ч", fontSize = 12.sp, color = Color(0xFF9E9E9E))
            Text(
                display,
                fontSize   = 20.sp,
                fontWeight = FontWeight.Bold,
                color      = if (isReadOnly) Color(0xFF9E9E9E) else Pink
            )
            Text("12 ч", fontSize = 12.sp, color = Color(0xFF9E9E9E))
        }
        Slider(
            value         = value,
            onValueChange = onValueChange,
            valueRange    = 0f..12f,
            steps         = 23,
            enabled       = !isReadOnly,
            colors        = SliderDefaults.colors(
                thumbColor               = Pink,
                activeTrackColor         = Pink,
                inactiveTrackColor       = Pink.copy(alpha = 0.20f),
                disabledThumbColor       = Color(0xFFBDBDBD),
                disabledActiveTrackColor = Color(0xFFBDBDBD),
                disabledInactiveTrackColor = Color(0xFFE0E0E0)
            )
        )
    }
}

@Composable
private fun ScorePicker(value: Int, isReadOnly: Boolean, onValueChange: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier              = Modifier.fillMaxWidth()
    ) {
        scoreColors.forEachIndexed { index, color ->
            val score      = index + 1
            val isSelected = value == score
            val dimmed     = isReadOnly && !isSelected

            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(
                        when {
                            isSelected -> color
                            dimmed     -> Color(0xFFF0F0F0)
                            else       -> color.copy(alpha = 0.18f)
                        }
                    )
                    .then(
                        if (!isReadOnly) Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication        = null
                        ) { onValueChange(score) } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = "$score",
                    fontSize   = if (isSelected) 12.sp else 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color      = when {
                        isSelected -> Color.White
                        dimmed     -> Color(0xFFCCCCCC)
                        else       -> color
                    }
                )
            }
        }
    }
    if (value > 0) {
        Spacer(Modifier.height(6.dp))
        Text(
            text       = scoreDescription(value),
            fontSize   = 12.sp,
            color      = if (isReadOnly) Color(0xFF9E9E9E) else scoreColors[value - 1],
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun WaterCounter(value: Int, isReadOnly: Boolean, onIncrease: () -> Unit, onDecrease: () -> Unit) {
    val waterBlue = Color(0xFF1565C0)
    val atMax     = value >= WATER_MAX

    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        IconButton(
            onClick  = onDecrease,
            enabled  = !isReadOnly && value > 0,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (!isReadOnly && value > 0) Color(0xFFE3F2FD) else Color(0xFFF5F5F5)
                )
        ) {
            Icon(
                imageVector        = Icons.Default.Remove,
                contentDescription = "Убрать стакан",
                tint = if (!isReadOnly && value > 0) waterBlue else Color(0xFFBDBDBD)
            )
        }

        Column(
            modifier            = Modifier.padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text       = "$value",
                fontSize   = 36.sp,
                fontWeight = FontWeight.Bold,
                color      = if (isReadOnly) Color(0xFF9E9E9E) else waterBlue
            )
            Text(glassLabel(value), fontSize = 12.sp, color = Color(0xFF9E9E9E))
            if (!isReadOnly && atMax) {
                Text("максимум", fontSize = 11.sp, color = Pink, fontWeight = FontWeight.Medium)
            }
        }

        IconButton(
            onClick  = onIncrease,
            enabled  = !isReadOnly && !atMax,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (!isReadOnly && !atMax) Color(0xFFE3F2FD) else Color(0xFFF5F5F5)
                )
        ) {
            Icon(
                imageVector        = Icons.Default.Add,
                contentDescription = "Добавить стакан",
                tint = if (!isReadOnly && !atMax) waterBlue else Color(0xFFBDBDBD)
            )
        }
    }

    if (value > 0) {
        Spacer(Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            val showCount = minOf(value, 20)
            repeat(showCount) {
                Text(
                    "💧",
                    fontSize = 18.sp,
                    color    = if (isReadOnly) Color(0xFFAAAAAA) else Color.Unspecified
                )
            }
            if (value > 20) {
                Spacer(Modifier.width(4.dp))
                Text(
                    "+${value - 20}",
                    fontSize   = 13.sp,
                    color      = if (isReadOnly) Color(0xFF9E9E9E) else waterBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ExerciseChips(selected: Int, isReadOnly: Boolean, onSelect: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier              = Modifier.horizontalScroll(rememberScrollState())
    ) {
        exerciseOptions.forEach { mins ->
            val isSelected = selected == mins
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        when {
                            isSelected && !isReadOnly -> appGradient
                            isSelected               -> Brush.horizontalGradient(
                                listOf(Color(0xFFBDBDBD), Color(0xFFBDBDBD))
                            )
                            else -> Brush.horizontalGradient(
                                listOf(Color(0xFFF0F0EE), Color(0xFFF0F0EE))
                            )
                        }
                    )
                    .then(
                        if (!isReadOnly) Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication        = null
                        ) { onSelect(mins) } else Modifier
                    )
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = if (mins == 0) "Не было" else "$mins мин",
                    color      = when {
                        isSelected -> Color.White
                        isReadOnly -> Color(0xFFBDBDBD)
                        else       -> Color(0xFF616161)
                    },
                    fontSize   = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun NoteField(value: String, isReadOnly: Boolean, onValueChange: (String) -> Unit) {
    Column {
        OutlinedTextField(
            value         = value,
            onValueChange = { if (!isReadOnly && it.length <= NOTE_MAX_CHARS) onValueChange(it) },
            readOnly      = isReadOnly,
            placeholder   = { Text("Как прошёл день?", color = Color(0xFFAAAAAA)) },
            modifier      = Modifier.fillMaxWidth(),
            shape         = RoundedCornerShape(12.dp),
            colors        = OutlinedTextFieldDefaults.colors(
                focusedBorderColor      = Pink,
                unfocusedBorderColor    = if (isReadOnly) Color(0xFFEEEEEE) else Color(0xFFE0E0E0),
                disabledBorderColor     = Color(0xFFEEEEEE),
                cursorColor             = Pink,
                focusedTextColor        = if (isReadOnly) Color(0xFF757575) else Color(0xFF1A1A1A),
                unfocusedTextColor      = if (isReadOnly) Color(0xFF757575) else Color(0xFF1A1A1A)
            ),
            minLines        = 3,
            maxLines        = 6,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )
        if (!isReadOnly) {
            Spacer(Modifier.height(4.dp))
            Text(
                text     = "${value.length} / $NOTE_MAX_CHARS",
                fontSize = 11.sp,
                color    = if (value.length >= NOTE_MAX_CHARS) Pink else Color(0xFFBDBDBD),
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
private fun GradientSaveButton(isLoading: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .height(56.dp)
            .background(appGradient)
            .clickable(
                enabled           = !isLoading,
                interactionSource = remember { MutableInteractionSource() },
                indication        = null,
                onClick           = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color       = Color.White,
                modifier    = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        } else {
            Text(
                "Сохранить метрики",
                color      = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize   = 18.sp
            )
        }
    }
}

private fun glassLabel(count: Int): String = when {
    count == 0             -> "стаканов воды"
    count % 100 in 11..19  -> "стаканов воды"
    count % 10 == 1        -> "стакан воды"
    count % 10 in 2..4     -> "стакана воды"
    else                   -> "стаканов воды"
}

private fun scoreDescription(score: Int): String = when (score) {
    1    -> "Ужасно"
    2    -> "Очень плохо"
    3    -> "Плохо"
    4    -> "Ниже среднего"
    5    -> "Средне"
    6    -> "Нормально"
    7    -> "Хорошо"
    8    -> "Очень хорошо"
    9    -> "Отлично"
    10   -> "Превосходно!"
    else -> ""
}

private fun monthShort(month: Int): String = listOf(
    "", "янв", "фев", "мар", "апр", "май", "июн",
    "июл", "авг", "сен", "окт", "ноя", "дек"
)[month]

private fun monthName(month: Int): String = listOf(
    "", "января", "февраля", "марта", "апреля", "мая", "июня",
    "июля", "августа", "сентября", "октября", "ноября", "декабря"
)[month]
