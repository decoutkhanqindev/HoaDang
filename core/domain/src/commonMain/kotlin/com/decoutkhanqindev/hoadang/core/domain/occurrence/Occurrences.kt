package com.decoutkhanqindev.hoadang.core.domain.occurrence

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

fun OccasionDateRule.datesBetween(from: LocalDate, to: LocalDate): List<LocalDate> {
    require(from <= to) { "from must be <= to" }
    return when (this) {
        is OccasionDateRule.LunarYearly -> {
            val fromLunarYear = LunarCalendar.toLunar(from).year
            val toLunarYear = LunarCalendar.toLunar(to).year
            (fromLunarYear..toLunarYear).mapNotNull { y ->
                LunarCalendar.toSolar(LunarDate(day, month, y, false))
                    ?: if (day == 30) LunarCalendar.toSolar(LunarDate(29, month, y, false)) else null
            }.filter { it in from..to }
        }
        is OccasionDateRule.LunarMonthly -> {
            val fromLunarYear = LunarCalendar.toLunar(from).year
            val toLunarYear = LunarCalendar.toLunar(to).year
            (fromLunarYear..toLunarYear).flatMap { y ->
                LunarCalendar.lunarYearMonths(y).map { lunarMonth ->
                    val actualDay = minOf(day, lunarMonth.lengthDays)
                    lunarMonth.firstDay.plus(actualDay - 1, DateTimeUnit.DAY)
                }
            }.filter { it in from..to }.distinct().sorted()
        }
        is OccasionDateRule.SolarTermDay -> {
            (from.year..to.year).flatMap { y ->
                LunarCalendar.solarTermStarts(y)
                    .filter { (term, _) -> term == this.term }
                    .map { (_, date) -> date }
            }.filter { it in from..to }.sorted()
        }
        is OccasionDateRule.SolarYearly -> {
            (from.year..to.year).mapNotNull { y ->
                try {
                    LocalDate(y, month, day)
                } catch (e: IllegalArgumentException) {
                    null
                }
            }.filter { it in from..to }
        }
    }
}

fun PersonalEvent.datesBetween(from: LocalDate, to: LocalDate): List<LocalDate> {
    require(from <= to) { "from must be <= to" }
    return when (val d = this.date) {
        is EventDate.Solar -> {
            if (this.isYearly) {
                (from.year..to.year).mapNotNull { y ->
                    try {
                        LocalDate(y, d.date.month, d.date.day)
                    } catch (e: IllegalArgumentException) {
                        if (d.date.month == kotlinx.datetime.Month.FEBRUARY && d.date.day == 29) {
                            LocalDate(y, 2, 28)
                        } else null
                    }
                }.filter { it in from..to }
            } else {
                listOfNotNull(d.date.takeIf { it in from..to })
            }
        }
        is EventDate.Lunar -> {
            if (this.isYearly) {
                val fromLunarYear = LunarCalendar.toLunar(from).year
                val toLunarYear = LunarCalendar.toLunar(to).year
                (fromLunarYear..toLunarYear).mapNotNull { y ->
                    LunarCalendar.toSolar(LunarDate(d.date.day, d.date.month, y, false))
                        ?: if (d.date.day == 30) LunarCalendar.toSolar(LunarDate(29, d.date.month, y, false)) else null
                }.filter { it in from..to }
            } else {
                listOfNotNull(LunarCalendar.toSolar(d.date)?.takeIf { it in from..to })
            }
        }
    }
}

fun List<Occasion>.moonDayPrayerId(lunarDay: Int): String? =
    firstOrNull { (it.rule as? OccasionDateRule.LunarMonthly)?.day == lunarDay }?.prayerIds?.firstOrNull()

fun PersonalEvent.nextDate(today: LocalDate): LocalDate {
    return if (this.isYearly) {
        this.datesBetween(today, today.plus(800, DateTimeUnit.DAY)).firstOrNull()
            ?: error("No next date found within 800 days")
    } else {
        when (val d = this.date) {
            is EventDate.Solar -> d.date
            is EventDate.Lunar -> LunarCalendar.toSolar(d.date) ?: error("Lunar date does not exist")
        }
    }
}
