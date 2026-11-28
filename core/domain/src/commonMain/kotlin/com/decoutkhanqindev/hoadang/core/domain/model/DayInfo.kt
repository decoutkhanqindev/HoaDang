package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.calendar.CalendarDay

data class DayInfo(val day: CalendarDay, val almanac: AlmanacDay, val quote: DailyQuote?)
