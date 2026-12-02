package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

import com.decoutkhanqindev.hoadang.core.common.dayMonthName
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.model.MonthCell
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

data class DayCellUiModel(
    val date: LocalDate,
    val solarDay: String,
    val lunarLabel: String,
    val isInMonth: Boolean,
    val isSunday: Boolean,
    val isToday: Boolean,
    val isSelected: Boolean,
    val moonMark: MoonMarkValue,
    val hasOccasion: Boolean,
    val hasAnniversary: Boolean,
    val isDayOff: Boolean,
    val weekdayName: String,
    val dayMonthName: String,
    val lunarDateText: String,
)

fun MonthCell.toDayCellUiModel(selectedDate: LocalDate?): DayCellUiModel {
    val lunar = day.lunar
    return DayCellUiModel(
        date = day.date,
        solarDay = day.date.day.toString(),
        lunarLabel = if (lunar.day == 1) "1/${lunar.month}" else lunar.day.toString(),
        isInMonth = isInMonth,
        isSunday = day.date.dayOfWeek == DayOfWeek.SUNDAY,
        isToday = isToday,
        isSelected = day.date == selectedDate,
        moonMark = when {
            !isInMonth -> MoonMarkValue.NONE
            lunar.day == 1 -> MoonMarkValue.NEW_MOON
            lunar.day == 15 -> MoonMarkValue.FULL_MOON
            else -> MoonMarkValue.NONE
        },
        hasOccasion = isInMonth && hasOccasion,
        hasAnniversary = isInMonth && hasAnniversary,
        isDayOff = isInMonth && isDayOff,
        weekdayName = weekdayName(day.date),
        dayMonthName = dayMonthName(day.date),
        lunarDateText = lunarDateText(lunar.day, lunar.month, lunar.isLeapMonth),
    )
}
