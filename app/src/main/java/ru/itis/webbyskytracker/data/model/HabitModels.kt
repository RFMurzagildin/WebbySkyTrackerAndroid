package ru.itis.webbyskytracker.data.model

data class CompletionInfo(
    val completedAt: String = "",
    val note: String? = null
)

data class HabitResponse(
    val id: Long = 0,
    val userId: Long = 0,
    val name: String = "",
    val color: String = "#4CAF50",
    val isActive: Boolean = true,
    val createdAt: String = "",
    val streak: Int = 0,
    val completions: List<CompletionInfo>? = null
)

data class CreateHabitRequest(
    val name: String,
    val color: String
)

data class UpdateHabitRequest(
    val name: String,
    val color: String,
    val isActive: Boolean
)

data class CreateCompletionRequest(
    val habitId: Long,
    val completedAt: String,
    val note: String?
)

data class CompletionResponse(
    val id: Long = 0,
    val habitId: Long = 0,
    val habitName: String = "",
    val completedAt: String = "",
    val note: String? = null,
    val createdAt: String = ""
)
