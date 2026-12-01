package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeDeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakePersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingItem
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveUpcomingUseCaseTest {
    private val deceasedRepository = FakeDeceasedRepository()
    private val personalEventRepository = FakePersonalEventRepository()
    private val contentRepository = FakeContentRepository(anniversaryRulesValue = SampleData.anniversaryRules)
    private val today = LocalDate(2026, 12, 8)

    private fun useCase(occasions: List<Occasion> = SampleData.occasions) = ObserveUpcomingUseCase(
        deceasedRepository,
        personalEventRepository,
        FakeOccasionRepository(occasions),
        contentRepository,
    )

    private fun deceased(id: Long, deathDate: LunarDate): Deceased =
        SampleData.baNoi.copy(id = id, fullName = "Người $id", deathDate = deathDate, photoPath = null)

    private fun event(id: Long, date: LocalDate) =
        PersonalEvent(id, "Sự kiện $id", EventDate.Solar(date), isYearly = false, reminder = EventReminder())

    private fun solarOccasion(id: String, month: Int, day: Int) =
        SampleData.ongTao.copy(id = id, name = "Dịp $id", rule = OccasionDateRule.SolarYearly(month, day))

    @Test
    fun `tomorrow mung 1 is listed with its prayer`() = runTest {
        val result = useCase()(today, 10).first()

        assertEquals(
            UpcomingItem(UpcomingKind.MUNG1, LocalDate(2026, 12, 9), "mùng 1 tháng 11", "", "p_mung1"),
            result.first(),
        )
    }

    @Test
    fun `occasion 14 days away is listed and 15 days away is not`() = runTest {
        val occasions = listOf(solarOccasion("d14", 12, 22), solarOccasion("d15", 12, 23))

        val result = useCase(occasions)(today, 10, setOf(UpcomingKind.OCCASION)).first()

        assertEquals(listOf("d14"), result.map { it.targetId })
        assertEquals(LocalDate(2026, 12, 22), result.single().date)
    }

    @Test
    fun `anniversary 30 days away is listed and 31 days away is not`() = runTest {
        deceasedRepository.setDeceased(
            listOf(deceased(2, LunarDate(30, 11, 2010, false)), deceased(3, LunarDate(1, 12, 2010, false))),
        )

        val result = useCase()(today, 10, setOf(UpcomingKind.ANNIVERSARY)).first()

        assertEquals(
            listOf(UpcomingItem(UpcomingKind.ANNIVERSARY, LocalDate(2027, 1, 7), "Người 2", "30 tháng 11", "2")),
            result,
        )
    }

    @Test
    fun `limit keeps the earliest items`() = runTest {
        deceasedRepository.setDeceased(listOf(SampleData.baNoi))
        personalEventRepository.setEvents(
            listOf(event(10, LocalDate(2026, 12, 10)), event(11, LocalDate(2026, 12, 12)), event(12, LocalDate(2026, 12, 14))),
        )

        val all = useCase()(today, 10).first()
        val limited = useCase()(today, 3).first()

        assertEquals(
            listOf(
                LocalDate(2026, 12, 9),
                LocalDate(2026, 12, 10),
                LocalDate(2026, 12, 12),
                LocalDate(2026, 12, 14),
                LocalDate(2026, 12, 16),
            ),
            all.map { it.date },
        )
        assertEquals(all.take(3), limited)
    }

    @Test
    fun `same day lists anniversary then event then occasion without the mung 1 of that occasion`() = runTest {
        deceasedRepository.setDeceased(listOf(deceased(4, LunarDate(1, 1, 2020, false))))
        personalEventRepository.setEvents(listOf(event(20, LocalDate(2027, 2, 6))))

        val result = useCase()(LocalDate(2027, 2, 1), 10).first()

        assertEquals(
            listOf(UpcomingKind.ANNIVERSARY, UpcomingKind.EVENT, UpcomingKind.OCCASION),
            result.filter { it.date == LocalDate(2027, 2, 6) }.map { it.kind },
        )
    }

    @Test
    fun `anniversary comes before mung 1 on the same day`() = runTest {
        deceasedRepository.setDeceased(listOf(deceased(5, LunarDate(1, 11, 2015, false))))

        val result = useCase()(today, 10).first()

        assertEquals(
            listOf(UpcomingKind.ANNIVERSARY, UpcomingKind.MUNG1),
            result.filter { it.date == LocalDate(2026, 12, 9) }.map { it.kind },
        )
    }
}
