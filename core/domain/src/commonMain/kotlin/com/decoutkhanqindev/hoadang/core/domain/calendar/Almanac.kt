package com.decoutkhanqindev.hoadang.core.domain.calendar

import kotlinx.datetime.daysUntil

object Almanac {
    private const val CHI_COUNT = 12
    private const val MANSION_COUNT = 28
    private const val SOLAR_TERM_COUNT = 24
    private const val CLASH_OFFSET = 6

    fun evaluate(day: CalendarDay, rules: AlmanacRules): AlmanacDay = AlmanacDay(
        goodHours = rules.goodHoursByDayChi[day.dayCanChi.chi].orEmpty(),
        deity = deityOf(day, rules),
        officer = officerOf(day, rules),
        mansion = mansionOf(day, rules),
        clashingAges = clashingAgesOf(day, rules),
    )

    private fun deityOf(day: CalendarDay, rules: AlmanacRules): DayDeity? {
        if (rules.deities.size != CHI_COUNT) return null
        val firstDayChi = rules.firstDeityDayChiByMonthChi[day.monthCanChi.chi] ?: return null
        return rules.deities[(day.dayCanChi.chi.ordinal - firstDayChi.ordinal).mod(CHI_COUNT)]
    }

    private fun officerOf(day: CalendarDay, rules: AlmanacRules): DayOfficer? {
        if (rules.officers.size != CHI_COUNT) return null
        val solarMonthChi = (Chi.TIGER.ordinal + (day.solarTerm.ordinal - SolarTerm.LAP_XUAN.ordinal).mod(SOLAR_TERM_COUNT) / 2) % CHI_COUNT
        return rules.officers[(day.dayCanChi.chi.ordinal - solarMonthChi).mod(CHI_COUNT)]
    }

    private fun mansionOf(day: CalendarDay, rules: AlmanacRules): LunarMansion? {
        val startDate = rules.mansionStartDate ?: return null
        if (rules.mansions.size != MANSION_COUNT) return null
        return rules.mansions[startDate.daysUntil(day.date).mod(MANSION_COUNT)]
    }

    private fun clashingAgesOf(day: CalendarDay, rules: AlmanacRules): List<CanChi> {
        val clashChi = Chi.entries[(day.dayCanChi.chi.ordinal + CLASH_OFFSET) % CHI_COUNT]
        return rules.clashingCansByDayCan[day.dayCanChi.can].orEmpty().map { CanChi(it, clashChi) }
    }
}
