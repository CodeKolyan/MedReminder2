package com.example.medreminder

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface ReminderRepository {
    val allReminders: Flow<List<ReminderEntity>>
    val medicalProfile: Flow<MedicalProfileEntity?>
    val allWellBeingEntries: Flow<List<WellBeingEntity>>
    
    fun getHistoryForDay(timestamp: Long): Flow<List<ReminderHistoryEntity>>
    
    suspend fun getReminderById(id: Int): ReminderEntity?
    suspend fun addReminder(reminder: ReminderEntity)
    suspend fun updateReminder(reminder: ReminderEntity)
    suspend fun deleteReminder(reminder: ReminderEntity)
    
    suspend fun insertOrUpdateProfile(profile: MedicalProfileEntity)
    suspend fun insertWellBeing(entry: WellBeingEntity)
}

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao,
    private val profileDao: ProfileDao,
    private val historyDao: HistoryDao,
    private val alarmScheduler: AlarmScheduler
) : ReminderRepository {

    override val allReminders: Flow<List<ReminderEntity>> = reminderDao.getAllReminders()
    override val medicalProfile: Flow<MedicalProfileEntity?> = profileDao.getMedicalProfile()
    override val allWellBeingEntries: Flow<List<WellBeingEntity>> = profileDao.getAllWellBeingEntries()

    override fun getHistoryForDay(timestamp: Long): Flow<List<ReminderHistoryEntity>> {
        return historyDao.getHistoryForDay(timestamp)
    }

    override suspend fun getReminderById(id: Int): ReminderEntity? {
        return reminderDao.getReminderById(id)
    }

    override suspend fun addReminder(reminder: ReminderEntity) {
        val id = reminderDao.insert(reminder)
        val updatedReminder = reminder.copy(id = id.toInt()).toReminder()
        alarmScheduler.scheduleAllAlarmsForReminder(updatedReminder)
    }

    override suspend fun updateReminder(reminder: ReminderEntity) {
        reminderDao.update(reminder)
        val reminderObj = reminder.toReminder()
        alarmScheduler.scheduleAllAlarmsForReminder(reminderObj)
    }

    override suspend fun deleteReminder(reminder: ReminderEntity) {
        reminderDao.delete(reminder)
        alarmScheduler.cancelAllAlarmsForReminder(reminder.toReminder())
    }

    override suspend fun insertOrUpdateProfile(profile: MedicalProfileEntity) {
        profileDao.insertOrUpdateProfile(profile)
    }

    override suspend fun insertWellBeing(entry: WellBeingEntity) {
        profileDao.insertWellBeing(entry)
    }
}
