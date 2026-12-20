package com.decoutkhanqindev.hoadang.core.platform.widget

import com.decoutkhanqindev.hoadang.core.domain.calendar.Can
import com.decoutkhanqindev.hoadang.core.domain.calendar.CanChi
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.SolarTerm
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.MonthCell
import com.decoutkhanqindev.hoadang.core.domain.model.MonthGrid
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetCountdown
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetDay
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetStyle
import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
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
    fun `glass background keeps paper readable at every opacity`() {
        assertEquals(0.9f, WidgetRender.fillAlpha(WidgetRender.BACKGROUND_GLASS, 0.6f), 0.001f)
        assertEquals(0.75f, WidgetRender.fillAlpha(WidgetRender.BACKGROUND_GLASS, 0f), 0.001f)
        assertEquals(1f, WidgetRender.fillAlpha(WidgetRender.BACKGROUND_GLASS, 1f), 0.001f)
    }

    @Test
    fun `other backgrounds use opacity as is`() {
        assertEquals(0.6f, WidgetRender.fillAlpha("white", 0.6f), 0.001f)
        assertEquals(0.6f, WidgetRender.fillAlpha("dark", 0.6f), 0.001f)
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

    @Test
    fun `day widget for date shows weekday and lunar date of that date`() {
        val day1 = widgetDay(LocalDate(2026, 12, 8), LunarDate(30, 10, 2026, false), CanChi(Can.BINH, Chi.TIGER))
        val day3 = widgetDay(LocalDate(2026, 12, 10), LunarDate(2, 11, 2026, false), CanChi(Can.CANH, Chi.DRAGON))
        val snapshot = snapshotWithDays(LocalDate(2026, 12, 8), listOf(day1, day3))
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_DAY_WIDE, LocalDate(2026, 12, 10))

        assertEquals("Thứ Năm", render.day?.weekday)
        assertEquals("10", render.day?.solarDay)
        assertEquals("2 tháng 11", render.day?.lunarDate)
        assertEquals("Canh Thìn", render.day?.dayCanChi)
    }

    @Test
    fun `month grid isToday moves to specified date`() {
        val snapshot = monthSnapshotWithTwoCells(LocalDate(2026, 12, 8), LocalDate(2026, 12, 10))
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_MONTH, LocalDate(2026, 12, 10))

        val todayCell = render.month?.cells?.find { it.isToday }
        assertEquals("10", todayCell?.solarDay)
    }

    @Test
    fun `countdown daysLeft decreases with later date`() {
        val countdown = WidgetCountdown("Tết", LocalDate(2026, 12, 15), 7, NotificationTarget.Festival("tet"))
        val snapshot = snapshotWithCountdown(LocalDate(2026, 12, 8), countdown)
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_COUNTDOWN, LocalDate(2026, 12, 10))

        assertEquals(5, render.countdown?.daysLeft)
    }

    @Test
    fun `countdown is null when date passes target`() {
        val countdown = WidgetCountdown("Tết", LocalDate(2026, 12, 15), 7, NotificationTarget.Festival("tet"))
        val snapshot = snapshotWithCountdown(LocalDate(2026, 12, 8), countdown)
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_COUNTDOWN, LocalDate(2026, 12, 16))

        assertNull(render.countdown)
    }

    @Test
    fun `countdown kind follows its target`() {
        val today = LocalDate(2026, 12, 8)
        fun kindOf(target: NotificationTarget) = snapshotWithCountdown(today, WidgetCountdown("Mốc", today, 0, target))
            .toWidgetRender(WidgetRender.TYPE_COUNTDOWN, today)
            .countdown?.kind

        assertEquals(WidgetRender.COUNTDOWN_MEMORIAL, kindOf(NotificationTarget.Memorial(1)))
        assertEquals(WidgetRender.COUNTDOWN_FESTIVAL, kindOf(NotificationTarget.Festival("tet")))
        assertEquals(WidgetRender.COUNTDOWN_EVENT, kindOf(NotificationTarget.PersonalEvent(1)))
        assertEquals(WidgetRender.COUNTDOWN_MOON_NEW, kindOf(NotificationTarget.Prayer(null, today)))
    }

    @Test
    fun `countdown to a full moon day uses the full moon kind`() {
        val today = LocalDate(2026, 12, 8)
        val fullMoon = LocalDate(2026, 12, 23)
        val days = listOf(
            widgetDay(today, LunarDate(30, 10, 2026, false), CanChi(Can.BINH, Chi.TIGER)),
            widgetDay(fullMoon, LunarDate(15, 11, 2026, false), CanChi(Can.BINH, Chi.TIGER)),
        )
        val snapshot = snapshotWithDays(today, days)
            .copy(countdown = WidgetCountdown("Rằm", fullMoon, 15, NotificationTarget.Prayer(null, fullMoon)))

        assertEquals(WidgetRender.COUNTDOWN_MOON_FULL, snapshot.toWidgetRender(WidgetRender.TYPE_COUNTDOWN, today).countdown?.kind)
    }

    @Test
    fun `month cell keeps anniversary apart from occasion`() {
        val grid = monthGrid(2026, 12, listOf(LocalDate(2026, 12, 16), LocalDate(2026, 12, 24)))
        val cells = grid.cells.mapIndexed { index, cell -> cell.copy(hasAnniversary = index == 0, hasOccasion = index == 1) }
        val snapshot = snapshotWithMonths(LocalDate(2026, 12, 8), listOf(grid.copy(cells = cells)))
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_MONTH, LocalDate(2026, 12, 8))

        assertEquals(listOf(true, false), render.month?.cells?.map { it.hasAnniversary })
        assertEquals(listOf(true, true), render.month?.cells?.map { it.hasMark })
    }

    @Test
    fun `widgetDates returns dates from today to end of last month`() {
        val day1 = widgetDay(LocalDate(2026, 12, 8), LunarDate(30, 10, 2026, false), CanChi(Can.BINH, Chi.TIGER))
        val day2 = widgetDay(LocalDate(2026, 12, 9), LunarDate(1, 11, 2026, false), CanChi(Can.DINH, Chi.CAT))
        val day3 = widgetDay(LocalDate(2026, 12, 10), LunarDate(2, 11, 2026, false), CanChi(Can.CANH, Chi.DRAGON))
        val month1 = monthGrid(2026, 12, listOf(LocalDate(2026, 12, 1), LocalDate(2026, 12, 31)))
        val month2 = monthGrid(2027, 1, listOf(LocalDate(2027, 1, 1), LocalDate(2027, 1, 31)))
        val snapshot = snapshotWithDaysAndMonths(LocalDate(2026, 12, 8), listOf(day1, day2, day3), listOf(month1, month2))

        val dates = snapshot.widgetDates()

        assertEquals(listOf(LocalDate(2026, 12, 8), LocalDate(2026, 12, 9), LocalDate(2026, 12, 10)), dates)
    }

    @Test
    fun `month grid for date in second month uses second month grid`() {
        val month1 = monthGrid(2026, 12, listOf(LocalDate(2026, 12, 1), LocalDate(2026, 12, 31)))
        val month2 = monthGrid(2027, 1, listOf(LocalDate(2027, 1, 1), LocalDate(2027, 1, 31)))
        val snapshot = snapshotWithMonths(LocalDate(2026, 12, 8), listOf(month1, month2))
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_MONTH, LocalDate(2027, 1, 15))

        assertEquals(1, render.month?.month)
        assertEquals(2027, render.month?.year)
    }

    @Test
    fun `early next month date uses next month grid even when this grid shows it as a trailing cell`() {
        val month1 = monthGrid(2026, 12, listOf(LocalDate(2026, 12, 1), LocalDate(2027, 1, 2)))
        val month2 = monthGrid(2027, 1, listOf(LocalDate(2027, 1, 1), LocalDate(2027, 1, 31)))
        val snapshot = snapshotWithMonths(LocalDate(2026, 12, 8), listOf(month1, month2))

        val render = snapshot.toWidgetRender(WidgetRender.TYPE_MONTH, LocalDate(2027, 1, 2))

        assertEquals(1, render.month?.month)
    }

    @Test
    fun `widgetDates stops at the last day of the next month`() {
        val days = listOf(LocalDate(2027, 1, 31), LocalDate(2027, 2, 1), LocalDate(2027, 2, 3)).map {
            widgetDay(it, LunarDate(1, 1, 2027, false), CanChi(Can.BINH, Chi.TIGER))
        }
        val month1 = monthGrid(2026, 12, listOf(LocalDate(2026, 12, 1), LocalDate(2026, 12, 31)))
        val month2 = monthGrid(2027, 1, listOf(LocalDate(2027, 1, 1), LocalDate(2027, 2, 3)))
        val snapshot = snapshotWithDaysAndMonths(LocalDate(2027, 1, 31), days, listOf(month1, month2))

        assertEquals(listOf(LocalDate(2027, 1, 31)), snapshot.widgetDates())
    }

    @Test
    fun `eventLine uses anniversaryTitle for ANNIVERSARY kind`() {
        val items = listOf(
            com.decoutkhanqindev.hoadang.core.domain.model.UpcomingItem(
                kind = com.decoutkhanqindev.hoadang.core.domain.model.UpcomingKind.ANNIVERSARY,
                date = LocalDate(2026, 12, 16),
                title = "bà nội",
                subtitle = "",
                targetId = "1",
            )
        )
        val day = widgetDay(LocalDate(2026, 12, 8), LunarDate(30, 10, 2026, false), CanChi(Can.BINH, Chi.TIGER))
            .copy(items = items)
        val snapshot = snapshotWithDays(LocalDate(2026, 12, 8), listOf(day))
        val render = snapshot.toWidgetRender(WidgetRender.TYPE_DAY_WIDE, LocalDate(2026, 12, 8))

        assertEquals("còn 8 ngày · Giỗ bà nội", render.day?.eventLine)
    }

    private fun widgetDay(date: LocalDate, lunar: LunarDate, dayCanChi: CanChi): WidgetDay = WidgetDay(
        day = com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay(
            date = date,
            lunar = lunar,
            dayCanChi = dayCanChi,
            monthCanChi = CanChi(Can.CANH, Chi.RAT),
            yearCanChi = CanChi(Can.BINH, Chi.HORSE),
            solarTerm = SolarTerm.DAI_TUYET,
        ),
        goodHours = listOf(Chi.TIGER, Chi.DRAGON),
        items = emptyList(),
        quote = DailyQuote("1", "Test quote", "Source", "daily"),
    )

    private fun snapshotWithDays(today: LocalDate, days: List<WidgetDay>): WidgetSnapshot = WidgetSnapshot(
        today = today,
        days = days,
        months = emptyList(),
        countdown = null,
        settings = WidgetSettings(
            styles = mapOf(WidgetRender.TYPE_DAY_WIDE to WidgetRender.DEFAULT_STYLE),
            wideMode = "hours",
            countdownTarget = "auto",
        ),
    )

    private fun snapshotWithCountdown(today: LocalDate, countdown: WidgetCountdown): WidgetSnapshot {
        val day = widgetDay(today, LunarDate(30, 10, 2026, false), CanChi(Can.BINH, Chi.TIGER))
        return WidgetSnapshot(
            today = today,
            days = listOf(day),
            months = emptyList(),
            countdown = countdown,
            settings = WidgetSettings(
                styles = mapOf(WidgetRender.TYPE_COUNTDOWN to WidgetRender.DEFAULT_STYLE),
                wideMode = "hours",
                countdownTarget = "auto",
            ),
        )
    }

    private fun monthGrid(year: Int, month: Int, dates: List<LocalDate>): MonthGrid {
        val cells = dates.map { date ->
            MonthCell(
                day = com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay(
                    date = date,
                    lunar = LunarDate(date.day, month, year, false),
                    dayCanChi = CanChi(Can.BINH, Chi.TIGER),
                    monthCanChi = CanChi(Can.CANH, Chi.RAT),
                    yearCanChi = CanChi(Can.BINH, Chi.HORSE),
                    solarTerm = SolarTerm.DAI_TUYET,
                ),
                isInMonth = true,
                isToday = false,
                hasAnniversary = false,
                hasOccasion = false,
                isDayOff = false,
            )
        }
        return MonthGrid(year = year, month = month, weeks = 5, cells = cells, lunarMonths = emptyList())
    }

    private fun snapshotWithMonths(today: LocalDate, months: List<MonthGrid>): WidgetSnapshot = WidgetSnapshot(
        today = today,
        days = emptyList(),
        months = months,
        countdown = null,
        settings = WidgetSettings(
            styles = mapOf(WidgetRender.TYPE_MONTH to WidgetRender.DEFAULT_STYLE),
            wideMode = "hours",
            countdownTarget = "auto",
        ),
    )

    private fun snapshotWithDaysAndMonths(today: LocalDate, days: List<WidgetDay>, months: List<MonthGrid>): WidgetSnapshot =
        WidgetSnapshot(
            today = today,
            days = days,
            months = months,
            countdown = null,
            settings = WidgetSettings(
                styles = mapOf(WidgetRender.TYPE_DAY_WIDE to WidgetRender.DEFAULT_STYLE),
                wideMode = "hours",
                countdownTarget = "auto",
            ),
        )

    private fun monthSnapshotWithTwoCells(today: LocalDate, secondDate: LocalDate): WidgetSnapshot {
        val style = WidgetRender.DEFAULT_STYLE
        val cell1 = MonthCell(
            day = com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay(
                date = today,
                lunar = LunarDate(1, 11, 2026, false),
                dayCanChi = CanChi(Can.BINH, Chi.TIGER),
                monthCanChi = CanChi(Can.CANH, Chi.RAT),
                yearCanChi = CanChi(Can.BINH, Chi.GOAT),
                solarTerm = SolarTerm.DAI_TUYET,
            ),
            isInMonth = true,
            isToday = false,
            hasAnniversary = false,
            hasOccasion = false,
            isDayOff = false,
        )
        val cell2 = MonthCell(
            day = com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay(
                date = secondDate,
                lunar = LunarDate(3, 11, 2026, false),
                dayCanChi = CanChi(Can.TAN, Chi.SNAKE),
                monthCanChi = CanChi(Can.CANH, Chi.RAT),
                yearCanChi = CanChi(Can.BINH, Chi.GOAT),
                solarTerm = SolarTerm.DAI_TUYET,
            ),
            isInMonth = true,
            isToday = false,
            hasAnniversary = false,
            hasOccasion = false,
            isDayOff = false,
        )
        return WidgetSnapshot(
            today = today,
            days = emptyList(),
            months = listOf(
                MonthGrid(
                    year = 2026,
                    month = 12,
                    weeks = 5,
                    cells = listOf(cell1, cell2),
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
