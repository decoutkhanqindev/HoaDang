package com.decoutkhanqindev.hoadang.core.domain.calendar

import kotlinx.datetime.LocalDate

data class CalendarDay(
    val date: LocalDate,
    val lunar: LunarDate,
    val dayCanChi: CanChi,
    val monthCanChi: CanChi,
    val yearCanChi: CanChi,
    val solarTerm: SolarTerm,
)
