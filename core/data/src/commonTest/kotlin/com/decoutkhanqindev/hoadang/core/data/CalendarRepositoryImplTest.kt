package com.decoutkhanqindev.hoadang.core.data

import com.decoutkhanqindev.hoadang.core.calendar.Chi
import com.decoutkhanqindev.hoadang.core.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.data.repository.CalendarRepositoryImpl
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.test.assertSame

class CalendarRepositoryImplTest {
    private val repository = CalendarRepositoryImpl(TestContentPack.loader())

    @Test
    fun `the second call for the same month comes from the cache`() = runTest {
        val first = repository.month(2026, 12)
        val second = repository.month(2026, 12)

        assertSame(first, second)
        assertEquals(LunarCalendar.monthDays(2026, 12), first)
    }

    @Test
    fun `the cache keeps at most 24 months`() = runTest {
        val months = (0 until 30).map { 2025 + it / 12 to it % 12 + 1 }
        val firstLoads = months.map { (year, month) -> repository.month(year, month) }

        for (index in months.indices.reversed().take(CalendarRepositoryImpl.MAX_CACHED_MONTHS)) {
            val (year, month) = months[index]
            assertSame(firstLoads[index], repository.month(year, month))
        }
        val (oldestYear, oldestMonth) = months.first()
        assertNotSame(firstLoads.first(), repository.month(oldestYear, oldestMonth))
    }

    @Test
    fun `day reads the cached month`() = runTest {
        val date = LocalDate(2026, 12, 16)

        assertEquals(LunarCalendar.dayOf(date), repository.day(date))
        assertSame(repository.month(2026, 12)[15], repository.day(date))
    }

    @Test
    fun `almanac uses the good hours of the pack`() = runTest {
        val ratDay = (1..31).map { LocalDate(2026, 12, it) }.first { LunarCalendar.dayCanChi(it).chi == Chi.RAT }

        assertEquals(listOf(Chi.RAT, Chi.OX, Chi.DRAGON), repository.almanac(ratDay).goodHours)
    }
}
