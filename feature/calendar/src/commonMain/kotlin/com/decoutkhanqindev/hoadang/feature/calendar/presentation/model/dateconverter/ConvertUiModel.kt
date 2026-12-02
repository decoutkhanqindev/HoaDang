package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.dateconverter

import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.lunarDayName
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import kotlinx.datetime.LocalDate

enum class ConvertDirectionValue(val id: String) {
    SOLAR_TO_LUNAR("solar"),
    LUNAR_TO_SOLAR("lunar"),
}

data class LunarInputUiModel(
    val day: Int = 1,
    val month: Int = 1,
    val year: Int = 2000,
    val yearCanChi: String = "",
    val isLeapMonth: Boolean = false,
    val yearLeapMonth: Int? = null,
) {
    val canToggleLeapMonth: Boolean get() = yearLeapMonth == month
}

data class ConvertResultUiModel(
    val solar: LocalDate,
    val weekdayName: String,
    val lunarDay: Int,
    val lunarMonth: Int,
    val lunarYear: Int,
    val isLeapMonth: Boolean,
    val lunarDateText: String,
    val lunarDayName: String,
    val lunarMonthName: String,
    val yearCanChi: String,
    val dayCanChi: String,
    val monthCanChi: String,
)

sealed interface ConvertErrorUiModel {
    data class DateNotExisting(
        val monthName: String,
        val yearCanChi: String,
        val monthLength: Int,
        val isLastMonthOfYear: Boolean,
        val lastDaySolar: LocalDate?,
        val lastDayWeekdayName: String,
    ) : ConvertErrorUiModel

    data class LeapMonthNotInYear(val month: Int, val yearCanChi: String) : ConvertErrorUiModel
}

fun CalendarDay.toConvertResultUiModel(): ConvertResultUiModel = ConvertResultUiModel(
    solar = date,
    weekdayName = weekdayName(date),
    lunarDay = lunar.day,
    lunarMonth = lunar.month,
    lunarYear = lunar.year,
    isLeapMonth = lunar.isLeapMonth,
    lunarDateText = lunarDateText(lunar.day, lunar.month, lunar.isLeapMonth),
    lunarDayName = lunarDayName(lunar.day),
    lunarMonthName = lunarMonthName(lunar.month, lunar.isLeapMonth),
    yearCanChi = canChiName(yearCanChi),
    dayCanChi = canChiName(dayCanChi),
    monthCanChi = canChiName(monthCanChi),
)
