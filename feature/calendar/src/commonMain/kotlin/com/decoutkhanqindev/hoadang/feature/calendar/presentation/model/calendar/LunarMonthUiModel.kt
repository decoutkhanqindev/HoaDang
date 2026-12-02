package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar

import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarMonth

data class LunarMonthUiModel(
    val shortName: String,
    val monthName: String,
    val yearCanChi: String,
)

fun LunarMonth.toLunarMonthUiModel(): LunarMonthUiModel {
    val name = lunarMonthName(month, isLeapMonth)
    return LunarMonthUiModel(
        shortName = name.removePrefix("tháng "),
        monthName = name,
        yearCanChi = canChiName(LunarCalendar.yearCanChi(year)),
    )
}
