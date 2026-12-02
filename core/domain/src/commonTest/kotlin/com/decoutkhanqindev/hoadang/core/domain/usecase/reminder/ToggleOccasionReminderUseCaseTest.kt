package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ToggleOccasionReminderUseCaseTest {
    @Test
    fun `turning one occasion off stores it and plans the reminders again`() = runTest {
        val repository = FakeReminderSettingsRepository(
            ReminderSettings(
                isMoonDaysEnabled = true,
                moonDayTime = LocalTime(18, 0),
                isMoonDayMorningEnabled = false,
                isOccasionsEnabled = true,
                occasionEnabled = mapOf("vu_lan" to true),
                occasionDaysBefore = listOf(7, 1),
                occasionTime = LocalTime(9, 0),
                isAnniversariesEnabled = true,
            ),
        )
        val scheduler = FakeReminderScheduler()

        val result = ToggleOccasionReminderUseCase(repository, scheduler)("tet_nguyen_dan", isEnabled = false)

        assertTrue(result.isSuccess)
        assertEquals(mapOf("vu_lan" to true, "tet_nguyen_dan" to false), repository.reminderSettings().occasionEnabled)
        assertEquals(1, scheduler.rescheduleCount)
    }
}
