package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import kotlinx.datetime.LocalDate

data class Anniversary(
    val deceased: Deceased,
    val nextDate: LocalDate,
    val nextLunar: LunarDate,
    val kind: AnniversaryKind,
    val yearNumber: Int,
    val daysLeft: Int,
)
