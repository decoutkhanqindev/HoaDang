package com.decoutkhanqindev.hoadang.core.domain.repository

import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.model.LunarMonthGrid
import kotlinx.datetime.LocalDate

interface CalendarRepository {
    suspend fun day(date: LocalDate): CalendarDay

    suspend fun month(year: Int, month: Int): List<CalendarDay>

    suspend fun almanac(date: LocalDate): AlmanacDay

    suspend fun lunarMonthGrid(date: LocalDate): LunarMonthGrid
}
