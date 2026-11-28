package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.DayInfo
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import kotlinx.datetime.LocalDate

class GetCalendarDayUseCase(
    private val calendarRepository: CalendarRepository,
    private val contentRepository: ContentRepository,
) {
    suspend operator fun invoke(date: LocalDate): Result<DayInfo> = suspendRunCatching {
        DayInfo(
            calendarRepository.day(date),
            calendarRepository.almanac(date),
            contentRepository.quote(date)
        )
    }
}
