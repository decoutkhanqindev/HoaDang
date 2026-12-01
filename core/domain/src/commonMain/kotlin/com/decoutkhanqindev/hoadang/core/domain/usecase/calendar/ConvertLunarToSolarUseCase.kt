package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.LunarConversion
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository

class ConvertLunarToSolarUseCase(
    private val calendarRepository: CalendarRepository,
) {
    suspend operator fun invoke(lunar: LunarDate): Result<LunarConversion> = suspendRunCatching {
        val solar = LunarCalendar.toSolar(lunar)
        if (solar != null) {
            LunarConversion.Found(calendarRepository.day(solar))
        } else if (lunar.isLeapMonth) {
            val leapMonth = LunarCalendar.leapMonthOf(lunar.year)
            if (leapMonth != lunar.month) {
                LunarConversion.LeapMonthNotInYear(leapMonth)
            } else {
                val months = LunarCalendar.lunarYearMonths(lunar.year)
                val monthLength = months.find { it.month == lunar.month && it.isLeapMonth }?.lengthDays ?: 0
                LunarConversion.DateNotExisting(monthLength)
            }
        } else {
            val months = LunarCalendar.lunarYearMonths(lunar.year)
            val monthLength = months.find { it.month == lunar.month && !it.isLeapMonth }?.lengthDays ?: 0
            LunarConversion.DateNotExisting(monthLength)
        }
    }
}
