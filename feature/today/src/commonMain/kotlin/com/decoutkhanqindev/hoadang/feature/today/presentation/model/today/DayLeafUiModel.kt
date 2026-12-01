package com.decoutkhanqindev.hoadang.feature.today.presentation.model.today

import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import com.decoutkhanqindev.hoadang.core.domain.calendar.lunarFull
import com.decoutkhanqindev.hoadang.core.domain.calendar.solarTermName
import com.decoutkhanqindev.hoadang.core.common.dayMonthName
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.lunarDayMonth
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.monthYearTitle
import com.decoutkhanqindev.hoadang.core.common.solarDateWithWeekday
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.model.DayInfo
import com.decoutkhanqindev.hoadang.feature.today.resources.Res
import com.decoutkhanqindev.hoadang.feature.today.resources.today_seal_lunar
import com.decoutkhanqindev.hoadang.feature.today.resources.today_seal_mung1
import com.decoutkhanqindev.hoadang.feature.today.resources.today_seal_ram
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import org.jetbrains.compose.resources.StringResource

data class DayLeafUiModel(
    val date: LocalDate,
    val weekday: String,
    val monthYear: String,
    val dayMonth: String,
    val shareDate: String,
    val lunarShort: String,
    val lunarText: String,
    val solarDay: String,
    val sealLabel: StringResource,
    val lunarDay: String,
    val lunarMonth: String,
    val lunarYear: String,
    val lunarFull: String,
    val dayCanChi: String,
    val monthCanChi: String,
    val solarTerm: String,
    val goodHourIndexes: Set<Int>?,
    val currentHourIndex: Int?,
)

fun DayInfo.toDayLeafUiModel(currentHour: Chi?): DayLeafUiModel {
    val lunar = day.lunar
    return DayLeafUiModel(
        date = day.date,
        weekday = weekdayName(day.date),
        monthYear = monthYearTitle(day.date.year, day.date.month.number),
        dayMonth = dayMonthName(day.date),
        shareDate = solarDateWithWeekday(day.date),
        lunarShort = lunarDayMonth(lunar.day, lunar.month, lunar.isLeapMonth),
        lunarText = lunarDateText(lunar.day, lunar.month, lunar.isLeapMonth),
        solarDay = day.date.day.toString(),
        sealLabel = when (lunar.day) {
            1 -> Res.string.today_seal_mung1
            15 -> Res.string.today_seal_ram
            else -> Res.string.today_seal_lunar
        },
        lunarDay = lunar.day.toString(),
        lunarMonth = lunarMonthName(lunar.month, lunar.isLeapMonth),
        lunarYear = canChiName(day.yearCanChi),
        lunarFull = lunarFull(lunar, day.yearCanChi),
        dayCanChi = canChiName(day.dayCanChi),
        monthCanChi = canChiName(day.monthCanChi),
        solarTerm = solarTermName(day.solarTerm),
        goodHourIndexes = almanac.goodHours.takeIf { it.isNotEmpty() }?.mapTo(mutableSetOf()) { it.ordinal },
        currentHourIndex = currentHour?.ordinal,
    )
}

fun dayLeafSharedKey(date: LocalDate): String = "day_leaf_$date"
