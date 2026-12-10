package com.example.medreminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.*

class ScheduleProviderTest {

    private val scheduleProvider = ScheduleProvider()

    @Test
    fun `EVERY_DAY schedule should return tomorrow if time has passed today`() {
        val now = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
        }.timeInMillis

        val reminder = createReminder(CustomSchedule.EVERY_DAY)
        val time = ReminderTime(hour = 8, minute = 0)

        val next = scheduleProvider.getNextOccurrence(reminder, time, now)
        
        val resultCal = Calendar.getInstance().apply { timeInMillis = next }
        val nowCal = Calendar.getInstance().apply { timeInMillis = now }
        
        assertEquals(8, resultCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, resultCal.get(Calendar.MINUTE))
        assertEquals(nowCal.get(Calendar.DAY_OF_YEAR) + 1, resultCal.get(Calendar.DAY_OF_YEAR))
    }

    @Test
    fun `CUSTOM_DAYS schedule should return next Monday if today is Tuesday and only Monday is selected`() {
        // Tuesday
        val now = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, Calendar.TUESDAY)
            set(Calendar.HOUR_OF_DAY, 10)
        }.timeInMillis

        val reminder = createReminder(CustomSchedule.CUSTOM_DAYS, selectedDays = listOf(1)) // Monday
        val time = ReminderTime(hour = 8, minute = 0)

        val next = scheduleProvider.getNextOccurrence(reminder, time, now)
        
        val resultCal = Calendar.getInstance().apply { timeInMillis = next }
        assertEquals(Calendar.MONDAY, resultCal.get(Calendar.DAY_OF_WEEK))
        assertTrue(next > now)
    }

    private fun createReminder(
        schedule: CustomSchedule,
        selectedDays: List<Int> = emptyList()
    ) = Reminder(
        id = 1,
        name = "Test",
        times = emptyList(),
        isActive = true,
        schedule = schedule,
        selectedDays = selectedDays,
        notificationType = NotificationType.NORMAL,
        createdAt = System.currentTimeMillis()
    )
}
