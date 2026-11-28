package com.decoutkhanqindev.hoadang.core.domain.bell

import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BellPlannerTest {
    private val androidLimits = NotificationLimits(60, null, null)
    private val iosLimits = NotificationLimits(400, 64, 32)

    @Test
    fun `30 min interval 07-00 to 21-00 Mon to Sat Tuesday 10-12 gives nextAt 10-30`() {
        val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 30,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(21, 0),
            days = setOf(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
            ),
            bellId = "bell_1",
            skipUntil = null
        )
        val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 12))
        val result = BellPlanner.plan(now, settings, androidLimits)
        assertNotNull(result.nextAt)
        assertEquals(LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 30)), result.nextAt)
    }

    @Test
    fun `skipUntil today gives nextAt tomorrow 07-00`() {
        val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 30,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(21, 0),
            days = setOf(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
            ),
            bellId = "bell_1",
            skipUntil = LocalDate(2026, 12, 8)
        )
        val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 12))
        val result = BellPlanner.plan(now, settings, androidLimits)
        assertNotNull(result.nextAt)
        assertEquals(LocalDateTime(LocalDate(2026, 12, 9), LocalTime(7, 0)), result.nextAt)
    }

    @Test
    fun `Saturday evening skips Sunday next Monday 07-00`() {
        val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 30,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(21, 0),
            days = setOf(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
            ),
            bellId = "bell_1",
            skipUntil = null
        )
        val now = LocalDateTime(LocalDate(2026, 12, 12), LocalTime(21, 30))
        val result = BellPlanner.plan(now, settings, androidLimits)
        assertNotNull(result.nextAt)
        assertEquals(LocalDateTime(LocalDate(2026, 12, 14), LocalTime(7, 0)), result.nextAt)
    }

    @Test
    fun `60 min overnight window 21-00 to 06-00 full week 23-20 gives midnight`() {
        val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 60,
            windowStart = LocalTime(21, 0),
            windowEnd = LocalTime(6, 0),
            days = DayOfWeek.entries.toSet(),
            bellId = "bell_1",
            skipUntil = null
        )
        val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(23, 20))
        val result = BellPlanner.plan(now, settings, androidLimits)
        assertNotNull(result.nextAt)
        assertEquals(LocalDateTime(LocalDate(2026, 12, 9), LocalTime(0, 0)), result.nextAt)
    }

    @Test
    fun `iOS 60 min overnight window gives 9 marks without 06-00`() {
        val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 60,
            windowStart = LocalTime(21, 0),
            windowEnd = LocalTime(6, 0),
            days = DayOfWeek.entries.toSet(),
            bellId = "bell_1",
            skipUntil = null
        )
        val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0))
        val result = BellPlanner.plan(now, settings, iosLimits)
        assertEquals(9, result.dailyMarks.size)

        val expectedOrder = listOf(
            LocalTime(0, 0), LocalTime(1, 0), LocalTime(2, 0), LocalTime(3, 0),
            LocalTime(4, 0), LocalTime(5, 0), LocalTime(21, 0), LocalTime(22, 0), LocalTime(23, 0)
        )
        assertEquals(expectedOrder, result.dailyMarks.map { it.time })

        val times = result.dailyMarks.map { it.time }
        assertTrue(LocalTime(21, 0) in times)
        assertTrue(LocalTime(22, 0) in times)
        assertTrue(LocalTime(23, 0) in times)
        assertTrue(LocalTime(0, 0) in times)
        assertTrue(LocalTime(5, 0) in times)
        assertFalse(LocalTime(6, 0) in times)
    }

    @Test
    fun `iOS 15 min 07-00 to 21-00 full week thins to 28 marks`() {
        val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 15,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(21, 0),
            days = DayOfWeek.entries.toSet(),
            bellId = "bell_1",
            skipUntil = null
        )
        val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0))
        val result = BellPlanner.plan(now, settings, iosLimits)
        assertEquals(28, result.dailyMarks.size)
        assertTrue(result.isThinned)
        assertTrue(result.dailyMarks.all { it.dayOfWeek == null })
        assertTrue(result.dailyMarks.size <= 32)

        assertEquals(LocalTime(7, 0), result.dailyMarks.first().time)
        assertEquals(LocalTime(20, 30), result.dailyMarks.last().time)

        for (i in 0 until result.dailyMarks.size - 1) {
            val diff = result.dailyMarks[i].time.hour * 60 + result.dailyMarks[i].time.minute -
                       result.dailyMarks[i + 1].time.hour * 60 - result.dailyMarks[i + 1].time.minute
            assertEquals(30, -diff, "Adjacent marks should be 30 minutes apart")
        }
    }

    @Test
    fun `iOS 60 min 07-00 to 21-00 full week no thinning needed`() {
        val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 60,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(21, 0),
            days = DayOfWeek.entries.toSet(),
            bellId = "bell_1",
            skipUntil = null
        )
        val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0))
        val result = BellPlanner.plan(now, settings, iosLimits)
        assertEquals(14, result.dailyMarks.size)
        assertFalse(result.isThinned)
    }

    @Test
    fun `iOS 60 min 07-00 to 21-00 Mon-Fri thins to 25 marks`() {
        val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 60,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(21, 0),
            days = setOf(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
            ),
            bellId = "bell_1",
            skipUntil = null
        )
        val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0))
        val result = BellPlanner.plan(now, settings, iosLimits)
        assertEquals(25, result.dailyMarks.size)
        assertTrue(result.isThinned)

        val expectedTimes = listOf(
            LocalTime(7, 0), LocalTime(10, 0), LocalTime(13, 0), LocalTime(16, 0), LocalTime(19, 0)
        )
        val days = listOf(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
        )
        for (day in days) {
            val marksForDay = result.dailyMarks.filter { it.dayOfWeek == day }
            assertEquals(5, marksForDay.size, "Day $day should have 5 marks")
            assertEquals(expectedTimes, marksForDay.map { it.time })
        }
    }

    @Test
    fun `interval 10 is treated as 15 minimum`() {
        val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 10,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(8, 0),
            days = DayOfWeek.entries.toSet(),
            bellId = "bell_1",
            skipUntil = null
        )
        val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(7, 5))
        val result = BellPlanner.plan(now, settings, androidLimits)
        assertNotNull(result.nextAt)
        assertEquals(LocalDateTime(LocalDate(2026, 12, 8), LocalTime(7, 15)), result.nextAt)
    }

    @Test
    fun `disabled gives null nextAt and empty marks`() {
        val settings = MindfulnessSettings(
            isEnabled = false,
            intervalMinutes = 30,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(21, 0),
            days = DayOfWeek.entries.toSet(),
            bellId = "bell_1",
            skipUntil = null
        )
        val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0))
        val result = BellPlanner.plan(now, settings, androidLimits)
        assertNull(result.nextAt)
        assertTrue(result.dailyMarks.isEmpty())
    }

    @Test
    fun `empty days gives null nextAt and empty marks`() {
        val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 30,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(21, 0),
            days = emptySet(),
            bellId = "bell_1",
            skipUntil = null
        )
        val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0))
        val result = BellPlanner.plan(now, settings, androidLimits)
        assertNull(result.nextAt)
        assertTrue(result.dailyMarks.isEmpty())
    }

    @Test
    fun `iOS 15 min 07-00 to 21-00 Mon-Sat gives 30 marks`() {
        val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 15,
            windowStart = LocalTime(7, 0),
            windowEnd = LocalTime(21, 0),
            days = setOf(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
            ),
            bellId = "bell_1",
            skipUntil = null
        )
        val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0))
        val result = BellPlanner.plan(now, settings, iosLimits)
        assertEquals(30, result.dailyMarks.size)
        assertTrue(result.isThinned)

        val expectedTimes = listOf(
            LocalTime(7, 0), LocalTime(10, 0), LocalTime(13, 0), LocalTime(16, 0), LocalTime(19, 0)
        )
        val days = setOf(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
        )
        for (day in days) {
            val marksForDay = result.dailyMarks.filter { it.dayOfWeek == day }
            assertEquals(5, marksForDay.size, "Day $day should have 5 marks")
            assertEquals(expectedTimes, marksForDay.map { it.time })
        }
    }

    @Test
    fun `iOS 60 min overnight Mon Wed gives 18 marks in order`() {
        val settings = MindfulnessSettings(
            isEnabled = true,
            intervalMinutes = 60,
            windowStart = LocalTime(21, 0),
            windowEnd = LocalTime(6, 0),
            days = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY),
            bellId = "bell_1",
            skipUntil = null
        )
        val now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0))
        val result = BellPlanner.plan(now, settings, iosLimits)
        assertEquals(18, result.dailyMarks.size)

        val expectedOrder = listOf(
            Pair(DayOfWeek.MONDAY, LocalTime(21, 0)),
            Pair(DayOfWeek.MONDAY, LocalTime(22, 0)),
            Pair(DayOfWeek.MONDAY, LocalTime(23, 0)),
            Pair(DayOfWeek.TUESDAY, LocalTime(0, 0)),
            Pair(DayOfWeek.TUESDAY, LocalTime(1, 0)),
            Pair(DayOfWeek.TUESDAY, LocalTime(2, 0)),
            Pair(DayOfWeek.TUESDAY, LocalTime(3, 0)),
            Pair(DayOfWeek.TUESDAY, LocalTime(4, 0)),
            Pair(DayOfWeek.TUESDAY, LocalTime(5, 0)),
            Pair(DayOfWeek.WEDNESDAY, LocalTime(21, 0)),
            Pair(DayOfWeek.WEDNESDAY, LocalTime(22, 0)),
            Pair(DayOfWeek.WEDNESDAY, LocalTime(23, 0)),
            Pair(DayOfWeek.THURSDAY, LocalTime(0, 0)),
            Pair(DayOfWeek.THURSDAY, LocalTime(1, 0)),
            Pair(DayOfWeek.THURSDAY, LocalTime(2, 0)),
            Pair(DayOfWeek.THURSDAY, LocalTime(3, 0)),
            Pair(DayOfWeek.THURSDAY, LocalTime(4, 0)),
            Pair(DayOfWeek.THURSDAY, LocalTime(5, 0))
        )

        assertEquals(expectedOrder.size, result.dailyMarks.size)
        for (i in expectedOrder.indices) {
            assertEquals(expectedOrder[i].first, result.dailyMarks[i].dayOfWeek, "DayOfWeek at index $i")
            assertEquals(expectedOrder[i].second, result.dailyMarks[i].time, "Time at index $i")
        }
    }
}
