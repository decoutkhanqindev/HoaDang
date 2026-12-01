package com.decoutkhanqindev.hoadang.core.domain.calendar

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LunarCalendarFixtureTest {
    private val firstDay = LocalDate(1900, 1, 31)
    private val lastDay = LocalDate(2100, 12, 31)

    @Test
    fun `fixture covers lunar years 1900 to 2100 without gaps`() {
        val months = LunarMonthsFixture.authorMonths
        assertEquals(2486, months.size)
        assertEquals(firstDay, months.first().firstDay)
        assertEquals(1900, months.first().year)
        assertEquals(2100, months.last().year)
        months.zipWithNext().forEach { (month, next) ->
            assertEquals(next.firstDay, month.firstDay.plus(month.lengthDays, DateTimeUnit.DAY))
        }
    }

    @Test
    fun `algorithm starts 31 author months on another day or as another month`() {
        val mismatched = LunarMonthsFixture.authorMonths.filter {
            LunarCalendar.toLunar(it.firstDay) != LunarDate(1, it.month, it.year, it.isLeapMonth)
        }
        assertEquals(31, mismatched.size)
        val listed = LunarMonthsFixture.knownMismatches.map { it.first }
        assertTrue(listed.containsAll(mismatched))
    }

    @Test
    fun `known mismatches are author months that the algorithm changes`() {
        LunarMonthsFixture.knownMismatches.forEach { (author, algorithm) ->
            assertTrue(author in LunarMonthsFixture.authorMonths, "$author")
            assertTrue(author != algorithm, "$author")
        }
    }

    @Test
    fun `known mismatches are before 1968 except new moons near midnight in 2054 2072 2077`() {
        val years = LunarMonthsFixture.knownMismatches.map { it.first.year }
        assertEquals(setOf(2054, 2072, 2077), years.filter { it >= 1968 }.toSet())
    }

    @Test
    fun `toLunar matches the fixture for every day from 1900 to 2100`() {
        val wrong = expectedDays().filter { (date, lunar) -> LunarCalendar.toLunar(date) != lunar }
        assertTrue(wrong.isEmpty(), "${wrong.size} days differ, first: ${wrong.take(5)}")
    }

    @Test
    fun `toSolar reverses toLunar for every day from 1900 to 2100`() {
        val wrong = expectedDays().map { it.first }.filter { LunarCalendar.toSolar(LunarCalendar.toLunar(it)) != it }
        assertTrue(wrong.isEmpty(), "${wrong.size} days differ, first: ${wrong.take(5)}")
    }

    @Test
    fun `lunarYearMonths and leapMonthOf match the fixture for 1900 to 2100`() {
        val expected = LunarMonthsFixture.algorithmMonths.groupBy { it.year }
        (1900..2100).forEach { year ->
            val months = expected.getValue(year)
            assertEquals(months, LunarCalendar.lunarYearMonths(year), "lunar year $year")
            assertEquals(months.firstOrNull { it.isLeapMonth }?.month, LunarCalendar.leapMonthOf(year), "lunar year $year")
        }
    }

    private fun expectedDays(): List<Pair<LocalDate, LunarDate>> =
        LunarMonthsFixture.algorithmMonths.flatMap { month ->
            (0 until month.lengthDays).map { offset ->
                month.firstDay.plus(offset, DateTimeUnit.DAY) to
                    LunarDate(offset + 1, month.month, month.year, month.isLeapMonth)
            }
        }.filter { (date, _) -> date <= lastDay }
}
