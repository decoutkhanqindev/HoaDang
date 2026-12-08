package com.decoutkhanqindev.hoadang.core.platform.reminder

import com.decoutkhanqindev.hoadang.core.domain.model.BellMark
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import platform.Foundation.NSDateComponentUndefined
import kotlin.test.Test
import kotlin.test.assertEquals

class IosNotificationsTest {
    @Test
    fun `apple weekday starts at sunday`() {
        val expected = mapOf(
            DayOfWeek.SUNDAY to 1,
            DayOfWeek.MONDAY to 2,
            DayOfWeek.TUESDAY to 3,
            DayOfWeek.WEDNESDAY to 4,
            DayOfWeek.THURSDAY to 5,
            DayOfWeek.FRIDAY to 6,
            DayOfWeek.SATURDAY to 7,
        )
        assertEquals(expected, DayOfWeek.entries.associateWith { it.appleWeekday })
    }

    @Test
    fun `one time reminder matches the exact local minute`() {
        val components = LocalDateTime(2026, 12, 16, 6, 30).toDateComponents()

        assertEquals(listOf(2026L, 12L, 16L, 6L, 30L), listOf(components.year, components.month, components.day, components.hour, components.minute))
    }

    @Test
    fun `weekly bell mark repeats on its weekday`() {
        val components = BellMark(DayOfWeek.SUNDAY, LocalTime(21, 15)).toDateComponents()

        assertEquals(listOf(1L, 21L, 15L), listOf(components.weekday, components.hour, components.minute))
        assertEquals(NSDateComponentUndefined, components.day)
    }

    @Test
    fun `daily bell mark leaves weekday open`() {
        val components = BellMark(null, LocalTime(7, 0)).toDateComponents()

        assertEquals(NSDateComponentUndefined, components.weekday)
        assertEquals(listOf(7L, 0L), listOf(components.hour, components.minute))
    }
}
