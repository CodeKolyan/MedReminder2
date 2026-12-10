package com.example.medreminder

import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleProvider @Inject constructor() {

    fun getNextOccurrence(reminder: Reminder, time: ReminderTime, now: Long = System.currentTimeMillis()): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, time.hour)
            set(Calendar.MINUTE, time.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Если время уже прошло сегодня, начинаем поиск со следующего дня
        if (calendar.timeInMillis <= now) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        when (reminder.schedule) {
            CustomSchedule.EVERY_DAY -> return calendar.timeInMillis
            
            CustomSchedule.EVERY_OTHER_DAY -> {
                val startCal = Calendar.getInstance().apply { 
                    timeInMillis = reminder.createdAt 
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                
                var result = calendar.timeInMillis
                while (true) {
                    val daysDiff = ((result - startCal.timeInMillis) / 86400000L).toInt()
                    if (daysDiff % 2 == 0) return result
                    
                    val nextCal = Calendar.getInstance().apply { timeInMillis = result }
                    nextCal.add(Calendar.DAY_OF_YEAR, 1)
                    result = nextCal.timeInMillis
                }
            }
            
            CustomSchedule.CUSTOM_DAYS -> {
                if (reminder.selectedDays.isEmpty()) return calendar.timeInMillis
                
                val resultCal = calendar
                while (true) {
                    val dayOfWeek = resultCal.get(Calendar.DAY_OF_WEEK)
                    val mappedDay = if (dayOfWeek == Calendar.SUNDAY) 7 else dayOfWeek - 1
                    if (reminder.selectedDays.contains(mappedDay)) return resultCal.timeInMillis
                    resultCal.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
        }
    }
}
