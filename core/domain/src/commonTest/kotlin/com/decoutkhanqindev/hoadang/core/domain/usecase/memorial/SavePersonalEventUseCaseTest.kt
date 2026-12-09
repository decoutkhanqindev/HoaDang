package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.domain.fake.FakePersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeWidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventInput
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventSaveResult
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class SavePersonalEventUseCaseTest {
    private val personalEventRepository = FakePersonalEventRepository()
    private val reminderScheduler = FakeReminderScheduler()
    private val widgetUpdater = FakeWidgetUpdater()
    private val useCase = SavePersonalEventUseCase(personalEventRepository, reminderScheduler, widgetUpdater)

    @Test
    fun `save valid event returns Saved and refreshes widget`() = runTest {
        val input = PersonalEventInput(
            id = null,
            title = "Sinh nhật mẹ",
            date = EventDate.Solar(LocalDate(2027, 1, 15)),
            isYearly = true,
            reminder = EventReminder(daysBefore = 3)
        )

        val result = useCase(input).getOrThrow()

        assertIs<PersonalEventSaveResult.Saved>(result)
        assertEquals(1, reminderScheduler.rescheduleCount)
        assertEquals(1, widgetUpdater.refreshCount)
    }

    @Test
    fun `save invalid event returns Invalid and does not refresh widget`() = runTest {
        val input = PersonalEventInput(
            id = null,
            title = "",
            date = EventDate.Solar(LocalDate(2027, 1, 15)),
            isYearly = true,
            reminder = EventReminder()
        )

        val result = useCase(input).getOrThrow()

        assertIs<PersonalEventSaveResult.Invalid>(result)
        assertEquals(0, reminderScheduler.rescheduleCount)
        assertEquals(0, widgetUpdater.refreshCount)
    }
}
