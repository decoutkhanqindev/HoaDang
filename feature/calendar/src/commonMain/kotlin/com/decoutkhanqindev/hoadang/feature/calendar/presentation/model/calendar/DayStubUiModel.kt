package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

data class DayStubUiModel(
    val date: LocalDate,
    val weekdayName: String,
    val day: Int,
    val month: Int,
    val lunarDateText: String,
    val dayCanChi: String,
    val subtitle: StubSubtitleUiModel,
)

fun CalendarDay.toDayStubUiModel(subtitle: StubSubtitleUiModel): DayStubUiModel = DayStubUiModel(
    date = date,
    weekdayName = weekdayName(date),
    day = date.day,
    month = date.month.number,
    lunarDateText = lunarDateText(lunar.day, lunar.month, lunar.isLeapMonth),
    dayCanChi = canChiName(dayCanChi),
    subtitle = subtitle,
)
