package com.decoutkhanqindev.hoadang.core.domain.calendar

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource
import kotlin.time.measureTime

class LunarCalendarTest {
    @Test
    fun `Tet in 1985 and 2007 follows Vietnam time not China time`() {
        assertEquals(LocalDate(1985, 1, 21), LunarCalendar.toSolar(LunarDate(1, 1, 1985, false)))
        assertEquals(CanChi(Can.AT, Chi.OX), LunarCalendar.yearCanChi(1985))
        assertEquals(LocalDate(2007, 2, 17), LunarCalendar.toSolar(LunarDate(1, 1, 2007, false)))
        assertEquals(CanChi(Can.DINH, Chi.PIG), LunarCalendar.yearCanChi(2007))
    }

    @Test
    fun `Tet falls on the expected day in recent years`() {
        listOf(
            LocalDate(2020, 1, 25),
            LocalDate(2023, 1, 22),
            LocalDate(2025, 1, 29),
            LocalDate(2026, 2, 17),
            LocalDate(2027, 2, 6),
            LocalDate(2033, 1, 31),
            LocalDate(2034, 2, 19),
        ).forEach { tet ->
            assertEquals(LunarDate(1, 1, tet.year, false), LunarCalendar.toLunar(tet))
            assertEquals(tet, LunarCalendar.toSolar(LunarDate(1, 1, tet.year, false)))
        }
    }

    @Test
    fun `leap months start on the expected day`() {
        listOf(
            2020 to LocalDate(2020, 5, 23),
            2023 to LocalDate(2023, 3, 22),
            2025 to LocalDate(2025, 7, 25),
            2028 to LocalDate(2028, 6, 23),
            2031 to LocalDate(2031, 4, 21),
            2033 to LocalDate(2033, 12, 22),
            2036 to LocalDate(2036, 7, 23),
        ).zip(listOf(4, 2, 6, 5, 3, 11, 6)).forEach { (yearAndDay, month) ->
            val (year, firstDay) = yearAndDay
            assertEquals(month, LunarCalendar.leapMonthOf(year), "$year")
            assertEquals(firstDay, LunarCalendar.toSolar(LunarDate(1, month, year, true)), "$year")
        }
    }

    @Test
    fun `toLunar gives the last day of the month where the reference gives day 0`() {
        assertEquals(LunarDate(30, 3, 2054, false), LunarCalendar.toLunar(LocalDate(2054, 5, 7)))
        assertEquals(LunarDate(30, 2, 2062, false), LunarCalendar.toLunar(LocalDate(2062, 4, 9)))
        assertEquals(1, LunarCalendar.toLunar(LocalDate(2054, 5, 8)).day)
        listOf(LocalDate(1877, 4, 13), LocalDate(1885, 3, 16)).forEach { date ->
            val lunar = LunarCalendar.toLunar(date)
            assertTrue(lunar.day in 29..30, "$date $lunar")
            assertEquals(date, LunarCalendar.toSolar(lunar))
        }
    }

    @Test
    fun `toSolar returns null for lunar dates that do not exist`() {
        assertEquals(29, LunarCalendar.lunarYearMonths(2026).last().lengthDays)
        assertNull(LunarCalendar.toSolar(LunarDate(30, 12, 2026, false)))
        assertNull(LunarCalendar.toSolar(LunarDate(1, 4, 2026, true)))
        assertNull(LunarCalendar.toSolar(LunarDate(0, 1, 2026, false)))
    }

    @Test
    fun `design sample 8 December 2026 has the expected lunar date can chi and solar term`() {
        val day = LunarCalendar.dayOf(LocalDate(2026, 12, 8))
        assertEquals(LunarDate(30, 10, 2026, false), day.lunar)
        assertEquals(CanChi(Can.BINH, Chi.DRAGON), day.dayCanChi)
        assertEquals(CanChi(Can.KY, Chi.PIG), day.monthCanChi)
        assertEquals(CanChi(Can.BINH, Chi.HORSE), day.yearCanChi)
        assertEquals(SolarTerm.DAI_TUYET, day.solarTerm)
        assertEquals(LunarDate(1, 11, 2026, false), LunarCalendar.toLunar(LocalDate(2026, 12, 9)))
    }

    @Test
    fun `solar terms change on the expected day`() {
        assertEquals(SolarTerm.DAI_TUYET, LunarCalendar.solarTermOf(LocalDate(2026, 12, 21)))
        assertEquals(SolarTerm.DONG_CHI, LunarCalendar.solarTermOf(LocalDate(2026, 12, 22)))
        assertEquals(SolarTerm.DAI_HAN, LunarCalendar.solarTermOf(LocalDate(2027, 2, 3)))
        assertEquals(SolarTerm.LAP_XUAN, LunarCalendar.solarTermOf(LocalDate(2027, 2, 4)))
    }

    @Test
    fun `solarTermStarts lists 24 terms in order 14 to 16 days apart from 1900 to 2100`() {
        (1900..2100).forEach { year ->
            val starts = LunarCalendar.solarTermStarts(year)
            assertEquals(24, starts.size, "$year")
            starts.zipWithNext().forEach { (start, next) ->
                assertEquals((start.first.ordinal + 1) % 24, next.first.ordinal, "$year $start $next")
                assertTrue(start.second.daysUntil(next.second) in 14..16, "$year $start $next")
            }
        }
    }

    @Test
    fun `yearCanChi follows the sixty year cycle`() {
        assertEquals(CanChi(Can.CANH, Chi.RAT), LunarCalendar.yearCanChi(1900))
        assertEquals(CanChi(Can.GIAP, Chi.RAT), LunarCalendar.yearCanChi(1984))
        assertEquals(CanChi(Can.BINH, Chi.HORSE), LunarCalendar.yearCanChi(2026))
        assertEquals(CanChi(Can.CANH, Chi.MONKEY), LunarCalendar.yearCanChi(2100))
    }

    @Test
    fun `leap month uses the can chi of the regular month before it`() {
        assertEquals(
            LunarCalendar.monthCanChi(LunarDate(1, 6, 2025, false)),
            LunarCalendar.monthCanChi(LunarDate(1, 6, 2025, true)),
        )
    }

    @Test
    fun `hourChi changes at odd hours`() {
        assertEquals(Chi.PIG, LunarCalendar.hourChi(LocalTime(22, 59)))
        assertEquals(Chi.RAT, LunarCalendar.hourChi(LocalTime(23, 0)))
        assertEquals(Chi.RAT, LunarCalendar.hourChi(LocalTime(0, 59)))
        assertEquals(Chi.OX, LunarCalendar.hourChi(LocalTime(1, 0)))
    }

    @Test
    fun `monthDays matches dayOf for every day of every month from 1900 to 2100`() {
        (1900..2100).forEach { year ->
            (1..12).forEach { month ->
                val days = LunarCalendar.monthDays(year, month)
                assertTrue(days.size in 28..31, "$year-$month")
                assertEquals(LocalDate(year, month, 1), days.first().date)
                days.zipWithNext().forEach { (day, next) ->
                    assertEquals(day.date.plus(1, DateTimeUnit.DAY), next.date)
                }
                days.forEach { assertEquals(LunarCalendar.dayOf(it.date), it) }
            }
        }
    }

    @Test
    fun `monthDays for 12 consecutive months takes under 50 ms`() {
        repeat(3) { twelveMonths() }
        val fastest = (1..5).minOf { TimeSource.Monotonic.measureTime { twelveMonths() } }
        assertTrue(fastest < 50.milliseconds, "fastest of 5 runs: $fastest")
    }

    private fun twelveMonths(): List<List<CalendarDay>> = (1..12).map { LunarCalendar.monthDays(2026, it) }
}
