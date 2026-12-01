package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.anniversary.anniversaryDate
import com.decoutkhanqindev.hoadang.core.domain.model.MonthCell
import com.decoutkhanqindev.hoadang.core.domain.model.MonthGrid
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.occurrence.datesBetween
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus

class ObserveMonthGridUseCase(
    private val calendarRepository: CalendarRepository,
    private val deceasedRepository: DeceasedRepository,
    private val occasionRepository: OccasionRepository,
    private val contentRepository: ContentRepository,
) {
    operator fun invoke(year: Int, month: Int, today: LocalDate): Flow<MonthGrid> =
        combine(deceasedRepository.observeAll(), contentRepository.observeInfo()) { deceased, _ -> deceased }
            .map { deceasedList ->
                val first = LocalDate(year, month, 1)
                val last = first.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
                val gridStart = first.minus(first.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
                val gridEnd = last.plus(7 - last.dayOfWeek.isoDayNumber, DateTimeUnit.DAY)
                val occasions = occasionRepository.occasions().filter { it.rule !is OccasionDateRule.LunarMonthly }
                val rules = contentRepository.anniversaryRules()
                val daysOff = contentRepository.holidays(year).filter { it.isDayOff }
                val days = buildMap<LocalDate, CalendarDay> {
                    var monthStart = LocalDate(gridStart.year, gridStart.month, 1)
                    while (monthStart <= gridEnd) {
                        calendarRepository.month(monthStart.year, monthStart.month.number).forEach { put(it.date, it) }
                        monthStart = monthStart.plus(1, DateTimeUnit.MONTH)
                    }
                }

                val cells = (0..gridStart.daysUntil(gridEnd)).map { offset ->
                    val date = gridStart.plus(offset, DateTimeUnit.DAY)
                    val day = days[date] ?: calendarRepository.day(date)
                    val isInMonth = date.year == year && date.month.number == month
                    MonthCell(
                        day = day,
                        isInMonth = isInMonth,
                        isToday = date == today,
                        hasAnniversary = isInMonth && deceasedList.any {
                            day.lunar.year > it.deathDate.year &&
                                anniversaryDate(it.deathDate, day.lunar.year, rules) == date
                        },
                        hasOccasion = isInMonth && occasions.any { it.rule.datesBetween(date, date).isNotEmpty() },
                        isDayOff = isInMonth && daysOff.any { date in it.from..it.to },
                    )
                }
                val lunarMonths = (LunarCalendar.toLunar(first).year..LunarCalendar.toLunar(last).year)
                    .flatMap { LunarCalendar.lunarYearMonths(it) }
                    .filter { it.firstDay <= last && it.firstDay.plus(it.lengthDays - 1, DateTimeUnit.DAY) >= first }

                MonthGrid(year = year, month = month, weeks = cells.size / 7, cells = cells, lunarMonths = lunarMonths)
            }
}
