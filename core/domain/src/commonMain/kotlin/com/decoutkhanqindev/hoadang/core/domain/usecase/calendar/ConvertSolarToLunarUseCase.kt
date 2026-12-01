package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import kotlinx.datetime.LocalDate

class ConvertSolarToLunarUseCase(
    private val calendarRepository: CalendarRepository,
) {
    suspend operator fun invoke(date: LocalDate): Result<CalendarDay> = suspendRunCatching {
        calendarRepository.day(date)
    }
}
