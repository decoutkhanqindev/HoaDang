package com.decoutkhanqindev.hoadang.core.domain.anniversary

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.*
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class AnniversariesTest {
    private val rules = AnniversaryRules(
        firstYear = 1,
        finalYear = 2,
        leapMonthRule = LeapMonthRule.SAME_MONTH_REGULAR,
        missingDay30Rule = MissingDay30Rule.USE_DAY_29,
        prayerIds = emptyMap()
    )

    @Test
    fun `death 8-11-1998 lunar year 2026 gives 2026-12-16`() {
        val deathDate = LunarDate(8, 11, 1998, false)
        val result = anniversaryDate(deathDate, 2026, rules)
        assertEquals(LocalDate(2026, 12, 16), result)
    }

    @Test
    fun `death 30-12 year 2000 lunar year 2026 gives 2027-02-05 due to 29-day month`() {
        val deathDate = LunarDate(30, 12, 2000, false)
        val result = anniversaryDate(deathDate, 2026, rules)
        assertEquals(LocalDate(2027, 2, 5), result)
    }

    @Test
    fun `death 15-4 leap 2020 lunar year 2026 gives 2026-05-31`() {
        val deathDate = LunarDate(15, 4, 2020, true)
        val result = anniversaryDate(deathDate, 2026, rules)
        assertEquals(LocalDate(2026, 5, 31), result)
    }

    @Test
    fun `anniversaryKind returns FIRST for firstYear`() {
        assertEquals(AnniversaryKind.FIRST, anniversaryKind(1, rules))
    }

    @Test
    fun `anniversaryKind returns FINAL for finalYear`() {
        assertEquals(AnniversaryKind.FINAL, anniversaryKind(2, rules))
    }

    @Test
    fun `anniversaryKind returns REGULAR for other years`() {
        assertEquals(AnniversaryKind.REGULAR, anniversaryKind(3, rules))
        assertEquals(AnniversaryKind.REGULAR, anniversaryKind(28, rules))
    }

    @Test
    fun `nextAnniversary today is anniversary date gives daysLeft 0`() {
        val deceased = Deceased(
            id = 1L,
            fullName = "Ba noi",
            relation = Relation.PATERNAL_GRANDMOTHER,
            customRelation = null,
            deathDate = LunarDate(8, 11, 1998, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val today = LocalDate(2026, 12, 16)
        val result = assertNotNull(nextAnniversary(deceased, today, rules))
        assertEquals(LocalDate(2026, 12, 16), result.nextDate)
        assertEquals(0, result.daysLeft)
        assertEquals(28, result.yearNumber)
        assertEquals(AnniversaryKind.REGULAR, result.kind)
    }

    @Test
    fun `nextAnniversary today after anniversary gives next year`() {
        val deceased = Deceased(
            id = 1L,
            fullName = "Ba noi",
            relation = Relation.PATERNAL_GRANDMOTHER,
            customRelation = null,
            deathDate = LunarDate(8, 11, 1998, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val today = LocalDate(2026, 12, 17)
        val result = assertNotNull(nextAnniversary(deceased, today, rules))
        assertEquals(LocalDate(2027, 12, 5), result.nextDate)
        assertEquals(29, result.yearNumber)
    }

    @Test
    fun `nextAnniversary first year anniversary`() {
        val deceased = Deceased(
            id = 1L,
            fullName = "Test",
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = LunarDate(1, 1, 2025, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val today = LocalDate(2025, 2, 10)
        val result = assertNotNull(nextAnniversary(deceased, today, rules))
        assertEquals(LocalDate(2026, 2, 17), result.nextDate)
        assertEquals(1, result.yearNumber)
        assertEquals(AnniversaryKind.FIRST, result.kind)
    }

    @Test
    fun `nextAnniversary final year anniversary`() {
        val deceased = Deceased(
            id = 1L,
            fullName = "Test",
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = LunarDate(1, 1, 2025, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val today = LocalDate(2026, 12, 8)
        val result = assertNotNull(nextAnniversary(deceased, today, rules))
        assertEquals(LocalDate(2027, 2, 6), result.nextDate)
        assertEquals(2, result.yearNumber)
        assertEquals(AnniversaryKind.FINAL, result.kind)
    }

    @Test
    fun `death date that never exists gives no anniversary`() {
        val deathDate = LunarDate(31, 1, 2000, false)
        val deceased = Deceased(1L, "Test", Relation.FATHER, null, deathDate, null, null, AnniversaryReminder())

        assertNull(anniversaryDate(deathDate, 2026, rules))
        assertNull(nextAnniversary(deceased, LocalDate(2026, 12, 8), rules))
    }
}
