package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GetHolidaysUseCaseTest {
    private val occasionRepository = FakeOccasionRepository(SampleData.occasions)
    private val contentRepository = FakeContentRepository(
        holidaysByYear = SampleData.holidaysByYear
    )
    private val useCase = GetHolidaysUseCase(occasionRepository, contentRepository)

    @Test
    fun `T18 first upcoming is Ong Tao 2027-01-30`() = runTest {
        val today = LocalDate(2026, 12, 8)

        val result = useCase(today, 12).getOrThrow()

        val firstUpcoming = result.filter { !it.isPast }.firstOrNull()
        assertEquals("Tết ông Công ông Táo", firstUpcoming?.title)
        assertEquals(LocalDate(2027, 1, 30), firstUpcoming?.date)
        assertEquals(23, firstUpcoming?.lunar?.day)
        assertEquals(12, firstUpcoming?.lunar?.month)
        assertEquals(2026, firstUpcoming?.lunar?.year)
        assertEquals(53, firstUpcoming?.daysLeft)
    }

    @Test
    fun `T18 Tet 2027-02-06 has isDayOff true dayOffCount 5`() = runTest {
        val today = LocalDate(2026, 12, 8)

        val result = useCase(today, 12).getOrThrow()

        val tet = result.find { it.title == "Tết Nguyên Đán" && it.date == LocalDate(2027, 2, 6) }
        assertNotNull(tet)
        assertTrue(tet.isDayOff)
        assertEquals(5, tet.dayOffCount)
    }

    @Test
    fun `T18 no separate holiday line for Tet 2027`() = runTest {
        val today = LocalDate(2026, 12, 8)

        val result = useCase(today, 12).getOrThrow()

        val tetHolidays = result.filter { it.occasionId == null && it.title == "Tết Nguyên Đán" }
        assertEquals(0, tetHolidays.size)
    }

    @Test
    fun `T18 Giai phong mien Nam 2026-04-30 isPast true`() = runTest {
        val today = LocalDate(2026, 12, 8)

        val result = useCase(today, 12).getOrThrow()

        val gp = result.find { it.title == "Giải phóng miền Nam" && it.date == LocalDate(2026, 4, 30) }
        assertNotNull(gp)
        assertTrue(gp.isPast)
        assertNull(gp.occasionId)
    }

    @Test
    fun `T18 no LunarMonthly items in result`() = runTest {
        val today = LocalDate(2026, 12, 8)

        val result = useCase(today, 12).getOrThrow()

        val lunarMonthlyIds = listOf("mung1", "ram")
        val lunarMonthlyItems = result.filter { it.occasionId in lunarMonthlyIds }
        assertEquals(0, lunarMonthlyItems.size)
    }

    @Test
    fun `holidays after the window are left out`() = runTest {
        val quocKhanh = Holiday("Quốc khánh", LocalDate(2027, 9, 2), LocalDate(2027, 9, 3), true, "test")
        val holidays = SampleData.holidaysByYear + (2027 to SampleData.holidays2027 + quocKhanh)
        val useCase = GetHolidaysUseCase(occasionRepository, FakeContentRepository(holidaysByYear = holidays))

        val result = useCase(LocalDate(2026, 6, 10), 12).getOrThrow()

        assertEquals(emptyList(), result.filter { it.date > LocalDate(2027, 6, 30) })
    }

    @Test
    fun `window runs to the last day of the month twelve months ahead`() = runTest {
        val yearEnd = SampleData.ongTao.copy(id = "cuoi_nam", name = "Dịp cuối năm", rule = OccasionDateRule.SolarYearly(12, 20))
        val useCase = GetHolidaysUseCase(FakeOccasionRepository(SampleData.occasions + yearEnd), contentRepository)

        val result = useCase(LocalDate(2026, 12, 8), 12).getOrThrow()

        assertEquals(
            listOf(LocalDate(2026, 12, 20), LocalDate(2027, 12, 20)),
            result.filter { it.occasionId == "cuoi_nam" }.map { it.date },
        )
    }
}
