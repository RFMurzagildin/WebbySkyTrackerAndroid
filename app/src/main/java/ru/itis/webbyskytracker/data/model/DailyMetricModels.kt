package ru.itis.webbyskytracker.data.model

data class DailyMetricResponse(
    val id: Long = 0,
    val userId: Long = 0,
    val date: String = "",
    val sleepHours: Float? = null,
    val mood: Int? = null,
    val productivity: Int? = null,
    val energy: Int? = null,
    val waterGlasses: Int? = null,
    val exerciseMinutes: Int? = null,
    val note: String? = null,
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class SaveDailyMetricRequest(
    val date: String? = null,
    val sleepHours: Float? = null,
    val mood: Int? = null,
    val productivity: Int? = null,
    val energy: Int? = null,
    val waterGlasses: Int? = null,
    val exerciseMinutes: Int? = null,
    val note: String? = null
)
