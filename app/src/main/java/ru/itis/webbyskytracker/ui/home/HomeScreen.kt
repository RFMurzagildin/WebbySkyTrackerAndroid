package ru.itis.webbyskytracker.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ru.itis.webbyskytracker.data.model.HabitResponse
import ru.itis.webbyskytracker.data.storage.TokenStorage
import ru.itis.webbyskytracker.ui.ai.AiScreen
import ru.itis.webbyskytracker.ui.ai.AiViewModel
import ru.itis.webbyskytracker.ui.analytics.AnalyticsScreen
import ru.itis.webbyskytracker.ui.analytics.AnalyticsViewModel
import ru.itis.webbyskytracker.ui.habits.HabitsViewModel
import ru.itis.webbyskytracker.ui.metrics.DailyMetricsScreen
import ru.itis.webbyskytracker.ui.metrics.DailyMetricsViewModel
import ru.itis.webbyskytracker.ui.navigation.Screen
import java.time.LocalDate

private const val HABIT_LIMIT = 5

private val Pink   = Color(0xFFE8437A)
private val Orange = Color(0xFFFF8E53)
private val Yellow = Color(0xFFFFCE5C)

private val appGradient = Brush.horizontalGradient(listOf(Pink, Orange, Yellow))
private val bgGradient  = Brush.verticalGradient(
    listOf(Color(0xFFFFF0F5), Color(0xFFFFFCF2), Color(0xFFFFFFFF))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController      : NavController,
    habitsViewModel    : HabitsViewModel       = viewModel(),
    metricsViewModel   : DailyMetricsViewModel = viewModel(),
    analyticsViewModel : AnalyticsViewModel    = viewModel(),
    aiViewModel        : AiViewModel           = viewModel()
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(selectedTab) {
        when (selectedTab) {
            0 -> habitsViewModel.loadHabits()
            2 -> analyticsViewModel.loadAnalytics()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(bgGradient)) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            when (selectedTab) {
                                0    -> "Мои привычки"
                                1    -> "Метрики дня"
                                2    -> "Аналитика"
                                else -> "ИИ-совет"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    },
                    modifier = Modifier.background(appGradient),
                    colors   = TopAppBarDefaults.topAppBarColors(
                        containerColor          = Color.Transparent,
                        scrolledContainerColor  = Color.Transparent,
                        titleContentColor       = Color.White,
                        actionIconContentColor  = Color.White
                    ),
                    actions = {
                        when (selectedTab) {
                            0 -> IconButton(onClick = { habitsViewModel.loadHabits() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                            }
                            1 -> IconButton(onClick = { metricsViewModel.loadAll() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                            }
                            2 -> IconButton(onClick = { analyticsViewModel.loadAnalytics() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                            }
                            3 -> IconButton(onClick = { aiViewModel.loadLatest() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                            }
                        }
                        IconButton(onClick = {
                            TokenStorage.clear()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Выйти")
                        }
                    }
                )
            },
            bottomBar = {
                BottomNavBar(
                    selectedTab = selectedTab,
                    onTabChange = { selectedTab = it }
                )
            }
        ) { paddingValues ->
            when (selectedTab) {
                0 -> HabitsTabContent(
                    navController = navController,
                    viewModel     = habitsViewModel,
                    paddingValues = paddingValues
                )
                1 -> Box(modifier = Modifier.padding(paddingValues)) {
                    DailyMetricsScreen(viewModel = metricsViewModel)
                }
                2 -> Box(modifier = Modifier.padding(paddingValues)) {
                    AnalyticsScreen(viewModel = analyticsViewModel)
                }
                3 -> Box(modifier = Modifier.padding(paddingValues)) {
                    AiScreen(viewModel = aiViewModel)
                }
            }
        }
    }
}

@Composable
private fun BottomNavBar(selectedTab: Int, onTabChange: (Int) -> Unit) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick  = { onTabChange(0) },
            icon     = {
                Icon(
                    imageVector        = Icons.Outlined.CheckCircle,
                    contentDescription = "Привычки"
                )
            },
            label   = { Text("Привычки") },
            colors  = NavigationBarItemDefaults.colors(
                selectedIconColor   = Pink,
                selectedTextColor   = Pink,
                indicatorColor      = Pink.copy(alpha = 0.12f),
                unselectedIconColor = Color(0xFF9E9E9E),
                unselectedTextColor = Color(0xFF9E9E9E)
            )
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick  = { onTabChange(1) },
            icon     = {
                Icon(
                    imageVector        = Icons.Outlined.ShowChart,
                    contentDescription = "Метрики"
                )
            },
            label   = { Text("Метрики") },
            colors  = NavigationBarItemDefaults.colors(
                selectedIconColor   = Pink,
                selectedTextColor   = Pink,
                indicatorColor      = Pink.copy(alpha = 0.12f),
                unselectedIconColor = Color(0xFF9E9E9E),
                unselectedTextColor = Color(0xFF9E9E9E)
            )
        )
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick  = { onTabChange(2) },
            icon     = {
                Icon(
                    imageVector        = Icons.Outlined.BarChart,
                    contentDescription = "Аналитика"
                )
            },
            label   = { Text("Аналитика") },
            colors  = NavigationBarItemDefaults.colors(
                selectedIconColor   = Pink,
                selectedTextColor   = Pink,
                indicatorColor      = Pink.copy(alpha = 0.12f),
                unselectedIconColor = Color(0xFF9E9E9E),
                unselectedTextColor = Color(0xFF9E9E9E)
            )
        )
        NavigationBarItem(
            selected = selectedTab == 3,
            onClick  = { onTabChange(3) },
            icon     = {
                Icon(
                    imageVector        = Icons.Outlined.AutoAwesome,
                    contentDescription = "ИИ-совет"
                )
            },
            label   = { Text("ИИ") },
            colors  = NavigationBarItemDefaults.colors(
                selectedIconColor   = Pink,
                selectedTextColor   = Pink,
                indicatorColor      = Pink.copy(alpha = 0.12f),
                unselectedIconColor = Color(0xFF9E9E9E),
                unselectedTextColor = Color(0xFF9E9E9E)
            )
        )
    }
}

@Composable
private fun HabitsTabContent(
    navController : NavController,
    viewModel     : HabitsViewModel,
    paddingValues : PaddingValues
) {
    val uiState by viewModel.uiState.collectAsState()
    val today   = LocalDate.now()

    var showAddDialog    by remember { mutableStateOf(false) }
    var completionTarget by remember { mutableStateOf<Long?>(null) }
    var uncheckTarget    by remember { mutableStateOf<Long?>(null) }
    var deleteTarget     by remember { mutableStateOf<Long?>(null) }

    Box(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading && uiState.habits.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color    = Pink
                    )
                }

                uiState.error != null && uiState.habits.isEmpty() -> {
                    Column(
                        modifier            = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(uiState.error!!, color = Pink)
                        Spacer(Modifier.height(16.dp))
                        TextButton(onClick = { viewModel.loadHabits() }) {
                            Text("Повторить", color = Pink)
                        }
                    }
                }

                uiState.habits.isEmpty() -> {
                    Column(
                        modifier            = Modifier.align(Alignment.Center).padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("✨", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Нет привычек",
                            fontSize   = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color      = Color(0xFF424242)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Нажмите + чтобы добавить первую",
                            fontSize = 14.sp,
                            color    = Color(0xFF9E9E9E)
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier        = Modifier.fillMaxSize(),
                        contentPadding  = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            DateChip(label = formatTodayRu(today))
                            Spacer(Modifier.height(4.dp))
                        }
                        items(uiState.habits, key = { it.id }) { habit ->
                            HabitCard(
                                habit                 = habit,
                                isOperationInProgress = uiState.isLoading,
                                onCardClick           = { navController.navigate(Screen.HabitDetail.createRoute(habit.id)) },
                                onCheck               = { completionTarget = habit.id },
                                onUncheck             = { uncheckTarget    = habit.id },
                                onDelete              = { deleteTarget     = habit.id }
                            )
                        }
                        if (uiState.habits.size >= HABIT_LIMIT) {
                            item { HabitLimitBanner() }
                        }
                        item { Spacer(Modifier.height(80.dp)) }
                    }
                }
            }

            if (uiState.error != null && uiState.habits.isNotEmpty()) {
                Text(
                    uiState.error!!,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .background(Pink, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    color    = Color.White,
                    fontSize = 13.sp
                )
            }

            if (uiState.habits.size < HABIT_LIMIT) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 16.dp)
                ) {
                    GradientFab(onClick = { showAddDialog = true })
                }
            }
        }
    }

    if (showAddDialog) {
        AddHabitDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, color ->
                showAddDialog = false
                viewModel.createHabit(name, color)
            }
        )
    }

    completionTarget?.let { habitId ->
        CompletionNoteDialog(
            onDismiss = { completionTarget = null },
            onConfirm = { note ->
                completionTarget = null
                viewModel.markCompletion(habitId, note.ifBlank { null })
            }
        )
    }

    uncheckTarget?.let { habitId ->
        AlertDialog(
            onDismissRequest = { uncheckTarget = null },
            title            = { Text("Снять отметку?") },
            text             = { Text("Убрать отметку выполнения за сегодня?") },
            confirmButton    = {
                TextButton(onClick = { uncheckTarget = null; viewModel.removeCompletion(habitId) }) {
                    Text("Убрать", color = Pink)
                }
            },
            dismissButton    = {
                TextButton(onClick = { uncheckTarget = null }) { Text("Отмена") }
            }
        )
    }

    deleteTarget?.let { habitId ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title            = { Text("Удалить привычку?") },
            text             = { Text("Это действие нельзя отменить.") },
            confirmButton    = {
                TextButton(onClick = { deleteTarget = null; viewModel.deleteHabit(habitId) }) {
                    Text("Удалить", color = Pink)
                }
            },
            dismissButton    = {
                TextButton(onClick = { deleteTarget = null }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun HabitLimitBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFFF6B6B), Color(0xFFFF8E53), Color(0xFFFFCE5C))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Row(
                modifier          = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text("🏆", fontSize = 34.sp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text       = "5 привычек — это сила!",
                        color      = Color.White,
                        fontSize   = 16.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Ты уже работаешь над максимумом привычек. " +
                               "Психологи советуют сначала довести их до автоматизма — " +
                               "тогда они станут частью тебя, а не ежедневным усилием. " +
                               "Удали одну старую, чтобы открыть место для новой. 💪",
                        color      = Color.White.copy(alpha = 0.92f),
                        fontSize   = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun GradientFab(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .shadow(elevation = 8.dp, shape = CircleShape)
            .size(56.dp)
            .clip(CircleShape)
            .background(appGradient)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector        = Icons.Default.Add,
            contentDescription = "Добавить привычку",
            tint               = Color.White,
            modifier           = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun DateChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Pink.copy(alpha = 0.12f), Yellow.copy(alpha = 0.10f))
                )
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 13.sp, color = Color(0xFF7A3050), fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun HabitCard(
    habit                 : HabitResponse,
    isOperationInProgress : Boolean,
    onCardClick           : () -> Unit,
    onCheck               : () -> Unit,
    onUncheck             : () -> Unit,
    onDelete              : () -> Unit
) {
    val todayStr         = LocalDate.now().toString()
    val isCompletedToday = habit.completions.orEmpty().any { it.completedAt == todayStr }
    val accentColor      = parseHexColor(habit.color)

    Card(
        modifier  = Modifier.fillMaxWidth().clickable { onCardClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape     = RoundedCornerShape(14.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.00f to accentColor.copy(alpha = 0.13f),
                                0.40f to accentColor.copy(alpha = 0.03f),
                                1.00f to Color.Transparent
                            )
                        )
                    )
            )
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .height(76.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(accentColor.copy(alpha = 0.7f), accentColor)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        habit.name,
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 16.sp,
                        color      = Color(0xFF1A1A1A)
                    )
                    if (habit.streak > 0) {
                        Spacer(Modifier.height(5.dp))
                        StreakBadge(streak = habit.streak)
                    }
                }
                Checkbox(
                    checked          = isCompletedToday,
                    enabled          = !isOperationInProgress,
                    onCheckedChange  = { if (isCompletedToday) onUncheck() else onCheck() },
                    colors           = CheckboxDefaults.colors(
                        checkedColor   = accentColor,
                        uncheckedColor = Color(0xFFBDBDBD)
                    )
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Удалить",
                        tint               = Color(0xFFCCCCCC)
                    )
                }
            }
        }
    }
}

@Composable
private fun StreakBadge(streak: Int) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFFFF6B00).copy(alpha = 0.14f),
                        Color(0xFFFFCE5C).copy(alpha = 0.14f)
                    )
                )
            )
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            "🔥 $streak ${streakLabel(streak)}",
            fontSize   = 12.sp,
            color      = Color(0xFFCC5500),
            fontWeight = FontWeight.Medium
        )
    }
}


@Composable
private fun AddHabitDialog(onDismiss: () -> Unit, onConfirm: (name: String, color: String) -> Unit) {
    var name          by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("#4CAF50") }
    var nameError     by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title            = { Text("Новая привычка", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it; nameError = false },
                    label         = { Text("Название") },
                    isError       = nameError,
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth()
                )
                if (nameError) {
                    Text(
                        "Введите название",
                        color    = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text("Цвет", fontSize = 13.sp, color = Color(0xFF9E9E9E))
                Spacer(Modifier.height(8.dp))
                ColorPicker(
                    selectedColor    = selectedColor,
                    onColorSelected  = { selectedColor = it }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) nameError = true else onConfirm(name.trim(), selectedColor)
            }) { Text("Создать", color = Pink) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
private fun CompletionNoteDialog(onDismiss: () -> Unit, onConfirm: (note: String) -> Unit) {
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title            = { Text("Отметить выполнение", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value         = note,
                onValueChange = { note = it },
                label         = { Text("Заметка (необязательно)") },
                modifier      = Modifier.fillMaxWidth(),
                maxLines      = 3
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(note) }) { Text("Отметить", color = Pink) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}


@Composable
private fun ColorPicker(selectedColor: String, onColorSelected: (String) -> Unit) {
    val row1 = listOf("#E8437A", "#4CAF50", "#2196F3", "#FF9800")
    val row2 = listOf("#9C27B0", "#F44336", "#00BCD4", "#FFCE5C")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row1.forEach { hex -> ColorCircle(hex, hex == selectedColor, onColorSelected) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row2.forEach { hex -> ColorCircle(hex, hex == selectedColor, onColorSelected) }
        }
    }
}

@Composable
private fun ColorCircle(colorHex: String, isSelected: Boolean, onClick: (String) -> Unit) {
    val color = parseHexColor(colorHex)
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(color)
            .then(
                if (isSelected) Modifier.border(3.dp, Color.Black.copy(alpha = 0.35f), CircleShape)
                else Modifier
            )
            .clickable { onClick(colorHex) }
    )
}

private fun parseHexColor(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: Exception) {
    Color(0xFF4CAF50)
}

private fun streakLabel(streak: Int): String = when {
    streak % 100 in 11..19 -> "дней"
    streak % 10 == 1       -> "день"
    streak % 10 in 2..4    -> "дня"
    else                   -> "дней"
}

private fun formatTodayRu(date: LocalDate): String {
    val days   = listOf("", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
    val months = listOf("", "января", "февраля", "марта", "апреля", "мая", "июня",
        "июля", "августа", "сентября", "октября", "ноября", "декабря")
    return "${days[date.dayOfWeek.value]}, ${date.dayOfMonth} ${months[date.monthValue]}"
}
