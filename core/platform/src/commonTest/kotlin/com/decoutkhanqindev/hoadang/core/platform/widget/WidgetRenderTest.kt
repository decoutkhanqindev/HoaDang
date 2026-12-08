package com.decoutkhanqindev.hoadang.core.platform.widget

import com.decoutkhanqindev.hoadang.core.domain.calendar.Can
import com.decoutkhanqindev.hoadang.core.domain.calendar.CanChi
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.SolarTerm
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.MonthCell
import com.decoutkhanqindev.hoadang.core.domain.model.MonthGrid
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetDay
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetStyle
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WidgetRenderTest {
    @Test
    fun `day widget has weekday solarDay lunarDate yearCanChi from snapshot`() {
        val snapshot = snapshot(LocalDate(2026, 12, 8))
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_DAY_WIDE)

        assertEquals("Thứ Ba", render.day?.weekday)
        assertEquals("8", render.day?.solarDay)
        assertEquals("30 tháng 10", render.day?.lunarDate)
        assertEquals("Bính Ngọ", render.day?.yearCanChi)
    }

    @Test
    fun `type without style uses DEFAULT_STYLE`() {
        val snapshot = snapshot(LocalDate(2026, 12, 8), styles = emptyMap())
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_DAY_WIDE)

        assertEquals(WidgetRender.DEFAULT_STYLE.background, render.style.background)
        assertEquals(WidgetRender.DEFAULT_STYLE.opacity, render.style.opacity)
        assertEquals(WidgetRender.DEFAULT_STYLE.textColor, render.style.textColor)
        assertEquals(WidgetRender.DEFAULT_STYLE.isEventLineVisible, render.style.isEventLineVisible)
    }

    @Test
    fun `textScale normal is 1_0`() {
        val style = WidgetStyle("glass", 0.6f, "system", "normal", true)
        val snapshot = snapshot(LocalDate(2026, 12, 8), styles = mapOf(WidgetRender.TYPE_DAY_WIDE to style))
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_DAY_WIDE)

        assertEquals(1f, render.style.textScale)
    }

    @Test
    fun `textScale large is 1_15`() {
        val style = WidgetStyle("glass", 0.6f, "system", "large", true)
        val snapshot = snapshot(LocalDate(2026, 12, 8), styles = mapOf(WidgetRender.TYPE_DAY_WIDE to style))
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_DAY_WIDE)

        assertEquals(1.15f, render.style.textScale)
    }

    @Test
    fun `textScale xlarge is 1_3`() {
        val style = WidgetStyle("glass", 0.6f, "system", "xlarge", true)
        val snapshot = snapshot(LocalDate(2026, 12, 8), styles = mapOf(WidgetRender.TYPE_DAY_WIDE to style))
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_DAY_WIDE)

        assertEquals(1.3f, render.style.textScale)
    }

    @Test
    fun `isQuoteLine is true when wideMode is quote`() {
        val snapshot = snapshot(LocalDate(2026, 12, 8), wideMode = WidgetRender.WIDE_MODE_QUOTE)
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_DAY_WIDE)

        assertTrue(render.style.isQuoteLine)
    }

    @Test
    fun `isQuoteLine is false when wideMode is not quote`() {
        val snapshot = snapshot(LocalDate(2026, 12, 8), wideMode = "hours")
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_DAY_WIDE)

        assertFalse(render.style.isQuoteLine)
    }

    @Test
    fun `month cell on lunar day 1 shows day slash month format`() {
        val snapshot = monthSnapshot(LocalDate(2026, 12, 8))
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_MONTH)

        val firstCell = render.month?.cells?.find { it.lunarDay == "1/11" }
        assertTrue(firstCell != null)
    }

    @Test
    fun `month cell on lunar day 1 has isMoonDay true`() {
        val snapshot = monthSnapshot(LocalDate(2026, 12, 8))
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_MONTH)

        val firstCell = render.month?.cells?.find { it.lunarDay == "1/11" }
        assertTrue(firstCell?.isMoonDay == true)
    }

    @Test
    fun `month cell on full moon day 15 has isMoonDay true`() {
        val snapshot = monthSnapshotWithFullMoon(LocalDate(2026, 12, 8))
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_MONTH)

        val fullMoonCell = render.month?.cells?.filter { it.isMoonDay }
        assertTrue(fullMoonCell?.any { it.lunarDay == "15" } == true)
    }

    private fun snapshot(
        date: LocalDate,
        styles: Map<String, WidgetStyle> = mapOf(WidgetRender.TYPE_DAY_WIDE to WidgetRender.DEFAULT_STYLE),
        wideMode: String = "hours",
    ): WidgetSnapshot {
        val actualStyles = if (styles.isEmpty()) {
            mapOf(WidgetRender.TYPE_DAY_WIDE to WidgetStyle("glass", 0.6f, "system", "large", true))
        } else {
            styles
        }
        return WidgetSnapshot(
            today = date,
            days = listOf(
                WidgetDay(
                    day = com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay(
                        date = date,
                        lunar = LunarDate(30, 10, 2026, false),
                        dayCanChi = CanChi(Can.BINH, Chi.TIGER),
                        monthCanChi = CanChi(Can.CANH, Chi.RAT),
                        yearCanChi = CanChi(Can.BINH, Chi.HORSE),
                        solarTerm = SolarTerm.DAI_TUYET,
                    ),
                    goodHours = listOf(Chi.TIGER, Chi.DRAGON),
                    items = emptyList(),
                    quote = DailyQuote("1", "Test quote", "Source", "daily"),
                ),
            ),
            months = emptyList(),
            countdown = null,
            settings = WidgetSettings(
                styles = actualStyles,
                wideMode = wideMode,
                countdownTarget = "auto",
            ),
        )
    }

    private fun monthSnapshot(date: LocalDate): WidgetSnapshot {
        val style = WidgetRender.DEFAULT_STYLE
        val cell = MonthCell(
            day = com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay(
                date = date,
                lunar = LunarDate(1, 11, 2026, false),
                dayCanChi = CanChi(Can.BINH, Chi.TIGER),
                monthCanChi = CanChi(Can.CANH, Chi.RAT),
                yearCanChi = CanChi(Can.BINH, Chi.GOAT),
                solarTerm = SolarTerm.DAI_TUYET,
            ),
            isInMonth = true,
            isToday = true,
            hasAnniversary = false,
            hasOccasion = false,
            isDayOff = false,
        )
        return WidgetSnapshot(
            today = date,
            days = emptyList(),
            months = listOf(
                MonthGrid(
                    year = 2026,
                    month = 12,
                    weeks = 5,
                    cells = listOf(cell),
                    lunarMonths = emptyList(),
                ),
            ),
            countdown = null,
            settings = WidgetSettings(
                styles = mapOf(WidgetRender.TYPE_MONTH to style),
                wideMode = "hours",
                countdownTarget = "auto",
            ),
        )
    }

    private fun monthSnapshotWithFullMoon(date: LocalDate): WidgetSnapshot {
        val style = WidgetRender.DEFAULT_STYLE
        val cell1 = MonthCell(
            day = com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay(
                date = date,
                lunar = LunarDate(1, 11, 2026, false),
                dayCanChi = CanChi(Can.BINH, Chi.TIGER),
                monthCanChi = CanChi(Can.CANH, Chi.RAT),
                yearCanChi = CanChi(Can.BINH, Chi.GOAT),
                solarTerm = SolarTerm.DAI_TUYET,
            ),
            isInMonth = true,
            isToday = true,
            hasAnniversary = false,
            hasOccasion = false,
            isDayOff = false,
        )
        val cell15 = MonthCell(
            day = com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay(
                date = date.plus(14, DateTimeUnit.DAY),
                lunar = LunarDate(15, 11, 2026, false),
                dayCanChi = CanChi(Can.CANH, Chi.MONKEY),
                monthCanChi = CanChi(Can.CANH, Chi.RAT),
                yearCanChi = CanChi(Can.BINH, Chi.GOAT),
                solarTerm = SolarTerm.DONG_CHI,
            ),
            isInMonth = true,
            isToday = false,
            hasAnniversary = false,
            hasOccasion = false,
            isDayOff = false,
        )
        return WidgetSnapshot(
            today = date,
            days = emptyList(),
            months = listOf(
                MonthGrid(
                    year = 2026,
                    month = 12,
                    weeks = 5,
                    cells = listOf(cell1, cell15),
                    lunarMonths = emptyList(),
                ),
            ),
            countdown = null,
            settings = WidgetSettings(
                styles = mapOf(WidgetRender.TYPE_MONTH to style),
                wideMode = "hours",
                countdownTarget = "auto",
            ),
        )
    }
}
