package com.decoutkhanqindev.hoadang.core.data

import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.data.repository.CalendarRepositoryImpl
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import kotlin.test.assertTrue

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

    @Test
    fun `lunar month grid matches dayOf across the monday to sunday weeks`() = runTest {
        listOf(LocalDate(2026, 12, 8), LocalDate(2025, 8, 1)).forEach { date ->
            val grid = repository.lunarMonthGrid(date)
            val lunar = LunarCalendar.toLunar(date)
            val month = LunarCalendar.lunarYearMonths(lunar.year)
                .first { it.month == lunar.month && it.isLeapMonth == lunar.isLeapMonth }
            val lastDay = month.firstDay.plus(month.lengthDays - 1, DateTimeUnit.DAY)
            val gridStart = month.firstDay.minus(month.firstDay.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
            val gridEnd = lastDay.plus(7 - lastDay.dayOfWeek.isoDayNumber, DateTimeUnit.DAY)
            val expected = (0..gridStart.daysUntil(gridEnd)).map { offset ->
                LunarCalendar.dayOf(gridStart.plus(offset, DateTimeUnit.DAY))
            }

            assertEquals(month, grid.month)
            assertEquals(expected, grid.days)
            assertEquals(DayOfWeek.MONDAY, grid.days.first().date.dayOfWeek)
            assertEquals(DayOfWeek.SUNDAY, grid.days.last().date.dayOfWeek)
            assertEquals(0, grid.days.size % 7)
            assertTrue(grid.days.any { it.date == month.firstDay })
            assertSame(repository.day(grid.days.first().date), grid.days.first())
        }
    }
}
