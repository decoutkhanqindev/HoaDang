package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeDeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeWidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedError
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedInput
import com.decoutkhanqindev.hoadang.core.domain.model.DeceasedSaveResult
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SaveDeceasedUseCaseTest {
    private val deceasedRepository = FakeDeceasedRepository()
    private val reminderScheduler = FakeReminderScheduler()
    private val widgetUpdater = FakeWidgetUpdater()
    private val useCase = SaveDeceasedUseCase(deceasedRepository, reminderScheduler, widgetUpdater)

    @Test
    fun `T5 invalid input empty name returns Invalid`() = runTest {
        val today = LocalDate(2026, 12, 8)
        val input = DeceasedInput(
            id = null,
            fullName = "   ",
            relation = Relation.PATERNAL_GRANDMOTHER,
            customRelation = null,
            deathDate = LunarDate(8, 11, 1998, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )

        val result = useCase(input, today).getOrThrow()

        assertIs<DeceasedSaveResult.Invalid>(result)
        assertTrue(DeceasedError.FULL_NAME_MISSING in result.errors)
        assertEquals(0, deceasedRepository.saveCount)
        assertEquals(0, reminderScheduler.rescheduleCount)
        assertEquals(0, widgetUpdater.refreshCount)
    }

    @Test
    fun `T5 valid input returns Saved and reschedules`() = runTest {
        val today = LocalDate(2026, 12, 8)
        val input = DeceasedInput(
            id = null,
            fullName = "  Nguyễn Thị Lan  ",
            relation = Relation.PATERNAL_GRANDMOTHER,
            customRelation = null,
            deathDate = LunarDate(8, 11, 1998, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder(daysBefore = 7)
        )

        val result = useCase(input, today).getOrThrow()

        assertIs<DeceasedSaveResult.Saved>(result)
        assertEquals(1L, result.id)
        assertEquals(1, reminderScheduler.rescheduleCount)
        assertEquals(1, widgetUpdater.refreshCount)

        val saved = deceasedRepository.get(result.id)
        assertEquals("Nguyễn Thị Lan", saved?.fullName)
        assertEquals(7, saved?.reminder?.daysBefore)
    }

    @Test
    fun `T5 daysBefore 0 coerced to 1`() = runTest {
        val today = LocalDate(2026, 12, 8)
        val input = DeceasedInput(
            id = null,
            fullName = "Nguyễn Văn A",
            relation = Relation.PATERNAL_GRANDFATHER,
            customRelation = null,
            deathDate = LunarDate(15, 5, 2000, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder(daysBefore = 0)
        )

        val result = useCase(input, today).getOrThrow()

        assertIs<DeceasedSaveResult.Saved>(result)
        val saved = deceasedRepository.get(result.id)
        assertEquals(1, saved?.reminder?.daysBefore)
    }

    @Test
    fun `T5 daysBefore 45 coerced to 30`() = runTest {
        val today = LocalDate(2026, 12, 8)
        val input = DeceasedInput(
            id = null,
            fullName = "Trần Thị B",
            relation = Relation.MATERNAL_GRANDMOTHER,
            customRelation = null,
            deathDate = LunarDate(1, 1, 2010, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder(daysBefore = 45)
        )

        val result = useCase(input, today).getOrThrow()

        assertIs<DeceasedSaveResult.Saved>(result)
        val saved = deceasedRepository.get(result.id)
        assertEquals(30, saved?.reminder?.daysBefore)
    }
}
