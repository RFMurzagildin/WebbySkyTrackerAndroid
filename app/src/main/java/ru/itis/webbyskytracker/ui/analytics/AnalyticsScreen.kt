package ru.itis.webbyskytracker.ui.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.abs

private val Pink        = Color(0xFFE8437A)
private val Orange      = Color(0xFFFF8E53)
private val Yellow      = Color(0xFFFFCE5C)
private val appGradient = Brush.horizontalGradient(listOf(Pink, Orange, Yellow))
private val bgGradient  = Brush.verticalGradient(
    listOf(Color(0xFFFFF0F5), Color(0xFFFFFCF2), Color(0xFFFFFFFF))
)

private val CorrGreen  = Color(0xFF2E7D32)
private val CorrRed    = Color(0xFFC62828)
private val CorrGrey   = Color(0xFF757575)

@Composable
fun AnalyticsScreen(viewModel: AnalyticsViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(bgGradient)) {
        when {
            state.isLoading -> CircularProgressIndicator(
                color    = Pink,
                modifier = Modifier.align(Alignment.Center)
            )

            state.totalAll == 0 -> EmptyState()

            else -> LazyColumn(
                modifier       = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    PeriodSelector(
                        selected     = state.selectedPeriod,
                        totalEntries = state.totalEntries,
                        totalAll     = state.totalAll,
                        onSelect     = viewModel::setPeriod
                    )
                }
                if (state.error != null) {
                    item {
                        Text(
                            state.error!!,
                            color    = Pink,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }
                }
                if (state.totalEntries == 0) {
                    item { NoEntriesInWindow() }
                    return@LazyColumn
                }
                if (state.averages.isNotEmpty()) {
                    item { SectionTitle("Средние показатели") }
                    item { AveragesGrid(state.averages) }
                }
                if (state.trends.isNotEmpty()) {
                    item { SectionTitle("Тренды") }
                    items(state.trends) { trend ->
                        TrendCard(trend)
                    }
                }
                item { SectionTitle("Корреляции") }

                if (state.correlations.isEmpty()) {
                    item { NotEnoughDataCard() }
                } else {
                    if (state.totalEntries < 5) {
                        item { FewDataWarning(state.totalEntries) }
                    }
                    items(state.correlations) { corr ->
                        CorrelationCard(corr)
                    }
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
private fun PeriodSelector(
    selected     : AnalyticsPeriod,
    totalEntries : Int,
    totalAll     : Int,
    onSelect     : (AnalyticsPeriod) -> Unit
) {
    Column(modifier = Modifier.padding(top = 10.dp)) {
        LazyRow(
            modifier              = Modifier.fillMaxWidth(),
            contentPadding        = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AnalyticsPeriod.entries.toTypedArray()) { period ->
                val isSelected = period == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (isSelected) appGradient
                            else Brush.horizontalGradient(listOf(Color(0xFFF0F0EE), Color(0xFFF0F0EE)))
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication        = null
                        ) { onSelect(period) }
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text       = period.label,
                        color      = if (isSelected) Color.White else Color(0xFF616161),
                        fontSize   = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
        val suffix = if (selected != AnalyticsPeriod.ALL && totalAll > totalEntries)
            " из $totalAll" else ""
        Text(
            text     = "Анализируется $totalEntries$suffix ${entryLabel(totalEntries)}",
            fontSize = 12.sp,
            color    = Color(0xFF9E9E9E),
            modifier = Modifier.padding(start = 20.dp, top = 6.dp, bottom = 2.dp)
        )
    }
}
@Composable
private fun NoEntriesInWindow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFFFF8E1))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🕐", fontSize = 22.sp)
        Spacer(Modifier.width(12.dp))
        Text(
            "Нет данных в выбранном периоде. Попробуй выбрать другой диапазон.",
            fontSize   = 13.sp,
            color      = Color(0xFF795548),
            lineHeight = 18.sp
        )
    }
}
@Composable
private fun SectionTitle(text: String) {
    Text(
        text       = text,
        fontSize   = 16.sp,
        fontWeight = FontWeight.Bold,
        color      = Color(0xFF1A1A1A),
        modifier   = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 6.dp)
    )
}

@Composable
private fun AveragesGrid(items: List<AvgItem>) {
    val rows = items.chunked(2)
    Column(
        modifier            = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { item ->
                    AvgCard(item, modifier = Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AvgCard(item: AvgItem, modifier: Modifier = Modifier) {
    val barColor = avgBarColor(item.ratio)

    Card(
        modifier  = modifier,
        shape     = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.emoji, fontSize = 18.sp)
                Spacer(Modifier.width(6.dp))
                Text(item.label, fontSize = 13.sp, color = Color(0xFF757575))
            }
            Spacer(Modifier.height(8.dp))
            Text(item.text, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFF0F0F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.ratio.toFloat().coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(barColor)
                )
            }
        }
    }
}

@Composable
private fun TrendCard(trend: TrendLine) {
    val lineColor = Color(trend.color or 0xFF000000.toLong())

    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(trend.emoji, fontSize = 18.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    trend.label,
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = Color(0xFF1A1A1A)
                )
                Spacer(Modifier.weight(1f))
                if (trend.points.size >= 2) {
                    val first = trend.points.first().value
                    val last  = trend.points.last().value
                    val delta = last - first
                    DeltaBadge(delta)
                }
            }
            Spacer(Modifier.height(12.dp))
            SparkLine(
                points   = trend.points,
                maxVal   = trend.maxVal,
                color    = lineColor,
                modifier = Modifier.fillMaxWidth().height(70.dp)
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                trend.points.forEachIndexed { i, pt ->
                    val showLabel = i == 0 || i == trend.points.lastIndex ||
                            (trend.points.size <= 7)
                    if (showLabel) {
                        Text(
                            text      = pt.label,
                            fontSize  = 9.sp,
                            color     = Color(0xFF9E9E9E),
                            textAlign = TextAlign.Center,
                            modifier  = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DeltaBadge(delta: Double) {
    val positive = delta >= 0
    val bgColor  = if (positive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    val txtColor = if (positive) Color(0xFF2E7D32) else Color(0xFFC62828)
    val sign     = if (positive) "+" else ""

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text       = "$sign%.1f".format(delta),
            fontSize   = 12.sp,
            color      = txtColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SparkLine(
    points   : List<SparkPoint>,
    maxVal   : Double,
    color    : Color,
    modifier : Modifier = Modifier
) {
    if (points.size < 2) return

    Canvas(modifier = modifier) {
        val n       = points.size
        val pad     = 8.dp.toPx()
        val w       = size.width
        val h       = size.height
        val xStep   = if (n > 1) (w - 2 * pad) / (n - 1) else 0f
        val yScale  = (h - 2 * pad) / maxVal.toFloat()

        fun xOf(i: Int) = pad + i * xStep
        fun yOf(v: Double) = h - pad - (v * yScale).toFloat()

        val fillPath = Path().apply {
            moveTo(xOf(0), h - pad)
            lineTo(xOf(0), yOf(points[0].value))
            for (i in 1 until n) lineTo(xOf(i), yOf(points[i].value))
            lineTo(xOf(n - 1), h - pad)
            close()
        }
        drawPath(
            path  = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.25f), color.copy(alpha = 0.02f)),
                startY = 0f, endY = h
            )
        )

        val linePath = Path().apply {
            moveTo(xOf(0), yOf(points[0].value))
            for (i in 1 until n) lineTo(xOf(i), yOf(points[i].value))
        }
        drawPath(
            path  = linePath,
            color = color,
            style = Stroke(
                width = 2.5.dp.toPx(),
                cap   = StrokeCap.Round,
                join  = StrokeJoin.Round
            )
        )

        for (i in points.indices) {
            drawCircle(color  = color,        radius = 4.dp.toPx(), center = Offset(xOf(i), yOf(points[i].value)))
            drawCircle(color  = Color.White,  radius = 2.dp.toPx(), center = Offset(xOf(i), yOf(points[i].value)))
        }
    }
}

@Composable
private fun CorrelationCard(corr: CorrelationItem) {
    val r         = corr.value
    val corrColor = corrColor(r)

    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${corr.emoji1} ${corr.name1}", fontSize = 14.sp, color = Color(0xFF424242))
                Text(
                    "  →  ",
                    fontSize   = 14.sp,
                    color      = Color(0xFFBDBDBD),
                    fontWeight = FontWeight.Bold
                )
                Text("${corr.emoji2} ${corr.name2}", fontSize = 14.sp, color = Color(0xFF424242))
                Spacer(Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(corrColor.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text       = (if (r >= 0) "+" else "") + "%.2f".format(r),
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color      = corrColor
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            CorrelationBar(r, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("−1  слабее", fontSize = 9.sp, color = Color(0xFF9E9E9E))
                Text("сильнее  +1", fontSize = 9.sp, color = Color(0xFF9E9E9E))
            }

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(corrColor)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text     = corrInterpretation(r),
                    fontSize = 13.sp,
                    color    = Color(0xFF424242)
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text     = "${corr.dataPoints} набл.",
                    fontSize = 11.sp,
                    color    = Color(0xFFBDBDBD)
                )
            }

            val hint = corrHint(corr.name1, corr.name2, r)
            if (hint != null) {
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(corrColor.copy(alpha = 0.07f))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text     = "💡 $hint",
                        fontSize = 12.sp,
                        color    = corrColor,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CorrelationBar(value: Double, modifier: Modifier = Modifier) {
    val clamp = value.coerceIn(-1.0, 1.0)
    val color = corrColor(value)

    Canvas(modifier = modifier.height(10.dp)) {
        val w  = size.width
        val h  = size.height
        val cx = w / 2f
        val cr = CornerRadius(h / 2f)

        drawRoundRect(color = Color(0xFFF0F0F0), cornerRadius = cr, size = Size(w, h))

        val barW = (abs(clamp) * cx).toFloat()
        if (barW > 0f) {
            val left = if (clamp >= 0) cx else cx - barW
            drawRoundRect(
                color       = color,
                topLeft     = Offset(left, 0f),
                size        = Size(barW, h),
                cornerRadius = cr
            )
        }

        drawLine(
            color       = Color(0xFFCCCCCC),
            start       = Offset(cx, 0f),
            end         = Offset(cx, h),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}

@Composable
private fun NotEnoughDataCard() {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
    ) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text("📊", fontSize = 24.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "Нужно больше данных",
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 15.sp,
                    color      = Color(0xFF5D4037)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Для расчёта корреляций нужно минимум 3 дня с заполненными метриками. " +
                    "Продолжай вести дневник — вскоре появятся интересные закономерности!",
                    fontSize   = 13.sp,
                    color      = Color(0xFF795548),
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun FewDataWarning(days: Int) {
    Row(
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⚠️", fontSize = 13.sp)
        Spacer(Modifier.width(6.dp))
        Text(
            "Данных пока немного ($days дн.) — корреляции предварительные",
            fontSize = 12.sp,
            color    = Color(0xFF9E9E9E),
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier            = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("📈", fontSize = 56.sp)
        Spacer(Modifier.height(20.dp))
        Text(
            "Аналитика пока недоступна",
            fontSize   = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color      = Color(0xFF424242)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Начни заполнять ежедневные метрики, и здесь появятся графики трендов и корреляций между твоими показателями.",
            fontSize   = 14.sp,
            color      = Color(0xFF9E9E9E),
            textAlign  = TextAlign.Center,
            lineHeight = 20.sp
        )
    }
}

private fun corrColor(r: Double): Color = when {
    r >=  0.5 -> CorrGreen
    r >=  0.2 -> Color(0xFF7CB342)
    r <= -0.5 -> CorrRed
    r <= -0.2 -> Color(0xFFFF7043)
    else      -> CorrGrey
}

private fun corrInterpretation(r: Double): String = when {
    r >=  0.7 -> "Сильная положительная связь"
    r >=  0.4 -> "Умеренная положительная связь"
    r >=  0.2 -> "Слабая положительная связь"
    r <= -0.7 -> "Сильная отрицательная связь"
    r <= -0.4 -> "Умеренная отрицательная связь"
    r <= -0.2 -> "Слабая отрицательная связь"
    else      -> "Связь практически отсутствует"
}

private fun corrHint(name1: String, name2: String, r: Double): String? {
    if (abs(r) < 0.3) return null
    val direction = if (r > 0) "больше" else "меньше"
    return "Чем ${direction.replace("больше", "лучше")} ${name1.lowercase()}, " +
           "тем ${if (r > 0) "выше" else "ниже"} ${name2.lowercase()}"
}

private fun avgBarColor(ratio: Double): Color {
    val r = ratio.coerceIn(0.0, 1.0)
    return when {
        r >= 0.7 -> Color(0xFF4CAF50)
        r >= 0.4 -> Color(0xFFFF8E53)
        else     -> Color(0xFFE8437A)
    }
}

private fun entryLabel(n: Int): String = when {
    n % 100 in 11..19 -> "записей"
    n % 10 == 1       -> "запись"
    n % 10 in 2..4    -> "записи"
    else              -> "записей"
}
