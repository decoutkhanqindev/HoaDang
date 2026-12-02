package com.decoutkhanqindev.hoadang.core.domain.usecase.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.HolidayItem
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.occurrence.datesBetween
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus

class GetHolidaysUseCase(
    private val occasionRepository: OccasionRepository,
    private val contentRepository: ContentRepository,
) {
    suspend operator fun invoke(today: LocalDate, months: Int = DEFAULT_MONTHS): Result<List<HolidayItem>> =
        suspendRunCatching {
            val from = LocalDate(today.year, 1, 1)
            val lastMonth = today.plus(months, DateTimeUnit.MONTH)
            val to = LocalDate(lastMonth.year, lastMonth.month, 1)
                .plus(1, DateTimeUnit.MONTH)
                .minus(1, DateTimeUnit.DAY)
            val holidays = (from.year..to.year).flatMap { contentRepository.holidays(it) }
            val mergedHolidays = mutableSetOf<Holiday>()

            val occasionItems = occasionRepository.occasions()
                .filter { it.rule !is OccasionDateRule.LunarMonthly }
                .flatMap { occasion ->
                    occasion.rule.datesBetween(from, to).map { date ->
                        val dayOff = holidays.firstOrNull { it.isDayOff && date in it.from..it.to }
                        if (dayOff != null) mergedHolidays += dayOff
                        holidayItem(today, date, occasion.name, occasion.id, occasion.rule, dayOff)
                    }
                }
            val holidayItems = holidays
                .filter { it.from in from..to && it !in mergedHolidays }
                .map { holidayItem(today, it.from, it.name, null, null, it.takeIf { holiday -> holiday.isDayOff }) }

            (occasionItems + holidayItems).sortedWith(compareBy({ it.date }, { it.title }))
        }

    private fun holidayItem(
        today: LocalDate,
        date: LocalDate,
        title: String,
        occasionId: String?,
        rule: OccasionDateRule?,
        dayOff: Holiday?,
    ) =
        HolidayItem(
            date = date,
            lunar = LunarCalendar.toLunar(date),
            title = title,
            occasionId = occasionId,
            rule = rule,
            isDayOff = dayOff != null,
            dayOffCount = dayOff?.let { it.from.daysUntil(it.to) + 1 },
            daysLeft = today.daysUntil(date),
            isPast = date < today,
        )

    companion object {
        private const val DEFAULT_MONTHS = 12
    }
}
