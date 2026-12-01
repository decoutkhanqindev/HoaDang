package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay

data class MonthCell(
    val day: CalendarDay,
    val isInMonth: Boolean,
    val isToday: Boolean,
    val hasAnniversary: Boolean,
    val hasOccasion: Boolean,
    val isDayOff: Boolean,
)
