package com.decoutkhanqindev.hoadang.feature.today

import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarMonth
import com.decoutkhanqindev.hoadang.core.domain.model.DayInfo
import com.decoutkhanqindev.hoadang.core.domain.model.LunarMonthGrid
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingItem
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingKind
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.UpcomingKindValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.toDayLeafUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.lastDay
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.toPickerCells
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.toUiModel
import com.decoutkhanqindev.hoadang.feature.today.resources.Res
import com.decoutkhanqindev.hoadang.feature.today.resources.today_seal_lunar
import com.decoutkhanqindev.hoadang.feature.today.resources.today_seal_mung1
import com.decoutkhanqindev.hoadang.feature.today.resources.today_seal_ram
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TodayMapperTest {
    private fun info(date: LocalDate, goodHours: List<Chi> = listOf(Chi.TIGER, Chi.DRAGON)) =
        DayInfo(LunarCalendar.dayOf(date), AlmanacDay(goodHours), null)

    @Test
    fun `F01-1 an ordinary day maps every line of the leaf`() {
        val leaf = info(LocalDate(2026, 12, 8)).toDayLeafUiModel(Chi.CAT)

        assertEquals("Thứ Ba", leaf.weekday)
        assertEquals("Tháng 12 · 2026", leaf.monthYear)
        assertEquals("8 tháng 12", leaf.dayMonth)
        assertEquals("8", leaf.solarDay)
        assertEquals(Res.string.today_seal_lunar, leaf.sealLabel)
        assertEquals("30", leaf.lunarDay)
        assertEquals("tháng 10", leaf.lunarMonth)
        assertEquals("Bính Ngọ", leaf.lunarYear)
        assertEquals("30 tháng 10 năm Bính Ngọ", leaf.lunarFull)
        assertEquals("Bính Thìn", leaf.dayCanChi)
        assertEquals("Kỷ Hợi", leaf.monthCanChi)
        assertEquals("Đại tuyết", leaf.solarTerm)
        assertEquals("Thứ Ba, 8/12/2026", leaf.shareDate)
        assertEquals("30/10", leaf.lunarShort)
        assertEquals("30 tháng 10", leaf.lunarText)
        assertEquals(setOf(Chi.TIGER.ordinal, Chi.DRAGON.ordinal), leaf.goodHourIndexes)
        assertEquals(Chi.CAT.ordinal, leaf.currentHourIndex)
    }

    @Test
    fun `F01-1 mung 1 and ram get their seal labels`() {
        val mung1 = info(LocalDate(2026, 12, 9)).toDayLeafUiModel(null)
        val ram = info(LocalDate(2026, 12, 23)).toDayLeafUiModel(null)

        assertEquals(Res.string.today_seal_mung1, mung1.sealLabel)
        assertEquals("tháng 11", mung1.lunarMonth)
        assertEquals(Res.string.today_seal_ram, ram.sealLabel)
        assertEquals("Tân Mùi", ram.dayCanChi)
        assertEquals("Canh Tý", ram.monthCanChi)
        assertEquals("Đông chí", ram.solarTerm)
        assertNull(ram.currentHourIndex)
    }

    @Test
    fun `F01-1 a day of the leap month 2025 says leap month`() {
        val leaf = info(LocalDate(2025, 8, 1)).toDayLeafUiModel(null)

        assertEquals("tháng 6 nhuận", leaf.lunarMonth)
    }

    @Test
    fun `F01-8 the lunar grid of month 12 2026 has 29 days from Monday`() {
        val first = LunarCalendar.toSolar(LunarDate(1, 12, 2026, false))!!
        val month = LunarMonth(month = 12, year = 2026, isLeapMonth = false, firstDay = first, lengthDays = 29)
        val last = month.lastDay()
        val gridStart = first.minus(first.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
        val gridEnd = last.plus(7 - last.dayOfWeek.isoDayNumber, DateTimeUnit.DAY)
        val days = (0..gridStart.daysUntil(gridEnd)).map { offset ->
            LunarCalendar.dayOf(gridStart.plus(offset, DateTimeUnit.DAY))
        }

        val cells = LunarMonthGrid(month, days).toPickerCells()

        assertEquals(29, cells.count { it.isInMonth })
        assertEquals(0, cells.size % 7)
        assertEquals(DayOfWeek.MONDAY, cells.first().date.dayOfWeek)
        assertEquals("1", cells.first { it.isInMonth }.primary)
        assertTrue(cells.first { it.isInMonth }.isNewMoon)
    }

    @Test
    fun `a day without good hours hides the dial`() {
        assertNull(info(LocalDate(2026, 12, 8), goodHours = emptyList()).toDayLeafUiModel(null).goodHourIndexes)
    }

    @Test
    fun `only a moon day still ahead shows the reminder time`() {
        val today = LocalDate(2026, 12, 8)
        val tomorrowMoon = UpcomingItem(UpcomingKind.MUNG1, LocalDate(2026, 12, 9), "mùng 1 tháng 11", "", "p_mung1")
        val todayMoon = tomorrowMoon.copy(date = today)
        val anniversary = UpcomingItem(UpcomingKind.ANNIVERSARY, LocalDate(2026, 12, 16), "bà nội", "8 tháng 11", "4")

        val tomorrow = tomorrowMoon.toUiModel(today, "18:00")

        assertEquals(UpcomingKindValue.MUNG1, tomorrow.kind)
        assertEquals("Thứ Tư", tomorrow.weekday)
        assertEquals(1, tomorrow.daysLeft)
        assertEquals("18:00", tomorrow.reminderTime)
        assertNull(todayMoon.toUiModel(today, "18:00").reminderTime)
        assertNull(anniversary.toUiModel(today, "18:00").reminderTime)
        assertEquals(8, anniversary.toUiModel(today, null).daysLeft)
    }
}
