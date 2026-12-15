package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeDeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakePortraitStorage
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeWidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeleteRestoreDeceasedUseCaseTest {
    private val deceasedRepository = FakeDeceasedRepository()
    private val occasionRepository = FakeOccasionRepository(SampleData.occasions)
    private val portraitStorage = FakePortraitStorage()
    private val reminderScheduler = FakeReminderScheduler()
    private val widgetUpdater = FakeWidgetUpdater()
    private val contentRepository = FakeContentRepository(
        anniversaryRulesValue = SampleData.anniversaryRules
    )
    private val deleteUseCase = DeleteDeceasedUseCase(
        deceasedRepository, occasionRepository, portraitStorage, reminderScheduler, widgetUpdater
    )
    private val restoreUseCase = RestoreDeceasedUseCase(
        deceasedRepository, occasionRepository, portraitStorage, reminderScheduler, widgetUpdater
    )

    @Test
    fun `delete with photo and offering checks returns DeletedDeceased`() = runTest {
        deceasedRepository.setDeceased(listOf(SampleData.baNoi))
        occasionRepository.toggleOffering("deceased:1", LocalDate(2026, 12, 16), 0)
        occasionRepository.toggleOffering("deceased:1", LocalDate(2026, 12, 16), 1)

        val result = deleteUseCase(1).getOrThrow()

        assertEquals(SampleData.baNoi, result.deceased)
        assertEquals("trash/1.jpg", result.trashPhotoPath)
        assertEquals(2, result.offeringChecks.size)
        assertEquals(1, reminderScheduler.rescheduleCount)
        assertEquals(1, widgetUpdater.refreshCount)

        assertNull(deceasedRepository.get(1))
    }

    @Test
    fun `restore deceased restores photo and offering checks`() = runTest {
        deceasedRepository.setDeceased(listOf(SampleData.baNoi))
        occasionRepository.toggleOffering("deceased:1", LocalDate(2026, 12, 16), 0)
        occasionRepository.toggleOffering("deceased:1", LocalDate(2026, 12, 16), 1)
        val deleted = deleteUseCase(1).getOrThrow()

        reminderScheduler.reset()
        portraitStorage.reset()
        widgetUpdater.reset()

        restoreUseCase(deleted).getOrThrow()

        assertEquals(1, reminderScheduler.rescheduleCount)
        assertEquals(1, widgetUpdater.refreshCount)
        assertEquals(1, portraitStorage.restoreCount)

        val restored = deceasedRepository.get(1)
        assertEquals("portraits/1.jpg", restored?.photoPath)
        assertEquals(1L, restored?.id)
    }

    @Test
    fun `delete removes custom offerings and restore brings them back with their ids`() = runTest {
        deceasedRepository.setDeceased(listOf(SampleData.baNoi))
        occasionRepository.addCustomOffering("deceased:1", "Bánh chưng")
        val added = occasionRepository.customOfferingsOf("deceased:1").single()

        val deleted = deleteUseCase(1).getOrThrow()

        assertEquals(listOf(added), deleted.customOfferings)
        assertTrue(occasionRepository.customOfferingsOf("deceased:1").isEmpty())

        restoreUseCase(deleted).getOrThrow()

        assertEquals(listOf(added), occasionRepository.customOfferingsOf("deceased:1"))
    }
}
