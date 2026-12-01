package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay

sealed interface LunarConversion {
    data class Found(val day: CalendarDay) : LunarConversion

    data class DateNotExisting(val monthLength: Int) : LunarConversion

    data class LeapMonthNotInYear(val leapMonth: Int?) : LunarConversion
}
