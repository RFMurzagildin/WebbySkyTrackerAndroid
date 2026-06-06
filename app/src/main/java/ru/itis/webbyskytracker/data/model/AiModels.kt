package ru.itis.webbyskytracker.data.model

data class RecommendationResponse(
    val id: Long = 0,
    val generatedAt: String = "",
    val modelUsed: String = "",
    val content: String = "",
    val isToday: Boolean = false,
    val generatedTodayCount: Int = 0,
    val dailyLimit: Int = 1
)
