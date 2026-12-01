package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.lunarDayName
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.domain.anniversary.anniversaryDate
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
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

class ObserveDayItemsUseCase(
    private val deceasedRepository: DeceasedRepository,
    private val personalEventRepository: PersonalEventRepository,
    private val occasionRepository: OccasionRepository,
    private val contentRepository: ContentRepository,
) {
    operator fun invoke(date: LocalDate, includeMoonDays: Boolean = false): Flow<List<UpcomingItem>> {
        return combine(
            deceasedRepository.observeAll(),
            personalEventRepository.observeAll()
        ) { deceasedList, eventList ->
            Pair(deceasedList, eventList)
        }.map { (deceasedList, eventList) ->
            val occasions = occasionRepository.occasions()
            val rules = contentRepository.anniversaryRules()
            val items = mutableListOf<UpcomingItem>()

            val lunarYear = LunarCalendar.toLunar(date).year

            for (deceased in deceasedList) {
                if (lunarYear > deceased.deathDate.year) {
                    val annivDate = anniversaryDate(deceased.deathDate, lunarYear, rules)
                    if (annivDate == date) {
                        val nextLunar = LunarCalendar.toLunar(date)
                        items.add(UpcomingItem(
                            kind = UpcomingKind.ANNIVERSARY,
                            date = date,
                            title = deceased.fullName,
                            subtitle = lunarDateText(nextLunar.day, nextLunar.month, nextLunar.isLeapMonth),
                            targetId = deceased.id.toString()
                        ))
                    }
                }
            }

            for (event in eventList) {
                val dates = event.datesBetween(date, date)
                if (dates.isNotEmpty()) {
                    val lunar = LunarCalendar.toLunar(date)
                    items.add(UpcomingItem(
                        kind = UpcomingKind.EVENT,
                        date = date,
                        title = event.title,
                        subtitle = lunarDateText(lunar.day, lunar.month, lunar.isLeapMonth),
                        targetId = event.id.toString()
                    ))
                }
            }

            for (occasion in occasions) {
                if (occasion.rule is OccasionDateRule.LunarMonthly) continue
                val dates = occasion.rule.datesBetween(date, date)
                if (dates.isNotEmpty()) {
                    val lunar = LunarCalendar.toLunar(date)
                    items.add(UpcomingItem(
                        kind = UpcomingKind.OCCASION,
                        date = date,
                        title = occasion.name,
                        subtitle = lunarDateText(lunar.day, lunar.month, lunar.isLeapMonth),
                        targetId = occasion.id
                    ))
                }
            }

            val lunar = LunarCalendar.toLunar(date)
            val moonKind = when (lunar.day) {
                1 -> UpcomingKind.MUNG1
                15 -> UpcomingKind.RAM
                else -> null
            }
            if (includeMoonDays && moonKind != null && items.none { it.kind == UpcomingKind.OCCASION }) {
                items.add(UpcomingItem(
                    kind = moonKind,
                    date = date,
                    title = "${lunarDayName(lunar.day)} ${lunarMonthName(lunar.month, lunar.isLeapMonth)}",
                    subtitle = "",
                    targetId = occasions.moonDayPrayerId(lunar.day)
                ))
            }

            items.sortedBy { it.kind.sameDayOrder }
        }
    }
}
