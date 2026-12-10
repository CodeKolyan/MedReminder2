package com.example.medreminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.*

class DateUtilsTest {

    @Test
    fun `isSameDay should return true for same day`() {
        val cal1 = Calendar.getInstance().apply {
            set(2024, Calendar.MAY, 24, 10, 0)
        }
        val cal2 = Calendar.getInstance().apply {
            set(2024, Calendar.MAY, 24, 15, 30)
        }
        
        assertTrue(DateUtils.isSameDay(cal1, cal2))
    }

    @Test
    fun `isSameDay should return false for different days`() {
        val cal1 = Calendar.getInstance().apply {
            set(2024, Calendar.MAY, 24)
        }
        val cal2 = Calendar.getInstance().apply {
            set(2024, Calendar.MAY, 25)
        }
        
        assertFalse(DateUtils.isSameDay(cal1, cal2))
    }

    @Test
    fun `calculateStreak should return correct count`() {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        
        val yesterday = today - 86400000
        val dayBeforeYesterday = yesterday - 86400000
        
        val history = listOf(
            ReminderHistoryEntity(id = 1, reminderId = 101, timestamp = today, status = "TAKEN", hour = 8, minute = 0),
            ReminderHistoryEntity(id = 2, reminderId = 101, timestamp = yesterday, status = "TAKEN", hour = 8, minute = 0),
            ReminderHistoryEntity(id = 3, reminderId = 101, timestamp = dayBeforeYesterday, status = "TAKEN", hour = 8, minute = 0)
        )
        
        val streak = DateUtils.calculateStreak(history)
        assertEquals(3, streak)
    }

    @Test
    fun `calculateStreak should return 0 if today and yesterday are missed`() {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        
        val threeDaysAgo = today - (86400000 * 3)
        
        val history = listOf(
            ReminderHistoryEntity(id = 1, reminderId = 101, timestamp = threeDaysAgo, status = "TAKEN", hour = 8, minute = 0)
        )
        
        val streak = DateUtils.calculateStreak(history)
        assertEquals(0, streak)
    }
}
