package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeBellScheduler
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeMindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SkipMindfulnessBellsUseCaseTest {
    @Test
    fun `skipping today stores the date and plans the bells again`() = runTest {
        val repository = FakeMindfulnessSettingsRepository(
            MindfulnessSettings(
                isEnabled = true,
                intervalMinutes = 30,
                windowStart = LocalTime(7, 0),
                windowEnd = LocalTime(21, 0),
                days = DayOfWeek.entries.toSet(),
                bellId = "bell_small",
                skipUntil = null,
            ),
        )
        val scheduler = FakeBellScheduler()

        val result = SkipMindfulnessBellsUseCase(repository, scheduler)(LocalDate(2026, 12, 2))

        assertTrue(result.isSuccess)
        assertEquals(LocalDate(2026, 12, 2), repository.mindfulnessSettings().skipUntil)
        assertEquals(1, scheduler.rescheduleCount)
    }
}
