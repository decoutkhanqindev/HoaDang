package com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail

import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import com.decoutkhanqindev.hoadang.core.domain.calendar.chiHourRange
import com.decoutkhanqindev.hoadang.core.domain.calendar.chiName
import com.decoutkhanqindev.hoadang.core.domain.calendar.lunarFull
import com.decoutkhanqindev.hoadang.core.domain.calendar.solarTermName
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.model.DayInfo
import kotlinx.datetime.number

data class DayDetailHeaderUiModel(
    val weekday: String,
    val isToday: Boolean,
    val day: Int,
    val month: Int,
    val year: Int,
    val lunarFull: String,
    val dayCanChi: String,
    val monthCanChi: String,
    val yearCanChi: String,
    val solarTerm: String,
    val deityName: String?,
    val isAuspiciousDay: Boolean,
    val officerName: String?,
)

data class HourUiModel(
    val index: Int,
    val name: String,
    val range: String,
)

data class CurrentHourUiModel(
    val index: Int,
    val name: String,
    val range: String,
    val period: DayPeriodValue,
)

data class PrayerShortcutUiModel(
    val prayerId: String,
    val isFullMoon: Boolean,
)

enum class DayPeriodValue { MORNING, NOON, AFTERNOON, EVENING, NIGHT }

fun DayInfo.toDayDetailHeader(isToday: Boolean): DayDetailHeaderUiModel = DayDetailHeaderUiModel(
    weekday = weekdayName(day.date),
    isToday = isToday,
    day = day.date.day,
    month = day.date.month.number,
    year = day.date.year,
    lunarFull = lunarFull(day.lunar, day.yearCanChi),
    dayCanChi = canChiName(day.dayCanChi),
    monthCanChi = canChiName(day.monthCanChi),
    yearCanChi = canChiName(day.yearCanChi),
    solarTerm = solarTermName(day.solarTerm),
    deityName = almanac.deity?.name,
    isAuspiciousDay = almanac.deity?.isAuspicious == true,
    officerName = almanac.officer?.name,
)

fun AlmanacDay.toHourUiModels(): List<HourUiModel> =
    goodHours.sortedBy { it.ordinal }.map { HourUiModel(index = it.ordinal, name = chiName(it), range = chiHourRange(it)) }

fun AlmanacDay.goodStarNames(): List<String> = listOfNotNull(mansion?.takeIf { it.isGood }?.name)

fun AlmanacDay.badStarNames(): List<String> = listOfNotNull(mansion?.takeUnless { it.isGood }?.name)

fun AlmanacDay.clashingAgeNames(): List<String> = clashingAges.map(::canChiName)

fun Chi.toCurrentHourUiModel(): CurrentHourUiModel {
    val startHour = (ordinal * 2 + 23) % 24
    val period = when (startHour) {
        in 5..9 -> DayPeriodValue.MORNING
        11 -> DayPeriodValue.NOON
        in 13..17 -> DayPeriodValue.AFTERNOON
        in 19..21 -> DayPeriodValue.EVENING
        else -> DayPeriodValue.NIGHT
    }
    return CurrentHourUiModel(index = ordinal, name = chiName(this), range = chiHourRange(this), period = period)
}
