package com.decoutkhanqindev.hoadang.core.domain.usecase.content

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeWidgetUpdater
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CheckContentUpdateUseCaseTest {
    private val reminderScheduler = FakeReminderScheduler()
    private val widgetUpdater = FakeWidgetUpdater()

    private fun useCase(isUpdateAvailable: Boolean) = CheckContentUpdateUseCase(
        FakeContentRepository(isUpdateAvailable = isUpdateAvailable),
        reminderScheduler,
        widgetUpdater,
    )

    @Test
    fun `new content reschedules reminders and refreshes the widget`() = runTest {
        assertTrue(useCase(isUpdateAvailable = true)().getOrThrow())
        assertEquals(1, reminderScheduler.rescheduleCount)
        assertEquals(1, widgetUpdater.refreshCount)
    }

    @Test
    fun `no new content changes nothing`() = runTest {
        assertFalse(useCase(isUpdateAvailable = false)().getOrThrow())
        assertEquals(0, reminderScheduler.rescheduleCount)
        assertEquals(0, widgetUpdater.refreshCount)
    }
}
