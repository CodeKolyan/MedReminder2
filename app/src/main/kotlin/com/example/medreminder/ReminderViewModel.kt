package com.example.medreminder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val repository: ReminderRepository
) : ViewModel() {

    val allReminders: Flow<List<ReminderEntity>> = repository.allReminders
    val medicalProfile: Flow<MedicalProfileEntity?> = repository.medicalProfile
    val allWellBeingEntries: Flow<List<WellBeingEntity>> = repository.allWellBeingEntries
    
    val todayHistory: Flow<List<ReminderHistoryEntity>> = flow {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        emitAll(repository.getHistoryForDay(calendar.timeInMillis))
    }

    fun addReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.addReminder(reminder)
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }

    fun updateReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.updateReminder(reminder)
        }
    }

    fun updateProfile(profile: MedicalProfileEntity) {
        viewModelScope.launch {
            repository.insertOrUpdateProfile(profile)
        }
    }

    fun addWellBeingEntry(rating: Int, note: String) {
        viewModelScope.launch {
            repository.insertWellBeing(
                WellBeingEntity(
                    timestamp = System.currentTimeMillis(),
                    rating = rating,
                    note = note
                )
            )
        }
    }
}
