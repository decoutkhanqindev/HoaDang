package com.decoutkhanqindev.hoadang.core.domain.usecase.reminder

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeDeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeMindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakePersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeReminderSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.reminder.ReminderPlanInput
import com.decoutkhanqindev.hoadang.core.domain.reminder.ReminderPlanner
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

class PlanRemindersUseCaseTest {
    private val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0))
    private val reminderSettings = ReminderSettings(
        isMoonDaysEnabled = true,
        moonDayTime = LocalTime(18, 0),
        isMoonDayMorningEnabled = true,
        isOccasionsEnabled = true,
        occasionEnabled = emptyMap(),
        occasionDaysBefore = listOf(7, 1),
        occasionTime = LocalTime(9, 0),
        isAnniversariesEnabled = true,
    )
    private val hourlyBells = MindfulnessSettings(
        isEnabled = true,
        intervalMinutes = 60,
        windowStart = LocalTime(7, 0),
        windowEnd = LocalTime(21, 0),
        days = DayOfWeek.entries.toSet(),
        bellId = "bell_1",
        skipUntil = null,
    )
    private val deceasedRepository = FakeDeceasedRepository().apply { setDeceased(listOf(SampleData.baNoi)) }

    private fun useCase(limits: NotificationLimits) = PlanRemindersUseCase(
        deceasedRepository,
        FakePersonalEventRepository(),
        FakeOccasionRepository(SampleData.occasions),
        FakeContentRepository(),
        FakeReminderSettingsRepository(reminderSettings),
        FakeMindfulnessSettingsRepository(hourlyBells),
        limits,
    )

    @Test
    fun `iOS budget leaves room for 14 daily bell marks`() = runTest {
        val result = useCase(NotificationLimits(400, 64, 32))(now).getOrThrow()

        assertEquals(50, result.size)
    }

    @Test
    fun `Android plan equals the planner without bell marks`() = runTest {
        val limits = NotificationLimits(60, null, null)
        val expected = ReminderPlanner.plan(
            ReminderPlanInput(
                now = now,
                settings = reminderSettings,
                deceased = listOf(SampleData.baNoi),
                events = emptyList(),
                occasions = SampleData.occasions,
                anniversaryRules = SampleData.anniversaryRules,
                limits = limits,
                bellMarkCount = 0,
            ),
        )

        assertEquals(expected, useCase(limits)(now).getOrThrow())
    }
}
