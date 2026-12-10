package com.example.medreminder

fun ReminderEntity.toReminder(): Reminder {
    return Reminder(
        id = id,
        name = name,
        times = times,
        isActive = isActive,
        schedule = schedule,
        selectedDays = selectedDays,
        notificationType = notificationType,
        soundName = soundName,
        doctorNote = doctorNote,
        iconType = iconType,
        createdAt = createdAt
    )
}

fun Reminder.toEntity(): ReminderEntity {
    return ReminderEntity(
        id = id,
        name = name,
        times = times,
        isActive = isActive,
        schedule = schedule,
        selectedDays = selectedDays,
        notificationType = notificationType,
        soundName = soundName,
        doctorNote = doctorNote,
        iconType = iconType,
        createdAt = createdAt
    )
}
