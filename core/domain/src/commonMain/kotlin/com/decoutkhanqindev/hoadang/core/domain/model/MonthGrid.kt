package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarMonth

data class MonthGrid(
    val year: Int,
    val month: Int,
    val weeks: Int,
    val cells: List<MonthCell>,
    val lunarMonths: List<LunarMonth>,
)
