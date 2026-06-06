package ru.itis.webbyskytracker.ui.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val Pink        = Color(0xFFE8437A)
private val Orange      = Color(0xFFFF8E53)
private val Yellow      = Color(0xFFFFCE5C)
private val appGradient = Brush.horizontalGradient(listOf(Pink, Orange, Yellow))
private val bgGradient  = Brush.verticalGradient(
    listOf(Color(0xFFFFF0F5), Color(0xFFFFFCF2), Color(0xFFFFFFFF))
)

@Composable
fun AiScreen(viewModel: AiViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(bgGradient)) {
        LazyColumn(
            modifier       = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {

            if (state.isGenerating) {
                item { GeneratingCard() }
                return@LazyColumn
            }

            if (state.error != null) {
                item {
                    ErrorCard(
                        message = state.error!!,
                        onRetry = viewModel::loadLatest
                    )
                }
            }

            if (!state.isGenerating && state.recommendation == null && state.error == null) {
                item { EmptyState() }
            }

            state.recommendation?.let { rec ->
                item {
                    RecommendationCard(
                        content      = rec.content,
                        generatedAt  = rec.generatedAt,
                        modelUsed    = rec.modelUsed
                    )
                }
                item { Spacer(Modifier.height(12.dp)) }
            }

            if (!state.isGenerating) {
                item {
                    ActionButtons(
                        hasRecommendation = state.recommendation != null,
                        limitReached      = state.limitReached,
                        isLoading         = state.isLoading,
                        onGenerate        = viewModel::generate,
                        onForceRegenerate = viewModel::forceRegenerate
                    )
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun GeneratingCard() {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        shape     = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier            = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(color = Pink, modifier = Modifier.size(48.dp), strokeWidth = 3.dp)
            Spacer(Modifier.height(20.dp))
            Text(
                "ИИ анализирует твои данные...",
                fontSize   = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color      = Color(0xFF1A1A1A)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Это может занять до 1–2 минут.\nПожалуйста, подожди.",
                fontSize   = 13.sp,
                color      = Color(0xFF9E9E9E),
                textAlign  = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun RecommendationCard(content: String, generatedAt: String, modelUsed: String) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape     = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(appGradient)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("✨ ИИ-совет", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    formatDateTime(generatedAt),
                    fontSize = 11.sp,
                    color    = Color(0xFFBDBDBD)
                )
            }

            Spacer(Modifier.height(16.dp))

            RecommendationText(content)

            Spacer(Modifier.height(12.dp))

            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFF5F5F5))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "🤖 $modelUsed",
                        fontSize = 10.sp,
                        color    = Color(0xFF9E9E9E)
                    )
                }
            }
        }
    }
}

private fun parseInlineMarkdown(
    raw       : String,
    baseColor : Color
): androidx.compose.ui.text.AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < raw.length) {
        when {
            raw.startsWith("**", i) -> {
                val end = raw.indexOf("**", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) {
                        append(raw.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append(raw[i]); i++
                }
            }
            raw.startsWith("*", i) -> {
                val end = raw.indexOf("*", i + 1)
                if (end != -1) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = baseColor)) {
                        append(raw.substring(i + 1, end))
                    }
                    i = end + 1
                } else {
                    append(raw[i]); i++
                }
            }
            else -> { append(raw[i]); i++ }
        }
    }
}

@Composable
private fun RecommendationText(content: String) {
    val bodyColor = Color(0xFF424242)
    val lines = content.trim().lines()

    Column {
        lines.forEach { line ->
            when {
                line.startsWith("### ") -> {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text       = line.removePrefix("### ").trim(),
                        fontSize   = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Color(0xFF1A1A1A)
                    )
                    Spacer(Modifier.height(6.dp))
                }
                line.startsWith("## ") -> {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text       = line.removePrefix("## ").trim(),
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = Color(0xFF333333)
                    )
                    Spacer(Modifier.height(4.dp))
                }
                line.matches(Regex("^\\d+\\..*")) -> {
                    val num  = line.substringBefore(".").trim()
                    val body = line.substringAfter(". ").trim()
                    Row(modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)) {
                        Text(
                            text       = "$num.",
                            fontSize   = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Pink,
                            modifier   = Modifier.width(22.dp)
                        )
                        Text(
                            text       = parseInlineMarkdown(body, bodyColor),
                            fontSize   = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
                line.startsWith("•") || line.startsWith("-") -> {
                    val body = line.trimStart('•', '-', ' ')
                    Row(modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)) {
                        Text("•  ", fontSize = 14.sp, color = Pink)
                        Text(
                            text       = parseInlineMarkdown(body, bodyColor),
                            fontSize   = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
                line.isBlank() -> Spacer(Modifier.height(4.dp))
                else -> {
                    Text(
                        text       = parseInlineMarkdown(line, bodyColor),
                        fontSize   = 14.sp,
                        lineHeight = 21.sp,
                        modifier   = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionButtons(
    hasRecommendation : Boolean,
    limitReached      : Boolean,
    isLoading         : Boolean,
    onGenerate        : () -> Unit,
    onForceRegenerate : () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        if (!hasRecommendation) {
            GradientButton(
                text      = "✨ Получить ИИ-совет",
                enabled   = !isLoading,
                isLoading = isLoading,
                onClick   = onGenerate
            )
        } else {
            if (!limitReached) {
                GradientButton(
                    text      = "🔄 Новый совет",
                    enabled   = !isLoading,
                    isLoading = isLoading,
                    onClick   = onGenerate
                )
            } else {
                LimitReachedBanner()
                Spacer(Modifier.height(10.dp))
                OutlinedActionButton(
                    text    = "↺ Обновить всё равно",
                    onClick = onForceRegenerate
                )
            }
        }
    }
}

@Composable
private fun LimitReachedBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFFFF8E1))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🕐", fontSize = 20.sp)
        Spacer(Modifier.width(10.dp))
        Text(
            "Дневной лимит исчерпан. Следующий совет — завтра. Хочешь обновить прямо сейчас?",
            fontSize   = 13.sp,
            color      = Color(0xFF795548),
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier            = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🤖", fontSize = 56.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            "Твой ИИ-коуч готов",
            fontSize   = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color      = Color(0xFF424242)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Нажми кнопку ниже, чтобы получить персональные рекомендации " +
            "по привычкам и метрикам от локальной языковой модели.",
            fontSize   = 14.sp,
            color      = Color(0xFF9E9E9E),
            textAlign  = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ErrorCard(message: String, onRetry: () -> Unit) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape     = RoundedCornerShape(14.dp),
        colors    = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("⚠️ $message", fontSize = 13.sp, color = Color(0xFFC62828), lineHeight = 18.sp)
            Spacer(Modifier.height(10.dp))
            Text(
                "Повторить",
                fontSize   = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color      = Pink,
                modifier   = Modifier.clickable { onRetry() }
            )
        }
    }
}

@Composable
private fun GradientButton(
    text      : String,
    enabled   : Boolean = true,
    isLoading : Boolean = false,
    onClick   : () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = if (enabled) 6.dp else 0.dp, shape = RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .height(56.dp)
            .background(if (enabled) appGradient else Brush.horizontalGradient(listOf(Color(0xFFBDBDBD), Color(0xFFBDBDBD))))
            .clickable(
                enabled           = enabled && !isLoading,
                interactionSource = remember { MutableInteractionSource() },
                indication        = null,
                onClick           = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        } else {
            Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun OutlinedActionButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .height(50.dp)
            .background(Color.White)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication        = null,
                onClick           = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color(0xFF9E9E9E), fontSize = 15.sp)
    }
}

private fun formatDateTime(raw: String): String = try {
    val dt = LocalDateTime.parse(raw.take(19))
    dt.format(DateTimeFormatter.ofPattern("d MMM, HH:mm",
        java.util.Locale("ru")))
} catch (e: Exception) { raw }
