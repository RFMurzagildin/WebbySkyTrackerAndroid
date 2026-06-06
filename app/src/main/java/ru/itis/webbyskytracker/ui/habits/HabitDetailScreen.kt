package ru.itis.webbyskytracker.ui.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ru.itis.webbyskytracker.data.model.CompletionInfo
import ru.itis.webbyskytracker.data.model.HabitResponse
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    navController: NavController,
    habitId: Long,
    viewModel: HabitDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(habitId) {
        viewModel.loadHabit(habitId)
    }

    val habitColor = uiState.habit?.let { parseColor(it.color) } ?: Color(0xFFE8437A)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        uiState.habit?.name ?: "Привычка",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = habitColor,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = habitColor
                    )
                }

                uiState.error != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(uiState.error!!, color = Color(0xFFE8437A))
                        TextButton(onClick = { viewModel.loadHabit(habitId) }) {
                            Text("Повторить", color = Color(0xFFE8437A))
                        }
                    }
                }

                uiState.habit != null -> {
                    HabitDetailContent(
                        habit = uiState.habit!!,
                        habitColor = habitColor
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitDetailContent(habit: HabitResponse, habitColor: Color) {
    val completions = habit.completions.orEmpty()
    val completionMap: Map<String, CompletionInfo> = completions.associateBy { it.completedAt }

    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        if (habit.streak > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(habitColor.copy(alpha = 0.08f))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔥", fontSize = 22.sp)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        "Текущая серия",
                        fontSize = 12.sp,
                        color = Color(0xFF9E9E9E)
                    )
                    Text(
                        "${habit.streak} ${streakLabelDetail(habit.streak)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF6B00)
                    )
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "Всего выполнений",
                        fontSize = 12.sp,
                        color = Color(0xFF9E9E9E)
                    )
                    Text(
                        "${completions.size}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = habitColor
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(habitColor.copy(alpha = 0.06f))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("📋", fontSize = 22.sp)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        "Всего выполнений: ${completions.size}",
                        fontSize = 15.sp,
                        color = Color(0xFF424242)
                    )
                }
            }
        }

        Divider(color = Color(0xFFEEEEEE))

        HabitCalendar(
            yearMonth = currentMonth,
            completionMap = completionMap,
            habitColor = habitColor,
            selectedDate = selectedDate,
            onDateSelected = { date ->
                selectedDate = if (selectedDate == date) null else date
            },
            onPrevMonth = {
                currentMonth = currentMonth.minusMonths(1)
                selectedDate = null
            },
            onNextMonth = {
                currentMonth = currentMonth.plusMonths(1)
                selectedDate = null
            }
        )

        val monthCompletions = completions.count {
            it.completedAt.startsWith(
                "%04d-%02d".format(currentMonth.year, currentMonth.monthValue)
            )
        }
        if (monthCompletions > 0) {
            Text(
                "В этом месяце: $monthCompletions из ${currentMonth.lengthOfMonth()} дней",
                modifier = Modifier.padding(horizontal = 20.dp),
                fontSize = 13.sp,
                color = Color(0xFF9E9E9E)
            )
        }

        Spacer(Modifier.height(12.dp))

        selectedDate?.let { date ->
            val completion = completionMap[date.toString()]
            if (completion != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(habitColor)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                formatDateFull(date),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Color(0xFF1A1A1A)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        if (!completion.note.isNullOrBlank()) {
                            Text(
                                completion.note,
                                fontSize = 14.sp,
                                color = Color(0xFF424242),
                                lineHeight = 20.sp
                            )
                        } else {
                            Text(
                                "Без заметки",
                                fontSize = 14.sp,
                                color = Color(0xFFBDBDBD),
                                fontStyle = FontStyle.Italic
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HabitCalendar(
    yearMonth: YearMonth,
    completionMap: Map<String, CompletionInfo>,
    habitColor: Color,
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val today = LocalDate.now()
    val firstDay = yearMonth.atDay(1)
    val daysInMonth = yearMonth.lengthOfMonth()

    val startOffset = firstDay.dayOfWeek.value - 1

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevMonth) {
                Icon(
                    Icons.Default.KeyboardArrowLeft,
                    contentDescription = "Предыдущий месяц",
                    tint = Color(0xFF424242)
                )
            }
            Text(
                formatYearMonth(yearMonth),
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Color(0xFF1A1A1A)
            )
            IconButton(onClick = onNextMonth) {
                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = "Следующий месяц",
                    tint = Color(0xFF424242)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach { label ->
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    color = Color(0xFF9E9E9E),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        val totalCells = startOffset + daysInMonth
        val rows = (totalCells + 6) / 7

        repeat(rows) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                repeat(7) { col ->
                    val cellIndex = row * 7 + col
                    val dayNum = cellIndex - startOffset + 1
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (dayNum in 1..daysInMonth) {
                            val date = yearMonth.atDay(dayNum)
                            val dateStr = date.toString()
                            CalendarDayCell(
                                dayNumber = dayNum,
                                isCompleted = completionMap.containsKey(dateStr),
                                isToday = date == today,
                                isSelected = date == selectedDate,
                                isFuture = date.isAfter(today),
                                habitColor = habitColor,
                                onClick = { onDateSelected(date) }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    isCompleted: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    isFuture: Boolean,
    habitColor: Color,
    onClick: () -> Unit
) {
    val bgColor = when {
        isCompleted -> habitColor
        isSelected -> habitColor.copy(alpha = 0.15f)
        else -> Color.Transparent
    }
    val textColor = when {
        isCompleted -> Color.White
        isFuture -> Color(0xFFCCCCCC)
        isToday -> habitColor
        else -> Color(0xFF424242)
    }

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (isToday && !isCompleted)
                    Modifier.border(2.dp, habitColor, CircleShape)
                else Modifier
            )
            .clickable(enabled = !isFuture) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = dayNumber.toString(),
            fontSize = 13.sp,
            color = textColor,
            fontWeight = if (isCompleted || isToday) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}

private fun parseColor(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: Exception) {
    Color(0xFF4CAF50)
}

private fun streakLabelDetail(streak: Int): String = when {
    streak % 100 in 11..19 -> "дней подряд"
    streak % 10 == 1 -> "день подряд"
    streak % 10 in 2..4 -> "дня подряд"
    else -> "дней подряд"
}

private fun formatYearMonth(ym: YearMonth): String {
    val months = listOf(
        "", "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
        "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    )
    return "${months[ym.monthValue]} ${ym.year}"
}

private fun formatDateFull(date: LocalDate): String {
    val days = listOf(
        "", "понедельник", "вторник", "среда", "четверг",
        "пятница", "суббота", "воскресенье"
    )
    val months = listOf(
        "", "января", "февраля", "марта", "апреля", "мая", "июня",
        "июля", "августа", "сентября", "октября", "ноября", "декабря"
    )
    return "${date.dayOfMonth} ${months[date.monthValue]}, ${days[date.dayOfWeek.value]}"
}
