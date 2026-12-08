package com.decoutkhanqindev.hoadang.core.domain.usecase.backup

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeDeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakePersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.BackupCounts
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveBackupCountsUseCaseTest {
    private val deceasedRepository = FakeDeceasedRepository()
    private val personalEventRepository = FakePersonalEventRepository()
    private val useCase = ObserveBackupCountsUseCase(deceasedRepository, personalEventRepository)

    @Test
    fun `counts zero when nothing is saved`() = runTest {
        assertEquals(BackupCounts(deceasedCount = 0, eventCount = 0), useCase().first())
    }

    @Test
    fun `counts deceased and events from both repositories`() = runTest {
        deceasedRepository.setDeceased(listOf(SampleData.baNoi, SampleData.baNoi.copy(id = 2)))
        personalEventRepository.setEvents(listOf(event(1), event(2), event(3)))

        assertEquals(BackupCounts(deceasedCount = 2, eventCount = 3), useCase().first())
    }

    @Test
    fun `counts follow the lists when they change`() = runTest {
        deceasedRepository.setDeceased(listOf(SampleData.baNoi))
        assertEquals(1, useCase().first().deceasedCount)

        deceasedRepository.setDeceased(listOf(SampleData.baNoi, SampleData.baNoi.copy(id = 2)))
        assertEquals(2, useCase().first().deceasedCount)
    }

    private fun event(id: Long) = PersonalEvent(
        id = id,
        title = "Sự kiện $id",
        date = EventDate.Solar(LocalDate(2026, 1, id.toInt())),
        isYearly = true,
        reminder = EventReminder(),
    )
}
