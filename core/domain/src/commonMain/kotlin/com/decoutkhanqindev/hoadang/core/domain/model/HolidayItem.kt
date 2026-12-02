package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import kotlinx.datetime.LocalDate

data class HolidayItem(
    val date: LocalDate,
    val lunar: LunarDate,
    val title: String,
    val occasionId: String?,
    val rule: OccasionDateRule?,
    val isDayOff: Boolean,
    val dayOffCount: Int?,
    val daysLeft: Int,
    val isPast: Boolean,
)
