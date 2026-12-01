package com.decoutkhanqindev.hoadang.core.domain.calendar

object Almanac {
    fun evaluate(day: CalendarDay, rules: AlmanacRules): AlmanacDay =
        AlmanacDay(goodHours = rules.goodHoursByDayChi[day.dayCanChi.chi].orEmpty())
}
