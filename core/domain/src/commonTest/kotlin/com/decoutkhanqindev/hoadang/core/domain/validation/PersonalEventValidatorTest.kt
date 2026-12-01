package com.decoutkhanqindev.hoadang.core.domain.validation

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventError
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventInput
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PersonalEventValidatorTest {
    @Test
    fun `empty title returns TITLE_MISSING`() {
        val input = PersonalEventInput(
            id = null,
            title = "",
            date = EventDate.Solar(LocalDate(2026, 1, 1)),
            isYearly = false,
            reminder = EventReminder()
        )
        val errors = PersonalEventValidator.validate(input)
        assertTrue(PersonalEventError.TITLE_MISSING in errors)
    }

    @Test
    fun `whitespace-only title returns TITLE_MISSING`() {
        val input = PersonalEventInput(
            id = null,
            title = "   ",
            date = EventDate.Solar(LocalDate(2026, 1, 1)),
            isYearly = false,
            reminder = EventReminder()
        )
        val errors = PersonalEventValidator.validate(input)
        assertTrue(PersonalEventError.TITLE_MISSING in errors)
    }

    @Test
    fun `title over 60 chars returns TITLE_TOO_LONG`() {
        val input = PersonalEventInput(
            id = null,
            title = "a".repeat(61),
            date = EventDate.Solar(LocalDate(2026, 1, 1)),
            isYearly = false,
            reminder = EventReminder()
        )
        val errors = PersonalEventValidator.validate(input)
        assertTrue(PersonalEventError.TITLE_TOO_LONG in errors)
    }

    @Test
    fun `non-existing lunar date returns DATE_NOT_EXISTING`() {
        val input = PersonalEventInput(
            id = null,
            title = "Test event",
            date = EventDate.Lunar(LunarDate(30, 12, 2026, false)),
            isYearly = false,
            reminder = EventReminder()
        )
        val errors = PersonalEventValidator.validate(input)
        assertTrue(PersonalEventError.DATE_NOT_EXISTING in errors)
    }

    @Test
    fun `valid solar event returns empty set`() {
        val input = PersonalEventInput(
            id = null,
            title = "Birthday",
            date = EventDate.Solar(LocalDate(2026, 1, 1)),
            isYearly = true,
            reminder = EventReminder()
        )
        val errors = PersonalEventValidator.validate(input)
        assertEquals(emptySet<PersonalEventError>(), errors)
    }

    @Test
    fun `valid lunar event returns empty set`() {
        val input = PersonalEventInput(
            id = null,
            title = "Lunar birthday",
            date = EventDate.Lunar(LunarDate(1, 1, 2026, false)),
            isYearly = true,
            reminder = EventReminder()
        )
        val errors = PersonalEventValidator.validate(input)
        assertEquals(emptySet<PersonalEventError>(), errors)
    }
}
