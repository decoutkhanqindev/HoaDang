package com.decoutkhanqindev.hoadang.core.domain.occurrence

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.SolarTerm
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class OccurrencesTest {
    @Test
    fun `LunarYearly 12-30 in year 2027 gives 2027-02-05`() {
        val rule = OccasionDateRule.LunarYearly(12, 30)
        val result = rule.datesBetween(LocalDate(2027, 1, 1), LocalDate(2027, 12, 31))
        assertEquals(listOf(LocalDate(2027, 2, 5)), result)
    }

    @Test
    fun `LunarYearly 12-23 from 2026-12-08 to 2027-12-07 gives 2027-01-30`() {
        val rule = OccasionDateRule.LunarYearly(12, 23)
        val result = rule.datesBetween(LocalDate(2026, 12, 8), LocalDate(2027, 12, 7))
        assertEquals(listOf(LocalDate(2027, 1, 30)), result)
    }

    @Test
    fun `LunarMonthly 1 from 2026-12-01 to 2027-02-28 gives mung 1 dates`() {
        val rule = OccasionDateRule.LunarMonthly(1)
        val result = rule.datesBetween(LocalDate(2026, 12, 1), LocalDate(2027, 2, 28))
        assertEquals(
            listOf(LocalDate(2026, 12, 9), LocalDate(2027, 1, 8), LocalDate(2027, 2, 6)),
            result
        )
    }

    @Test
    fun `LunarMonthly 15 from 2026-12-01 to 2027-02-28 gives ram dates`() {
        val rule = OccasionDateRule.LunarMonthly(15)
        val result = rule.datesBetween(LocalDate(2026, 12, 1), LocalDate(2027, 2, 28))
        assertEquals(
            listOf(LocalDate(2026, 12, 23), LocalDate(2027, 1, 22), LocalDate(2027, 2, 20)),
            result
        )
    }

    @Test
    fun `SolarTermDay DONG_CHI in year 2026 gives 2026-12-22`() {
        val rule = OccasionDateRule.SolarTermDay(SolarTerm.DONG_CHI)
        val result = rule.datesBetween(LocalDate(2026, 1, 1), LocalDate(2026, 12, 31))
        assertEquals(listOf(LocalDate(2026, 12, 22)), result)
    }

    @Test
    fun `SolarYearly 2-29 from 2026 to 2028 gives leap day only`() {
        val rule = OccasionDateRule.SolarYearly(2, 29)
        val result = rule.datesBetween(LocalDate(2026, 1, 1), LocalDate(2028, 12, 31))
        assertEquals(listOf(LocalDate(2028, 2, 29)), result)
    }

    @Test
    fun `PersonalEvent Solar 29-2-2024 yearly in 2025 gives 28-2-2025`() {
        val event = PersonalEvent(
            id = 1L,
            title = "Leap event",
            date = EventDate.Solar(LocalDate(2024, 2, 29)),
            isYearly = true,
            reminder = EventReminder()
        )
        val result = event.datesBetween(LocalDate(2025, 1, 1), LocalDate(2025, 12, 31))
        assertEquals(listOf(LocalDate(2025, 2, 28)), result)
    }

    @Test
    fun `PersonalEvent Lunar 30-12-2025 yearly in solar 2027 gives 2027-02-05`() {
        val event = PersonalEvent(
            id = 1L,
            title = "Lunar event",
            date = EventDate.Lunar(LunarDate(30, 12, 2025, false)),
            isYearly = true,
            reminder = EventReminder()
        )
        val result = event.datesBetween(LocalDate(2027, 1, 1), LocalDate(2027, 12, 31))
        assertEquals(listOf(LocalDate(2027, 2, 5)), result)
    }

    @Test
    fun `PersonalEvent non-yearly nextDate returns original date even if past`() {
        val event = PersonalEvent(
            id = 1L,
            title = "One-time event",
            date = EventDate.Solar(LocalDate(2020, 1, 1)),
            isYearly = false,
            reminder = EventReminder()
        )
        val result = event.nextDate(LocalDate(2026, 1, 1))
        assertEquals(LocalDate(2020, 1, 1), result)
    }

    @Test
    fun `PersonalEvent non-yearly Lunar nextDate returns solar equivalent`() {
        val event = PersonalEvent(
            id = 1L,
            title = "One-time lunar event",
            date = EventDate.Lunar(LunarDate(1, 1, 2025, false)),
            isYearly = false,
            reminder = EventReminder()
        )
        val result = event.nextDate(LocalDate(2026, 1, 1))
        assertEquals(LocalDate(2025, 1, 29), result)
    }
}
