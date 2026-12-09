package com.decoutkhanqindev.hoadang.core.domain.reminder

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.LeapMonthRule
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationKind
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationLimits
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.PlannedNotification
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ReminderPlannerTest {
    private val defaultRules = AnniversaryRules(
        firstYear = 1,
        finalYear = 2,
        leapMonthRule = LeapMonthRule.SAME_MONTH_REGULAR,
        missingDay30Rule = MissingDay30Rule.USE_DAY_29,
        prayerIds = emptyMap()
    )

    private val defaultSettings = ReminderSettings(
        isMoonDaysEnabled = true,
        moonDayTime = LocalTime(18, 0),
        isMoonDayMorningEnabled = false,
        isOccasionsEnabled = true,
        occasionEnabled = emptyMap(),
        occasionDaysBefore = listOf(7, 1),
        occasionTime = LocalTime(9, 0),
        isAnniversariesEnabled = true
    )

    private val androidLimits = NotificationLimits(60, null, null)
    private val iosLimits = NotificationLimits(400, 64, 32)

    private val mung1 = Occasion(
        id = "mung1",
        name = "Mùng 1",
        category = "monthly",
        rule = OccasionDateRule.LunarMonthly(1),
        summary = "",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = listOf("p_mung1"),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = true
    )

    private val ram = Occasion(
        id = "ram",
        name = "Rằm",
        category = "monthly",
        rule = OccasionDateRule.LunarMonthly(15),
        summary = "",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = listOf("p_ram"),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = true
    )

    private val ongTao = Occasion(
        id = "ong_tao",
        name = "Ông Táo",
        category = "yearly",
        rule = OccasionDateRule.LunarYearly(12, 23),
        summary = "",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = emptyList(),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = true
    )

    private val tet = Occasion(
        id = "tet",
        name = "Tết",
        category = "yearly",
        rule = OccasionDateRule.LunarYearly(1, 1),
        summary = "",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = emptyList(),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = true
    )

    private val vuLan = Occasion(
        id = "vu_lan",
        name = "Vu Lan",
        category = "yearly",
        rule = OccasionDateRule.LunarYearly(7, 15),
        summary = "",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = emptyList(),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = true
    )

    private val baNoi = Deceased(
        id = 1L,
        fullName = "Bà nội",
        relation = Relation.PATERNAL_GRANDMOTHER,
        customRelation = null,
        deathDate = LunarDate(8, 11, 1998, false),
        photoPath = null,
        note = null,
        reminder = AnniversaryReminder()
    )

    @Test
    fun `Android now 2026-12-08 10-00 has moon day eve and anniversary`() {
        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0)),
            settings = defaultSettings,
            deceased = listOf(baNoi),
            events = emptyList(),
            occasions = listOf(mung1, ram, ongTao, tet, vuLan),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        val moonEve = result.find {
            it.kind == NotificationKind.MOON_DAY_EVE && it.date == LocalDate(2026, 12, 9)
        }
        assertNotNull(moonEve)
        assertEquals(LocalDateTime(LocalDate(2026, 12, 8), LocalTime(18, 0)), moonEve.at)
        val prayerTarget = moonEve.target as NotificationTarget.Prayer
        assertEquals("p_mung1", prayerTarget.prayerId)

        val anniversary = result.find {
            it.kind == NotificationKind.ANNIVERSARY && it.date == LocalDate(2026, 12, 16)
        }
        assertTrue(anniversary != null)
        assertEquals(LocalDateTime(LocalDate(2026, 12, 9), LocalTime(9, 0)), anniversary.at)

        val evening = result.find {
            it.kind == NotificationKind.ANNIVERSARY_EVENING && it.date == LocalDate(2026, 12, 16)
        }
        assertTrue(evening != null)
        assertEquals(LocalDateTime(LocalDate(2026, 12, 15), LocalTime(18, 0)), evening.at)

        val taoOccasions = result.filter {
            it.kind == NotificationKind.OCCASION && it.name == "Ông Táo" && it.date == LocalDate(2027, 1, 30)
        }
        assertEquals(2, taoOccasions.size)
        assertTrue(taoOccasions.any { it.at == LocalDateTime(LocalDate(2027, 1, 23), LocalTime(9, 0)) })
        assertTrue(taoOccasions.any { it.at == LocalDateTime(LocalDate(2027, 1, 29), LocalTime(9, 0)) })

        assertTrue(result.isSortedByAtAndPriority())

        assertTrue(result.all { it.at > input.now })
        assertTrue(result.all { it.at.date <= LocalDate(2027, 2, 6) })
    }

    @Test
    fun `now 2026-12-08 19-00 filters out past moon eve`() {
        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(19, 0)),
            settings = defaultSettings,
            deceased = listOf(baNoi),
            events = emptyList(),
            occasions = listOf(mung1, ram, ongTao, tet, vuLan),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        val moonEve = result.find {
            it.kind == NotificationKind.MOON_DAY_EVE && it.date == LocalDate(2026, 12, 9)
        }
        assertTrue(moonEve == null)
    }

    @Test
    fun `now 2026-12-08 17-00 different timezone has moon eve`() {
        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(17, 0)),
            settings = defaultSettings,
            deceased = listOf(baNoi),
            events = emptyList(),
            occasions = listOf(mung1, ram, ongTao, tet, vuLan),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        val moonEve = result.find {
            it.kind == NotificationKind.MOON_DAY_EVE && it.date == LocalDate(2026, 12, 9)
        }
        assertTrue(moonEve != null)
        assertEquals(LocalDateTime(LocalDate(2026, 12, 8), LocalTime(18, 0)), moonEve.at)
    }

    @Test
    fun `Vu Lan merges with moon day`() {
        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2027, 8, 1), LocalTime(10, 0)),
            settings = defaultSettings,
            deceased = emptyList(),
            events = emptyList(),
            occasions = listOf(mung1, ram, ongTao, tet, vuLan),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        val moonEveForVuLan = result.find {
            (it.kind == NotificationKind.MOON_DAY_EVE || it.kind == NotificationKind.MOON_DAY_MORNING) &&
            it.date == LocalDate(2027, 8, 16)
        }
        assertTrue(moonEveForVuLan == null)

        val vuLanOccasion = result.find {
            it.kind == NotificationKind.OCCASION && it.name == "Vu Lan" && it.date == LocalDate(2027, 8, 16)
        }
        assertTrue(vuLanOccasion != null)
    }

    @Test
    fun `max 2 moon-occasion items per day`() {
        val occasion1 = Occasion(
            id = "test1",
            name = "Test 1",
            category = "yearly",
            rule = OccasionDateRule.LunarYearly(1, 1),
            summary = "",
            offerings = emptyList(),
            vegetarianOfferings = null,
            prayerIds = emptyList(),
            tips = emptyList(),
            isDayOff = false,
            isReminderDefault = true
        )
        val occasion2 = Occasion(
            id = "test2",
            name = "Test 2",
            category = "yearly",
            rule = OccasionDateRule.LunarYearly(1, 1),
            summary = "",
            offerings = emptyList(),
            vegetarianOfferings = null,
            prayerIds = emptyList(),
            tips = emptyList(),
            isDayOff = false,
            isReminderDefault = true
        )
        val occasion3 = Occasion(
            id = "test3",
            name = "Test 3",
            category = "yearly",
            rule = OccasionDateRule.LunarYearly(1, 1),
            summary = "",
            offerings = emptyList(),
            vegetarianOfferings = null,
            prayerIds = emptyList(),
            tips = emptyList(),
            isDayOff = false,
            isReminderDefault = true
        )

        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0)),
            settings = defaultSettings.copy(isMoonDaysEnabled = false),
            deceased = emptyList(),
            events = emptyList(),
            occasions = listOf(occasion1, occasion2, occasion3),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        val moonOccasionKinds = setOf(
            NotificationKind.MOON_DAY_EVE,
            NotificationKind.MOON_DAY_MORNING,
            NotificationKind.OCCASION
        )
        val byDate = result
            .filter { it.kind in moonOccasionKinds }
            .groupBy { it.at.date }

        for ((_, items) in byDate) {
            assertTrue(items.size <= 2, "Date has more than 2 moon/occasion items: $items")
        }
    }

    @Test
    fun `iOS with 20 deceased has budget applied`() {
        val deceasedList = (1..20).map { i ->
            Deceased(
                id = i.toLong(),
                fullName = "Person $i",
                relation = Relation.OTHER,
                customRelation = "Relation $i",
                deathDate = LunarDate(i, 1, 2020, false),
                photoPath = null,
                note = null,
                reminder = AnniversaryReminder()
            )
        }

        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0)),
            settings = defaultSettings.copy(isMoonDayMorningEnabled = true),
            deceased = deceasedList,
            events = emptyList(),
            occasions = listOf(mung1, ram),
            anniversaryRules = defaultRules,
            limits = iosLimits,
            bellMarkCount = 10
        )
        val result = ReminderPlanner.plan(input)

        assertEquals(54, result.size)

        val anniversaryKinds = setOf(NotificationKind.ANNIVERSARY, NotificationKind.ANNIVERSARY_EVENING)
        for (id in 1L..16L) {
            val personNotifications = result.filter {
                (it.kind in anniversaryKinds) &&
                (it.target as NotificationTarget.Memorial).deceasedId == id
            }
            assertTrue(personNotifications.isNotEmpty(), "Person $id should have at least one anniversary notification")
        }

        assertTrue(result.any { it.kind == NotificationKind.ANNIVERSARY_EVENING })

        assertTrue(result.isSortedByAtAndPriority())
    }

    @Test
    fun `isMoonDaysEnabled false removes moon day notifications`() {
        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0)),
            settings = defaultSettings.copy(isMoonDaysEnabled = false),
            deceased = listOf(baNoi),
            events = emptyList(),
            occasions = listOf(mung1, ram, ongTao, tet, vuLan),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        assertTrue(result.none { it.kind == NotificationKind.MOON_DAY_EVE })
        assertTrue(result.none { it.kind == NotificationKind.MOON_DAY_MORNING })
    }

    @Test
    fun `occasionEnabled false removes occasion notifications`() {
        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0)),
            settings = defaultSettings.copy(occasionEnabled = mapOf("ong_tao" to false)),
            deceased = listOf(baNoi),
            events = emptyList(),
            occasions = listOf(mung1, ram, ongTao, tet, vuLan),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        assertTrue(result.none { it.name == "Ông Táo" })
    }

    @Test
    fun `isAnniversariesEnabled false removes anniversary notifications`() {
        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0)),
            settings = defaultSettings.copy(isAnniversariesEnabled = false),
            deceased = listOf(baNoi),
            events = emptyList(),
            occasions = listOf(mung1, ram, ongTao, tet, vuLan),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        assertTrue(result.none { it.kind == NotificationKind.ANNIVERSARY })
        assertTrue(result.none { it.kind == NotificationKind.ANNIVERSARY_EVENING })
    }

    @Test
    fun `anniversary near end has reminder but evening filtered`() {
        val deceased = Deceased(
            id = 1L,
            fullName = "Test",
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = LunarDate(4, 1, 2020, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0)),
            settings = defaultSettings,
            deceased = listOf(deceased),
            events = emptyList(),
            occasions = emptyList(),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        val anniversary = result.find {
            it.kind == NotificationKind.ANNIVERSARY && it.date == LocalDate(2027, 2, 9)
        }
        assertTrue(anniversary != null)
        assertEquals(LocalDateTime(LocalDate(2027, 2, 2), LocalTime(9, 0)), anniversary.at)

        val evening = result.find {
            it.kind == NotificationKind.ANNIVERSARY_EVENING && it.date == LocalDate(2027, 2, 9)
        }
        assertTrue(evening == null)
    }

    @Test
    fun `merge after occasion passed still blocks moon day`() {
        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2027, 8, 15), LocalTime(10, 0)),
            settings = defaultSettings,
            deceased = emptyList(),
            events = emptyList(),
            occasions = listOf(mung1, ram, vuLan),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        val moonDayForVuLan = result.filter {
            (it.kind == NotificationKind.MOON_DAY_EVE || it.kind == NotificationKind.MOON_DAY_MORNING) &&
            it.date == LocalDate(2027, 8, 16)
        }
        assertTrue(moonDayForVuLan.isEmpty())
    }

    @Test
    fun `step g keeps occasion before moon day morning`() {
        val x1 = Occasion(
            id = "x1",
            name = "X1",
            category = "yearly",
            rule = OccasionDateRule.LunarYearly(1, 2),
            summary = "",
            offerings = emptyList(),
            vegetarianOfferings = null,
            prayerIds = emptyList(),
            tips = emptyList(),
            isDayOff = false,
            isReminderDefault = true
        )
        val x2 = Occasion(
            id = "x2",
            name = "X2",
            category = "yearly",
            rule = OccasionDateRule.LunarYearly(1, 2),
            summary = "",
            offerings = emptyList(),
            vegetarianOfferings = null,
            prayerIds = emptyList(),
            tips = emptyList(),
            isDayOff = false,
            isReminderDefault = true
        )

        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2027, 1, 20), LocalTime(10, 0)),
            settings = defaultSettings.copy(isMoonDayMorningEnabled = true),
            deceased = emptyList(),
            events = emptyList(),
            occasions = listOf(x1, x2),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        val moonOccasionKinds = setOf(
            NotificationKind.MOON_DAY_EVE,
            NotificationKind.MOON_DAY_MORNING,
            NotificationKind.OCCASION
        )
        val onDate = result.filter {
            it.kind in moonOccasionKinds && it.at.date == LocalDate(2027, 2, 6)
        }

        assertEquals(2, onDate.size)
        assertTrue(onDate.all { it.kind == NotificationKind.OCCASION })
        assertTrue(onDate.all { it.date == LocalDate(2027, 2, 7) })
        assertTrue(onDate.all { it.at == LocalDateTime(LocalDate(2027, 2, 6), LocalTime(9, 0)) })

        val moonMorning = result.find {
            it.kind == NotificationKind.MOON_DAY_MORNING && it.at == LocalDateTime(LocalDate(2027, 2, 6), LocalTime(6, 0))
        }
        assertTrue(moonMorning == null)
    }

    @Test
    fun `iOS small budget keeps placeholder of far anniversary`() {
        val far = Deceased(
            id = 7L,
            fullName = "Test",
            relation = Relation.FATHER,
            customRelation = null,
            deathDate = LunarDate(15, 3, 2020, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0)),
            settings = defaultSettings.copy(isMoonDayMorningEnabled = true),
            deceased = listOf(far),
            events = emptyList(),
            occasions = listOf(mung1, ram),
            anniversaryRules = defaultRules,
            limits = iosLimits,
            bellMarkCount = 59
        )
        val result = ReminderPlanner.plan(input)

        assertEquals(5, result.size)
        assertTrue(result.any { it.kind == NotificationKind.ANNIVERSARY && it.target == NotificationTarget.Memorial(7L) })
        assertEquals(4, result.count { it.kind == NotificationKind.MOON_DAY_EVE || it.kind == NotificationKind.MOON_DAY_MORNING })
    }

    @Test
    fun `death date that never exists plans no anniversary and keeps the others`() {
        val broken = baNoi.copy(id = 9L, deathDate = LunarDate(31, 1, 2000, false))
        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0)),
            settings = defaultSettings,
            deceased = listOf(baNoi, broken),
            events = emptyList(),
            occasions = listOf(mung1, ram),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        assertTrue(result.none { it.target == NotificationTarget.Memorial(9L) })
        assertTrue(result.any { it.target == NotificationTarget.Memorial(1L) })
    }

    @Test
    fun `anniversary notification uses callName not fullName`() {
        val ongNoi = Deceased(
            id = 1L,
            fullName = "Nguyễn Văn Tên Đầy Đủ",
            relation = Relation.PATERNAL_GRANDFATHER,
            customRelation = null,
            deathDate = LunarDate(8, 11, 1998, false),
            photoPath = null,
            note = null,
            reminder = AnniversaryReminder()
        )
        val input = ReminderPlanInput(
            now = LocalDateTime(LocalDate(2026, 12, 8), LocalTime(10, 0)),
            settings = defaultSettings,
            deceased = listOf(ongNoi),
            events = emptyList(),
            occasions = listOf(mung1, ram),
            anniversaryRules = defaultRules,
            limits = androidLimits,
            bellMarkCount = 0
        )
        val result = ReminderPlanner.plan(input)

        val anniversary = result.find { it.kind == NotificationKind.ANNIVERSARY }
        assertNotNull(anniversary)
        assertEquals("ông nội", anniversary.name)
    }

    private fun List<PlannedNotification>.isSortedByAtAndPriority(): Boolean {
        for (i in 0 until size - 1) {
            val curr = this[i]
            val next = this[i + 1]
            if (curr.at > next.at) return false
            if (curr.at == next.at) {
                val p1 = priorityValue(curr.kind)
                val p2 = priorityValue(next.kind)
                if (p1 > p2) return false
                if (p1 == p2 && curr.id > next.id) return false
            }
        }
        return true
    }

    private fun priorityValue(kind: NotificationKind): Int = when (kind) {
        NotificationKind.ANNIVERSARY, NotificationKind.ANNIVERSARY_EVENING -> 0
        NotificationKind.PERSONAL_EVENT -> 1
        NotificationKind.OCCASION -> 2
        NotificationKind.MOON_DAY_EVE, NotificationKind.MOON_DAY_MORNING -> 3
    }
}
