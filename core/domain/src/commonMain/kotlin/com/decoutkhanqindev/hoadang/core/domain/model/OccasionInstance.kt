package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import kotlinx.datetime.LocalDate

data class OccasionInstance(
    val occasion: Occasion,
    val date: LocalDate,
    val lunar: LunarDate?,
    val daysLeft: Int,
    val isPast: Boolean,
)
