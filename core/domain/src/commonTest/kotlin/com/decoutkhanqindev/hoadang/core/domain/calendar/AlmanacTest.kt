package com.decoutkhanqindev.hoadang.core.domain.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.CAT
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.DOG
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.DRAGON
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.GOAT
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.HORSE
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.MONKEY
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.OX
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.PIG
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.RAT
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.ROOSTER
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.SNAKE
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.TIGER
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AlmanacTest {
    private val ratHorse = listOf(RAT, OX, CAT, HORSE, MONKEY, ROOSTER)
    private val oxGoat = listOf(TIGER, CAT, SNAKE, MONKEY, DOG, PIG)
    private val tigerMonkey = listOf(RAT, OX, DRAGON, SNAKE, GOAT, DOG)
    private val catRooster = listOf(RAT, TIGER, CAT, HORSE, GOAT, ROOSTER)
    private val dragonDog = listOf(TIGER, DRAGON, SNAKE, MONKEY, ROOSTER, PIG)
    private val snakePig = listOf(OX, DRAGON, HORSE, GOAT, DOG, PIG)

    private val goodHours = mapOf(
        RAT to ratHorse, HORSE to ratHorse,
        OX to oxGoat, GOAT to oxGoat,
        TIGER to tigerMonkey, MONKEY to tigerMonkey,
        CAT to catRooster, ROOSTER to catRooster,
        DRAGON to dragonDog, DOG to dragonDog,
        SNAKE to snakePig, PIG to snakePig,
    )

    private val rules = AlmanacRules(version = 1, goodHoursByDayChi = goodHours)

    @Test
    fun `evaluate returns the six good hours of the day chi`() {
        val start = LocalDate(2026, 12, 8)
        (0 until 12).map { LunarCalendar.dayOf(start.plus(it, DateTimeUnit.DAY)) }.forEach { day ->
            val hours = Almanac.evaluate(day, rules).goodHours
            assertEquals(6, hours.size)
            assertEquals(goodHours.getValue(day.dayCanChi.chi), hours)
        }
    }

    @Test
    fun `evaluate on 8 December 2026 gives the good hours of a Thin day`() {
        val day = LunarCalendar.dayOf(LocalDate(2026, 12, 8))
        assertEquals(listOf(TIGER, DRAGON, SNAKE, MONKEY, ROOSTER, PIG), Almanac.evaluate(day, rules).goodHours)
    }

    @Test
    fun `evaluate without rules returns no good hours`() {
        val day = LunarCalendar.dayOf(LocalDate(2026, 12, 8))
        assertTrue(Almanac.evaluate(day, AlmanacRules(version = 1, goodHoursByDayChi = emptyMap())).goodHours.isEmpty())
    }
}
