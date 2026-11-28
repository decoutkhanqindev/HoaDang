package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeDeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakePersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ObserveDayItemsUseCaseTest {
    private val deceasedRepository = FakeDeceasedRepository()
    private val personalEventRepository = FakePersonalEventRepository()
    private val occasionRepository = FakeOccasionRepository(SampleData.occasions)
    private val contentRepository = FakeContentRepository(
        anniversaryRulesValue = SampleData.anniversaryRules
    )
    private val useCase = ObserveDayItemsUseCase(
        deceasedRepository, personalEventRepository, occasionRepository, contentRepository
    )

    @Test
    fun `T17 2026-12-16 has ANNIVERSARY and EVENT`() = runTest {
        val today = LocalDate(2026, 12, 8)
        deceasedRepository.setDeceased(listOf(SampleData.baNoi))
        val event = PersonalEvent(
            id = 10,
            title = "Hop mat",
            date = EventDate.Solar(LocalDate(2026, 12, 16)),
            isYearly = false,
            reminder = EventReminder()
        )
        personalEventRepository.setEvents(listOf(event))

        val result = useCase(LocalDate(2026, 12, 16)).first()

        assertEquals(2, result.size)
        assertEquals(UpcomingKind.ANNIVERSARY, result[0].kind)
        assertEquals(UpcomingKind.EVENT, result[1].kind)
    }

    @Test
    fun `T17 2026-12-09 mung1 returns empty`() = runTest {
        val today = LocalDate(2026, 12, 8)
        deceasedRepository.setDeceased(listOf(SampleData.baNoi))

        val result = useCase(LocalDate(2026, 12, 9)).first()

        assertEquals(0, result.size)
    }

    @Test
    fun `T17 2027-02-06 has OCCASION tet`() = runTest {
        val today = LocalDate(2026, 12, 8)
        deceasedRepository.setDeceased(listOf(SampleData.baNoi))

        val result = useCase(LocalDate(2027, 2, 6)).first()

        assertEquals(1, result.size)
        assertEquals(UpcomingKind.OCCASION, result[0].kind)
        assertEquals("Tết Nguyên Đán", result[0].title)
    }

    @Test
    fun `day items list anniversary then event then occasion`() = runTest {
        deceasedRepository.setDeceased(listOf(SampleData.baNoi.copy(id = 4, deathDate = LunarDate(1, 1, 2020, false))))
        personalEventRepository.setEvents(
            listOf(PersonalEvent(20, "Họp mặt", EventDate.Solar(LocalDate(2027, 2, 6)), isYearly = false, reminder = EventReminder())),
        )

        val result = useCase(LocalDate(2027, 2, 6)).first()

        assertEquals(listOf(UpcomingKind.ANNIVERSARY, UpcomingKind.EVENT, UpcomingKind.OCCASION), result.map { it.kind })
    }
}
