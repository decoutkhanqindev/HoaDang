package com.decoutkhanqindev.hoadang.feature.occasion

import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionInstance
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingItem
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.buildFestivalSections
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FestivalSectionsTest {
    @Test
    fun `F06-1 buildFestivalSections with 08-12-2026 sample occasions`() {
        val today = LocalDate(2026, 12, 8)
        val instances = createSampleInstances(today)

        val sections = buildFestivalSections(instances)

        assertEquals(1, sections.upcoming.size)
        assertEquals("mung1", sections.upcoming[0].occasionId)
        assertEquals(1, sections.upcoming[0].daysLeft)

        assertTrue(sections.yearRows.isNotEmpty())
        val ramRow = sections.yearRows.find { it.occasionId == "ram" }
        assertEquals(15, ramRow?.daysLeft)
        assertFalse(ramRow?.isPast ?: true)

        val tetOngTaoRow = sections.yearRows.find { it.occasionId == "tet_ong_tao" }
        assertEquals(53, tetOngTaoRow?.daysLeft)
        assertFalse(tetOngTaoRow?.isPast ?: true)

        val mung1InYear = sections.yearRows.find { it.occasionId == "mung1" }
        assertEquals(null, mung1InYear, "Mùng 1 should not appear in yearRows when in upcoming")
    }

    @Test
    fun `F06-2 occasion at 14 days is in upcoming`() {
        val today = LocalDate(2026, 12, 8)
        val date14 = today.plus(14, DateTimeUnit.DAY)
        val instances = listOf(
            createInstance("test", "Test", date14, daysLeft = 14),
        )

        val sections = buildFestivalSections(instances)

        assertEquals(1, sections.upcoming.size)
        assertEquals("test", sections.upcoming[0].occasionId)
    }

    @Test
    fun `F06-2 occasion at 15 days is in yearRows`() {
        val today = LocalDate(2026, 12, 8)
        val date15 = today.plus(15, DateTimeUnit.DAY)
        val instances = listOf(
            createInstance("test", "Test", date15, daysLeft = 15, rule = OccasionDateRule.LunarYearly(1, 1)),
        )

        val sections = buildFestivalSections(instances)

        assertEquals(0, sections.upcoming.size)
        assertEquals(1, sections.yearRows.size)
        assertEquals("test", sections.yearRows[0].occasionId)
    }

    @Test
    fun `F06-2 occasion today is in upcoming with daysLeft 0`() {
        val today = LocalDate(2026, 12, 8)
        val instances = listOf(
            createInstance("test", "Test", today, daysLeft = 0),
        )

        val sections = buildFestivalSections(instances)

        assertEquals(1, sections.upcoming.size)
        assertEquals(0, sections.upcoming[0].daysLeft)
    }

    @Test
    fun `LunarMonthly mung1 only shows nearest not in upcoming`() {
        val today = LocalDate(2026, 12, 8)
        val instances = listOf(
            createInstance("mung1", "Mùng 1", LocalDate(2026, 12, 9), daysLeft = 1, rule = OccasionDateRule.LunarMonthly(1)),
            createInstance("mung1", "Mùng 1", LocalDate(2027, 1, 8), daysLeft = 31, rule = OccasionDateRule.LunarMonthly(1)),
        )

        val sections = buildFestivalSections(instances)

        assertEquals(1, sections.upcoming.size)
        val mung1InYear = sections.yearRows.filter { it.occasionId == "mung1" }
        assertEquals(0, mung1InYear.size, "Mùng 1 in upcoming should not repeat in yearRows")
    }

    @Test
    fun `LunarMonthly ram only shows nearest when not in upcoming`() {
        val today = LocalDate(2026, 12, 8)
        val instances = listOf(
            createInstance("ram", "Rằm", LocalDate(2026, 12, 23), daysLeft = 15, rule = OccasionDateRule.LunarMonthly(15)),
            createInstance("ram", "Rằm", LocalDate(2027, 1, 22), daysLeft = 45, rule = OccasionDateRule.LunarMonthly(15)),
        )

        val sections = buildFestivalSections(instances)

        assertEquals(0, sections.upcoming.size)
        val ramInYear = sections.yearRows.filter { it.occasionId == "ram" }
        assertEquals(1, ramInYear.size, "Only nearest Rằm should appear")
    }

    @Test
    fun `Past occasions appear at end with isPast true`() {
        val today = LocalDate(2026, 12, 8)
        val instances = listOf(
            createInstance("past", "Past Event", LocalDate(2026, 12, 1), daysLeft = -7, isPast = true),
            createInstance("future", "Future Event", LocalDate(2026, 12, 15), daysLeft = 7),
        )

        val sections = buildFestivalSections(instances)

        val pastIndex = sections.yearRows.indexOfFirst { it.isPast }
        val futureIndex = sections.yearRows.indexOfFirst { !it.isPast }
        assertTrue(pastIndex > futureIndex || pastIndex == -1, "Past occasions should be at the end")
    }

    private fun createSampleInstances(today: LocalDate): List<OccasionInstance> {
        return listOf(
            createInstance("mung1", "Mùng 1", LocalDate(2026, 12, 9), daysLeft = 1, rule = OccasionDateRule.LunarMonthly(1)),
            createInstance("ram", "Rằm tháng 11", LocalDate(2026, 12, 23), daysLeft = 15, rule = OccasionDateRule.LunarMonthly(15)),
            createInstance("tet_ong_tao", "Tết ông Công ông Táo", LocalDate(2027, 1, 30), daysLeft = 53, rule = OccasionDateRule.LunarYearly(12, 23)),
            createInstance("tet_nguyen_dan", "Tết Nguyên Đán", LocalDate(2027, 2, 6), daysLeft = 60, rule = OccasionDateRule.LunarYearly(1, 1)),
        )
    }

    private fun createInstance(
        id: String,
        name: String,
        date: LocalDate,
        daysLeft: Int,
        isPast: Boolean = daysLeft < 0,
        rule: OccasionDateRule = OccasionDateRule.LunarYearly(1, 1),
    ): OccasionInstance {
        val occasion = Occasion(
            id = id,
            name = name,
            category = "test",
            rule = rule,
            summary = "Test summary",
            offerings = emptyList(),
            vegetarianOfferings = null,
            prayerIds = emptyList(),
            tips = emptyList(),
            isDayOff = false,
            isReminderDefault = true,
        )
        return OccasionInstance(
            occasion = occasion,
            date = date,
            lunar = LunarDate(date.day, date.month.number, date.year, false),
            daysLeft = daysLeft,
            isPast = isPast,
        )
    }
}
