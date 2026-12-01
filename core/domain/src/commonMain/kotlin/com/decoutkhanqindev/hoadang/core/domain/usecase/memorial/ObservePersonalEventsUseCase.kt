package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEventInstance
import com.decoutkhanqindev.hoadang.core.domain.occurrence.nextDate
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

class ObservePersonalEventsUseCase(
    private val personalEventRepository: PersonalEventRepository,
) {
    operator fun invoke(today: LocalDate): Flow<List<PersonalEventInstance>> {
        return personalEventRepository.observeAll().map { eventList ->
            val instances = eventList.map { event ->
                val nextDate = event.nextDate(today)
                val nextLunar = LunarCalendar.toLunar(nextDate)
                val daysLeft = today.daysUntil(nextDate)
                val isPast = !event.isYearly && nextDate < today
                PersonalEventInstance(event, nextDate, nextLunar, daysLeft, isPast)
            }

            val (past, upcoming) = instances.partition { it.isPast }
            upcoming.sortedBy { it.nextDate } + past.sortedByDescending { it.nextDate }
        }
    }
}
