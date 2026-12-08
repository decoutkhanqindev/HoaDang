package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding

import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import com.decoutkhanqindev.hoadang.core.domain.model.DayInfo
import kotlinx.datetime.number

data class MiniLeafUiModel(
    val weekday: String,
    val monthYear: String,
    val solarDay: String,
    val lunarDate: String,
    val lunarYear: String,
)

fun DayInfo.toMiniLeafUiModel(): MiniLeafUiModel = MiniLeafUiModel(
    weekday = weekdayName(day.date).uppercase(),
    monthYear = "${day.date.month.number} · ${day.date.year}",
    solarDay = day.date.day.toString(),
    lunarDate = lunarDateText(day.lunar.day, day.lunar.month, day.lunar.isLeapMonth),
    lunarYear = canChiName(day.yearCanChi),
)
