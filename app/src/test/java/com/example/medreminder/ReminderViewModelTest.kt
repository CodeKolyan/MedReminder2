package com.example.medreminder

import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReminderViewModelTest {

    private lateinit var viewModel: ReminderViewModel
    private val repository = mockk<ReminderRepository>(relaxed = true)
    
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = ReminderViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `addReminder should call repository addReminder`() = runTest {
        val entity = ReminderEntity(
            id = 0,
            name = "Test Med",
            times = listOf(ReminderTime(hour = 8, minute = 0)),
            schedule = CustomSchedule.EVERY_DAY,
            selectedDays = emptyList(),
            notificationType = NotificationType.NORMAL
        )

        viewModel.addReminder(entity)
        
        coVerify { repository.addReminder(entity) }
    }

    @Test
    fun `deleteReminder should call repository deleteReminder`() = runTest {
        val entity = ReminderEntity(
            id = 1,
            name = "Delete Me",
            times = emptyList(),
            schedule = CustomSchedule.EVERY_DAY,
            selectedDays = emptyList(),
            notificationType = NotificationType.NORMAL
        )

        viewModel.deleteReminder(entity)

        coVerify { repository.deleteReminder(entity) }
    }

    @Test
    fun `updateReminder should call repository updateReminder`() = runTest {
        val entity = ReminderEntity(
            id = 1,
            name = "Update Me",
            times = emptyList(),
            schedule = CustomSchedule.EVERY_DAY,
            selectedDays = emptyList(),
            notificationType = NotificationType.NORMAL
        )

        viewModel.updateReminder(entity)

        coVerify { repository.updateReminder(entity) }
    }

    @Test
    fun `updateProfile should call repository insertOrUpdateProfile`() = runTest {
        val profile = MedicalProfileEntity(fullName = "Ivan Ivanov")

        viewModel.updateProfile(profile)

        coVerify { repository.insertOrUpdateProfile(profile) }
    }
}
