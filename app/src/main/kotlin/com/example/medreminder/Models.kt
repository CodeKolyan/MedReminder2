package com.example.medreminder

enum class CustomSchedule {
    EVERY_DAY,
    EVERY_OTHER_DAY,
    CUSTOM_DAYS
}

enum class NotificationType {
    NORMAL,   // обычное уведомление
    LOUD      // громкое с экраном
}

data class ReminderTime(
    val id: Int = 0,
    val hour: Int,
    val minute: Int
)

data class Reminder(
    val id: Int = 0,
    val name: String,
    val times: List<ReminderTime>,
    val isActive: Boolean = true,
    val schedule: CustomSchedule = CustomSchedule.EVERY_DAY,
    val selectedDays: List<Int> = emptyList(),
    val notificationType: NotificationType = NotificationType.NORMAL,
    val soundName: String? = null,
    val doctorNote: String = "",
    val iconType: String = "pill",
    val createdAt: Long = System.currentTimeMillis()
)

data class WellBeingEntry(
    val id: Int = 0,
    val timestamp: Long,
    val rating: Int, // 1-5
    val note: String = ""
)

// Вспомогательный класс для UI статусов
data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
