package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.lunarDayName
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.domain.anniversary.nextAnniversary
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingItem
import com.decoutkhanqindev.hoadang.core.domain.model.UpcomingKind
import com.decoutkhanqindev.hoadang.core.domain.occurrence.datesBetween
import com.decoutkhanqindev.hoadang.core.domain.occurrence.moonDayPrayerId
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class ObserveUpcomingUseCase(
    private val deceasedRepository: DeceasedRepository,
    private val personalEventRepository: PersonalEventRepository,
    private val occasionRepository: OccasionRepository,
    private val contentRepository: ContentRepository,
) {
    operator fun invoke(
        today: LocalDate,
        limit: Int,
        kinds: Set<UpcomingKind> = UpcomingKind.entries.toSet(),
    ): Flow<List<UpcomingItem>> =
        combine(deceasedRepository.observeAll(), personalEventRepository.observeAll()) { deceasedList, events ->
            val occasions = occasionRepository.occasions()
            val rules = contentRepository.anniversaryRules()
            val occasionEnd = today.plus(OCCASION_WINDOW_DAYS, DateTimeUnit.DAY)
            val eventEnd = today.plus(EVENT_WINDOW_DAYS, DateTimeUnit.DAY)

            val occasionItems = occasions
                .filter { it.rule !is OccasionDateRule.LunarMonthly }
                .flatMap { occasion ->
                    occasion.rule.datesBetween(today, occasionEnd).map { date ->
                        UpcomingItem(
                            kind = UpcomingKind.OCCASION,
                            date = date,
                            title = occasion.name,
                            subtitle = subtitleOf(LunarCalendar.toLunar(date)),
                            targetId = occasion.id,
                        )
                    }
                }
            val occasionDates = if (UpcomingKind.OCCASION in kinds) occasionItems.map { it.date }.toSet() else emptySet()

            val moonItems = (0..OCCASION_WINDOW_DAYS).mapNotNull { offset ->
                val date = today.plus(offset, DateTimeUnit.DAY)
                val lunar = LunarCalendar.toLunar(date)
                val kind = when (lunar.day) {
                    1 -> UpcomingKind.MUNG1
                    15 -> UpcomingKind.RAM
                    else -> null
                }
                if (kind == null || date in occasionDates) {
                    null
                } else {
                    UpcomingItem(
                        kind = kind,
                        date = date,
                        title = "${lunarDayName(lunar.day)} ${lunarMonthName(lunar.month, lunar.isLeapMonth)}",
                        subtitle = "",
                        targetId = occasions.moonDayPrayerId(lunar.day),
                    )
                }
            }

            val anniversaryItems = deceasedList
                .mapNotNull { nextAnniversary(it, today, rules) }
                .filter { it.daysLeft in 0..ANNIVERSARY_WINDOW_DAYS }
                .map {
                    UpcomingItem(
                        kind = UpcomingKind.ANNIVERSARY,
                        date = it.nextDate,
                        title = it.deceased.fullName,
                        subtitle = subtitleOf(it.nextLunar),
                        targetId = it.deceased.id.toString(),
                    )
                }

            val eventItems = events.mapNotNull { event ->
                event.datesBetween(today, eventEnd).firstOrNull()?.let { date ->
                    UpcomingItem(
                        kind = UpcomingKind.EVENT,
                        date = date,
                        title = event.title,
                        subtitle = subtitleOf(LunarCalendar.toLunar(date)),
                        targetId = event.id.toString(),
                    )
                }
            }

            (occasionItems + moonItems + anniversaryItems + eventItems)
                .filter { it.kind in kinds }
                .sortedWith(compareBy({ it.date }, { it.kind.sameDayOrder }))
                .take(limit)
        }

    private fun subtitleOf(lunar: LunarDate): String = lunarDateText(lunar.day, lunar.month, lunar.isLeapMonth)

    companion object {
        private const val OCCASION_WINDOW_DAYS = 14
        private const val ANNIVERSARY_WINDOW_DAYS = 30
        private const val EVENT_WINDOW_DAYS = 30
    }
}
