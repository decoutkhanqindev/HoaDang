package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.calendar.Chi

data class WidgetDay(val day: CalendarDay, val goodHours: List<Chi>, val items: List<UpcomingItem>, val quote: DailyQuote?)
