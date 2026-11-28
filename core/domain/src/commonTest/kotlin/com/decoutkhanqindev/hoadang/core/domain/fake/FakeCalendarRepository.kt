package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.calendar.Almanac
import com.decoutkhanqindev.hoadang.core.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import kotlinx.datetime.LocalDate

class FakeCalendarRepository(
    private val almanacRules: AlmanacRules = AlmanacRules(0, emptyMap())
) : CalendarRepository {
    override suspend fun day(date: LocalDate): CalendarDay = LunarCalendar.dayOf(date)

    override suspend fun month(year: Int, month: Int): List<CalendarDay> = LunarCalendar.monthDays(year, month)

    override suspend fun almanac(date: LocalDate): AlmanacDay {
        val day = LunarCalendar.dayOf(date)
        return Almanac.evaluate(day, almanacRules)
    }
}
