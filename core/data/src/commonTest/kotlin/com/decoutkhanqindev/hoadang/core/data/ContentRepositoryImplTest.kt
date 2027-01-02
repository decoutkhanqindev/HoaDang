package com.decoutkhanqindev.hoadang.core.data

import com.decoutkhanqindev.hoadang.core.domain.calendar.Can
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.data.repository.ContentRepositoryImpl
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind
import com.decoutkhanqindev.hoadang.core.domain.model.LeapMonthRule
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ContentRepositoryImplTest {
    private val repository = ContentRepositoryImpl(TestContentPack.loader())
    private val broken = ContentRepositoryImpl(TestContentPack.brokenLoader())

    @Test
    fun `info comes from the manifest and the holiday file`() = runTest {
        val info = repository.info()

        assertEquals(3, info.packVersion)
        assertEquals("1.0.3", info.contentVersion)
        assertEquals(LocalDate(2026, 11, 29), info.updatedAt)
        assertEquals(LocalDate(2026, 11, 20), info.holidaysUpdatedAt)
        assertEquals(listOf(2026, 2027), info.holidayYears)
        assertFalse(info.hasUpdateSource)
        assertEquals(info, repository.observeInfo().first())
    }

    @Test
    fun `quote follows the day of the year`() = runTest {
        assertEquals("q1", repository.quote(LocalDate(2026, 1, 1))?.id)
        assertEquals("q2", repository.quote(LocalDate(2026, 1, 2))?.id)
        assertEquals("q1", repository.quote(LocalDate(2026, 1, 4))?.id)
        assertEquals("q2", repository.quote(LocalDate(2026, 12, 31))?.id)
    }

    @Test
    fun `holidays are read per year and a missing year is empty`() = runTest {
        val holidays2027 = repository.holidays(2027)

        assertEquals(1, holidays2027.size)
        assertEquals(LocalDate(2027, 2, 5), holidays2027[0].from)
        assertEquals(LocalDate(2027, 2, 9), holidays2027[0].to)
        assertTrue(holidays2027[0].isDayOff)
        assertTrue(repository.holidays(2028).isEmpty())
    }

    @Test
    fun `anniversary rules come from the pack and drop unknown kinds`() = runTest {
        val rules = repository.anniversaryRules()

        assertEquals(1, rules.firstYear)
        assertEquals(3, rules.finalYear)
        assertEquals(LeapMonthRule.SAME_MONTH_REGULAR, rules.leapMonthRule)
        assertEquals(MissingDay30Rule.USE_DAY_29, rules.missingDay30Rule)
        assertEquals(
            mapOf(
                AnniversaryKind.FIRST to "p_first",
                AnniversaryKind.FINAL to "p_final",
                AnniversaryKind.REGULAR to "p_regular",
            ),
            rules.prayerIds,
        )
    }

    @Test
    fun `almanac rules map chi names and drop unknown ones`() = runTest {
        val rules = repository.almanacRules()

        assertEquals(2, rules.version)
        assertEquals(mapOf(Chi.RAT to listOf(Chi.RAT, Chi.OX, Chi.DRAGON)), rules.goodHoursByDayChi)
        assertEquals(mapOf(Chi.TIGER to Chi.RAT), rules.firstDeityDayChiByMonthChi)
        assertEquals(1, rules.deities.size)
        assertEquals("Test Deity", rules.deities.first().name)
        assertTrue(rules.deities.first().isAuspicious)
        assertEquals(1, rules.officers.size)
        assertEquals("Test Officer", rules.officers.first().name)
        assertNull(rules.mansionStartDate)
        assertEquals(1, rules.mansions.size)
        assertEquals(mapOf(Can.GIAP to listOf(Can.MAU, Can.CANH)), rules.clashingCansByDayCan)
    }

    @Test
    fun `there is no update until the host is chosen`() = runTest {
        assertFalse(repository.checkForUpdate())
    }

    @Test
    fun `a broken pack falls back to the proposed rules and empty data`() = runTest {
        val rules = broken.anniversaryRules()

        assertEquals(1, rules.firstYear)
        assertEquals(2, rules.finalYear)
        assertTrue(broken.holidays(2026).isEmpty())
        assertNull(broken.quote(LocalDate(2026, 1, 1)))
        assertTrue(broken.almanacRules().goodHoursByDayChi.isEmpty())
        assertFailsWith<IllegalStateException> { broken.info() }
    }
}
