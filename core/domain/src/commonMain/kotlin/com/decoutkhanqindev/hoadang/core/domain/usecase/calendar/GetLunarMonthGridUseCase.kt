package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.LunarMonthGrid
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import kotlinx.datetime.LocalDate

class GetLunarMonthGridUseCase(
    private val calendarRepository: CalendarRepository,
) {
    suspend operator fun invoke(date: LocalDate): Result<LunarMonthGrid> = suspendRunCatching {
        calendarRepository.lunarMonthGrid(date)
    }
}
