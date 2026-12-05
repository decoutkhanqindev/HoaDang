package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer

import com.decoutkhanqindev.hoadang.core.common.lunarDayName
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import kotlinx.datetime.LocalDate

data class PrayerDateUiModel(
    val solar: String,
    val lunarDay: String,
    val lunarYear: String,
)

fun LocalDate.toPrayerDateUiModel(): PrayerDateUiModel {
    val day = LunarCalendar.dayOf(this)
    return PrayerDateUiModel(
        solar = solarDate(this),
        lunarDay = "${lunarDayName(day.lunar.day)} ${lunarMonthName(day.lunar.month, day.lunar.isLeapMonth)}",
        lunarYear = canChiName(day.yearCanChi),
    )
}
