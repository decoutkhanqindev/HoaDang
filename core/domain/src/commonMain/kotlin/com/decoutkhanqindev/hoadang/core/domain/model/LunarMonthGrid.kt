package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarMonth

data class LunarMonthGrid(
    val month: LunarMonth,
    val days: List<CalendarDay>,
)
