package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.domain.calendar.Almanac
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.content.ContentPackLoader
import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.domain.model.LunarMonthGrid
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus

internal class CalendarRepositoryImpl(private val contentPackLoader: ContentPackLoader) : CalendarRepository, Tag {
    private val mutex = Mutex()
    private val months = LinkedHashMap<Int, List<CalendarDay>>()

    override suspend fun day(date: LocalDate): CalendarDay = month(date.year, date.month.number)[date.day - 1]

    override suspend fun month(year: Int, month: Int): List<CalendarDay> = logOnFailure(Dispatchers.Default) {
        val key = year * 12 + month - 1
        mutex.withLock {
            val days = months.remove(key) ?: LunarCalendar.monthDays(year, month)
            months[key] = days
            if (months.size > MAX_CACHED_MONTHS) months.remove(months.keys.first())
            days
        }
    }

    override suspend fun almanac(date: LocalDate): AlmanacDay {
        val rules = readPack(contentPackLoader, AlmanacRules(version = 0, goodHoursByDayChi = emptyMap())) {
            it.almanac.toDomain()
        }
        return Almanac.evaluate(day(date), rules)
    }

    override suspend fun lunarMonthGrid(date: LocalDate): LunarMonthGrid = logOnFailure(Dispatchers.Default) {
        val month = LunarCalendar.lunarMonthContaining(date)
        val lastDay = month.firstDay.plus(month.lengthDays - 1, DateTimeUnit.DAY)
        val gridStart = month.firstDay.minus(month.firstDay.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
        val gridEnd = lastDay.plus(7 - lastDay.dayOfWeek.isoDayNumber, DateTimeUnit.DAY)
        val days = (0..gridStart.daysUntil(gridEnd))
            .map { offset -> gridStart.plus(offset, DateTimeUnit.DAY) }
            .groupBy { it.year to it.month.number }
            .flatMap { (key, dates) ->
                val monthDays = month(key.first, key.second)
                dates.map { monthDays[it.day - 1] }
            }
        LunarMonthGrid(month, days)
    }

    companion object {
        const val MAX_CACHED_MONTHS = 24
    }
}
