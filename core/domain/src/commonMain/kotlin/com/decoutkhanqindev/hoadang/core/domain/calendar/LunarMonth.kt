package com.decoutkhanqindev.hoadang.core.domain.calendar

import kotlinx.datetime.LocalDate

data class LunarMonth(
    val month: Int,
    val year: Int,
    val isLeapMonth: Boolean,
    val firstDay: LocalDate,
    val lengthDays: Int,
)
