package com.decoutkhanqindev.hoadang.core.domain.usecase.backup

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeBackupRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeBellScheduler
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeWidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.model.BackupSummary
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ImportBackupUseCaseTest {
    private val reminderScheduler = FakeReminderScheduler()
    private val bellScheduler = FakeBellScheduler()
    private val widgetUpdater = FakeWidgetUpdater()
    private val summary = BackupSummary(LocalDate(2026, 12, 1), deceasedCount = 3, eventCount = 2, schemaVersion = 1)

    private fun useCase(importResult: Result<BackupSummary>) =
        ImportBackupUseCase(FakeBackupRepository(importResult = importResult), reminderScheduler, bellScheduler, widgetUpdater)

    private fun callCounts() =
        listOf(reminderScheduler.rescheduleCount, bellScheduler.rescheduleCount, widgetUpdater.refreshCount)

    @Test
    fun `successful import reschedules reminders bells and widget once`() = runTest {
        assertEquals(summary, useCase(Result.success(summary))(byteArrayOf(1)).getOrThrow())
        assertEquals(listOf(1, 1, 1), callCounts())
    }

    @Test
    fun `failed import changes nothing`() = runTest {
        val result = useCase(Result.failure(IllegalStateException("bad file")))(byteArrayOf(1))

        assertTrue(result.isFailure)
        assertEquals(listOf(0, 0, 0), callCounts())
    }
}
