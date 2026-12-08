package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.repository.ReminderSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SaveReminderSettingsUseCaseTest {
    private class FailingReminderSettingsRepository : ReminderSettingsRepository {
        private val state = MutableStateFlow(ReminderSettings(
            isMoonDaysEnabled = false,
            moonDayTime = LocalTime(18, 0),
            isMoonDayMorningEnabled = false,
            isOccasionsEnabled = false,
            occasionEnabled = emptyMap(),
            occasionDaysBefore = listOf(7, 1),
            occasionTime = LocalTime(9, 0),
            isAnniversariesEnabled = false,
        ))

        override suspend fun reminderSettings(): ReminderSettings = state.value

        override fun observeReminderSettings(): Flow<ReminderSettings> = state

        override suspend fun setOccasionReminderEnabled(occasionId: String, isEnabled: Boolean) = Unit

        override suspend fun saveReminderSettings(settings: ReminderSettings) {
            throw RuntimeException("disk error")
        }
    }

    @Test
    fun `saving settings stores them and plans the reminders again`() = runTest {
        val repository = FakeReminderSettingsRepository(
            ReminderSettings(
                isMoonDaysEnabled = false,
                moonDayTime = LocalTime(18, 0),
                isMoonDayMorningEnabled = false,
                isOccasionsEnabled = false,
                occasionEnabled = emptyMap(),
                occasionDaysBefore = listOf(7, 1),
                occasionTime = LocalTime(9, 0),
                isAnniversariesEnabled = false,
            ),
        )
        val scheduler = FakeReminderScheduler()
        val newSettings = ReminderSettings(
            isMoonDaysEnabled = true,
            moonDayTime = LocalTime(20, 0),
            isMoonDayMorningEnabled = true,
            isOccasionsEnabled = true,
            occasionEnabled = mapOf("tet" to true),
            occasionDaysBefore = listOf(3, 1),
            occasionTime = LocalTime(10, 0),
            isAnniversariesEnabled = true,
        )

        val result = SaveReminderSettingsUseCase(repository, scheduler)(newSettings)

        assertTrue(result.isSuccess)
        assertEquals(newSettings, repository.reminderSettings())
        assertEquals(1, scheduler.rescheduleCount)
    }

    @Test
    fun `repository failure returns error and does not reschedule`() = runTest {
        val repository = FailingReminderSettingsRepository()
        val scheduler = FakeReminderScheduler()

        val result = SaveReminderSettingsUseCase(repository, scheduler)(
            ReminderSettings(
                isMoonDaysEnabled = true,
                moonDayTime = LocalTime(20, 0),
                isMoonDayMorningEnabled = true,
                isOccasionsEnabled = true,
                occasionEnabled = mapOf("tet" to true),
                occasionDaysBefore = listOf(3, 1),
                occasionTime = LocalTime(10, 0),
                isAnniversariesEnabled = true,
            )
        )

        assertFalse(result.isSuccess)
        assertEquals(0, scheduler.rescheduleCount)
    }
}
