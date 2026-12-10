package com.example.medreminder

import androidx.compose.ui.graphics.Color
import java.util.*

object DateUtils {
    fun isSameDay(c1: Calendar, c2: Calendar): Boolean {
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) && 
               c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }

    fun getDayStatus(date: Calendar, reminders: List<Reminder>, history: List<ReminderHistoryEntity>): Color? {
        val today = Calendar.getInstance()
        
        val plannedReminders = reminders.filter { r ->
            val createCal = Calendar.getInstance().apply { timeInMillis = r.createdAt }
            createCal.set(Calendar.HOUR_OF_DAY, 0); createCal.set(Calendar.MINUTE, 0); createCal.set(Calendar.SECOND, 0); createCal.set(Calendar.MILLISECOND, 0)
            val targetCal = (date.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
            
            val hasHistory = history.any { it.reminderId == r.id && isSameDay(date, Calendar.getInstance().apply { timeInMillis = it.timestamp }) }
            !targetCal.before(createCal) && (r.isActive || hasHistory)
        }.filter { r ->
            when (r.schedule) {
                CustomSchedule.EVERY_DAY -> true
                CustomSchedule.EVERY_OTHER_DAY -> {
                    val epoch = Calendar.getInstance().apply { set(2024, 0, 1) }.timeInMillis
                    val diff = (date.timeInMillis - epoch) / (86400000)
                    diff % 2 == 0L
                }
                CustomSchedule.CUSTOM_DAYS -> r.selectedDays.contains((date.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1)
            }
        }

        if (plannedReminders.isEmpty()) return null

        var hasMissed = false
        var hasSkipped = false
        var totalPlanned = 0
        var totalTaken = 0

        plannedReminders.forEach { reminder ->
            reminder.times.forEach { time ->
                totalPlanned++
                val record = history.find { 
                    it.reminderId == reminder.id && 
                    it.hour == time.hour && 
                    it.minute == time.minute && 
                    isSameDay(date, Calendar.getInstance().apply { timeInMillis = it.timestamp }) 
                }

                when {
                    record?.status == "TAKEN" -> totalTaken++
                    record?.status == "SKIPPED" -> hasSkipped = true
                    else -> {
                        val isPast = isSameDay(date, today) && 
                                    (time.hour < today.get(Calendar.HOUR_OF_DAY) || 
                                    (time.hour == today.get(Calendar.HOUR_OF_DAY) && time.minute < today.get(Calendar.MINUTE)))
                                    || date.before(today)
                        if (isPast && reminder.isActive) hasMissed = true
                    }
                }
            }
        }

        return when {
            hasMissed -> Color(0xFFE53935)
            hasSkipped -> Color(0xFFFB8C00)
            totalTaken == totalPlanned && totalPlanned > 0 -> Color(0xFF43A047)
            else -> null
        }
    }

    fun calculateStreak(history: List<ReminderHistoryEntity>): Int {
        if (history.isEmpty()) return 0
        
        val takenDates = history.filter { it.status == "TAKEN" }
            .map { 
                val cal = Calendar.getInstance()
                cal.timeInMillis = it.timestamp
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }.distinct().sortedDescending()

        if (takenDates.isEmpty()) return 0

        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        var currentStreak = 0
        var expectedDate = takenDates.first()
        
        if (expectedDate < today - 86400000) return 0

        for (date in takenDates) {
            if (date == expectedDate) {
                currentStreak++
                expectedDate -= 86400000
            } else {
                break
            }
        }
        
        return currentStreak
    }
}
