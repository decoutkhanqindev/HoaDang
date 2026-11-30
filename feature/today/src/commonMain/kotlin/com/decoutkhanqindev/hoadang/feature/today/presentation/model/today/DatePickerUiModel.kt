package com.decoutkhanqindev.hoadang.feature.today.presentation.model.today

import com.decoutkhanqindev.hoadang.core.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.calendar.LunarMonth
import com.decoutkhanqindev.hoadang.core.calendar.canChiName
import com.decoutkhanqindev.hoadang.core.common.dayMonth
import com.decoutkhanqindev.hoadang.core.common.dayMonthName
import com.decoutkhanqindev.hoadang.core.common.lunarDayName
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.common.solarDateWithWeekday
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.model.MonthGrid
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus

enum class DatePickerModeValue { SOLAR, LUNAR }

data class PickerCellUiModel(
    val date: LocalDate,
    val primary: String,
    val secondary: String,
    val isSecondaryAccent: Boolean,
    val isInMonth: Boolean,
    val isSunday: Boolean,
    val isFullMoon: Boolean,
    val isNewMoon: Boolean,
    val hasOccasion: Boolean,
    val hasAnniversary: Boolean,
    val isDayOff: Boolean,
    val weekday: String,
    val solarText: String,
    val lunarText: String,
)

data class PickerLunarMonthUiModel(
    val month: Int,
    val isLeapMonth: Boolean,
    val yearName: String,
)

data class DatePickerUiModel(
    val mode: DatePickerModeValue = DatePickerModeValue.SOLAR,
    val displayYear: Int = 0,
    val displayMonth: Int = 0,
    val isLeapMonth: Boolean = false,
    val lunarYearName: String = "",
    val lunarMonths: List<PickerLunarMonthUiModel> = emptyList(),
    val firstDayText: String = "",
    val lastDayText: String = "",
    val cells: List<PickerCellUiModel> = emptyList(),
    val selected: LocalDate? = null,
    val selectedSolar: String = "",
    val selectedLunar: String = "",
    val selectedLunarYear: String = "",
    val isPreviousEnabled: Boolean = true,
    val isNextEnabled: Boolean = true,
) {
    val selectedIndex: Int get() = cells.indexOfFirst { it.date == selected }
}

fun MonthGrid.toPickerCells(): List<PickerCellUiModel> = cells.map { cell ->
    val lunar = cell.day.lunar
    val isMoonDay = cell.isInMonth && (lunar.day == 1 || lunar.day == 15)
    cell.day.toPickerCell(
        primary = cell.day.date.day.toString(),
        secondary = if (lunar.day == 1) "1/${lunar.month}" else lunar.day.toString(),
        isInMonth = cell.isInMonth,
        isSecondaryAccent = isMoonDay,
        hasOccasion = cell.hasOccasion,
        hasAnniversary = cell.hasAnniversary,
        isDayOff = cell.isDayOff,
    )
}

fun MonthGrid.toPickerLunarMonths(): List<PickerLunarMonthUiModel> = lunarMonths.map {
    PickerLunarMonthUiModel(it.month, it.isLeapMonth, canChiName(LunarCalendar.yearCanChi(it.year)))
}

fun LunarMonth.toPickerCells(): List<PickerCellUiModel> {
    val lastDay = lastDay()
    val gridStart = firstDay.minus(firstDay.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
    val gridEnd = lastDay.plus(7 - lastDay.dayOfWeek.isoDayNumber, DateTimeUnit.DAY)
    return (0..gridStart.daysUntil(gridEnd)).map { offset ->
        val day = LunarCalendar.dayOf(gridStart.plus(offset, DateTimeUnit.DAY))
        val isInMonth = day.date in firstDay..lastDay
        day.toPickerCell(
            primary = day.lunar.day.toString(),
            secondary = if (day.date.day == 1) dayMonth(day.date) else day.date.day.toString(),
            isInMonth = isInMonth,
            isSecondaryAccent = isInMonth && day.date.day == 1,
            hasOccasion = false,
            hasAnniversary = false,
            isDayOff = false,
        )
    }
}

fun LunarMonth.lastDay(): LocalDate = firstDay.plus(lengthDays - 1, DateTimeUnit.DAY)

fun LunarMonth.firstDayText(): String = dayMonth(firstDay)

fun LunarMonth.lastDayText(): String = solarDate(lastDay())

fun DatePickerUiModel.withSelected(date: LocalDate): DatePickerUiModel {
    val day = LunarCalendar.dayOf(date)
    return copy(
        selected = date,
        selectedSolar = solarDateWithWeekday(date),
        selectedLunar = "${lunarDayName(day.lunar.day)} ${lunarMonthName(day.lunar.month, day.lunar.isLeapMonth)}",
        selectedLunarYear = canChiName(day.yearCanChi),
    )
}

private fun CalendarDay.toPickerCell(
    primary: String,
    secondary: String,
    isInMonth: Boolean,
    isSecondaryAccent: Boolean,
    hasOccasion: Boolean,
    hasAnniversary: Boolean,
    isDayOff: Boolean,
) = PickerCellUiModel(
    date = date,
    primary = primary,
    secondary = secondary,
    isSecondaryAccent = isSecondaryAccent,
    isInMonth = isInMonth,
    isSunday = date.dayOfWeek == DayOfWeek.SUNDAY,
    isFullMoon = isInMonth && lunar.day == 15,
    isNewMoon = isInMonth && lunar.day == 1,
    hasOccasion = hasOccasion,
    hasAnniversary = hasAnniversary,
    isDayOff = isDayOff,
    weekday = weekdayName(date),
    solarText = dayMonthName(date),
    lunarText = "${lunarDayName(lunar.day)} ${lunarMonthName(lunar.month, lunar.isLeapMonth)}",
)
