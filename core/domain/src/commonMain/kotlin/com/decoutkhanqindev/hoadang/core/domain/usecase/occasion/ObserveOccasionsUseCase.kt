package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionInstance
import com.decoutkhanqindev.hoadang.core.domain.occurrence.datesBetween
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

class ObserveOccasionsUseCase(
    private val occasionRepository: OccasionRepository,
    private val contentRepository: ContentRepository,
) {
    companion object {
        private const val MONTHS_AHEAD = 12
    }

    operator fun invoke(today: LocalDate): Flow<List<OccasionInstance>> {
        return contentRepository.observeInfo().map {
            val occasions = occasionRepository.occasions()
            val from = LocalDate(today.year, 1, 1)
            val to = today.plus(MONTHS_AHEAD, DateTimeUnit.MONTH)

            val instances = mutableListOf<OccasionInstance>()
            for (occasion in occasions) {
                for (date in occasion.rule.datesBetween(from, to)) {
                    val lunar = when (occasion.rule) {
                        is OccasionDateRule.LunarYearly,
                        is OccasionDateRule.LunarMonthly -> LunarCalendar.toLunar(date)
                        else -> null
                    }
                    val daysLeft = today.daysUntil(date)
                    instances.add(OccasionInstance(
                        occasion = occasion,
                        date = date,
                        lunar = lunar,
                        daysLeft = daysLeft,
                        isPast = date < today
                    ))
                }
            }

            instances.sortedWith(compareBy<OccasionInstance> { it.date }.thenBy { it.occasion.name })
        }
    }
}
