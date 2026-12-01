package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import kotlinx.datetime.LocalDate

data class PersonalEventInstance(
    val event: PersonalEvent,
    val nextDate: LocalDate,
    val nextLunar: LunarDate,
    val daysLeft: Int,
    val isPast: Boolean,
)
