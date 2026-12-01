package com.decoutkhanqindev.hoadang.core.domain.calendar

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

object LunarCalendar {
    private const val TIME_ZONE_HOURS = 7.0
    private const val JULIAN_DAY_AT_EPOCH = 2440588L
    private const val SYNODIC_MONTH_DAYS = 29.530588853
    private const val NEW_MOON_ZERO_JULIAN_DAY = 2415021.076998695
    private const val DEGREE = PI / 180

    fun toLunar(date: LocalDate): LunarDate {
        val dayNumber = julianDay(date)
        val monthStart = monthStartOf(dayNumber)
        return solsticeYearContaining(monthStart, date.year).lunarDate(monthStart, dayNumber - monthStart + 1)
    }

    fun toSolar(lunar: LunarDate): LocalDate? {
        val month = solsticeYearOf(if (lunar.month >= 11) lunar.year + 1 else lunar.year).months().firstOrNull {
            it.year == lunar.year && it.month == lunar.month && it.isLeapMonth == lunar.isLeapMonth
        } ?: return null
        return if (lunar.day in 1..month.lengthDays) month.firstDay.plus(lunar.day - 1, DateTimeUnit.DAY) else null
    }

    fun lunarYearMonths(lunarYear: Int): List<LunarMonth> {
        val solsticeYear = solsticeYearOf(lunarYear)
        return (solsticeYear.months() + solsticeYear.next().months()).filter { it.year == lunarYear }
    }

    fun lunarMonthContaining(date: LocalDate): LunarMonth {
        val lunar = toLunar(date)
        return lunarYearMonths(lunar.year).first { it.month == lunar.month && it.isLeapMonth == lunar.isLeapMonth }
    }

    fun leapMonthOf(lunarYear: Int): Int? = lunarYearMonths(lunarYear).firstOrNull { it.isLeapMonth }?.month

    fun dayOf(date: LocalDate): CalendarDay = calendarDay(date, toLunar(date))

    fun monthDays(year: Int, month: Int): List<CalendarDay> {
        val first = LocalDate(year, month, 1)
        val dayCount = first.daysUntil(first.plus(1, DateTimeUnit.MONTH))
        val firstDayNumber = julianDay(first)
        val solsticeYear = solsticeYearContaining(monthStartOf(firstDayNumber), year)
        val months = if (solsticeYear.end >= firstDayNumber + dayCount) {
            solsticeYear.months()
        } else {
            solsticeYear.months() + solsticeYear.next().months()
        }
        return (0 until dayCount).map { offset ->
            val date = first.plus(offset, DateTimeUnit.DAY)
            val lunarMonth = months.last { it.firstDay <= date }
            val lunar = LunarDate(
                day = lunarMonth.firstDay.daysUntil(date) + 1,
                month = lunarMonth.month,
                year = lunarMonth.year,
                isLeapMonth = lunarMonth.isLeapMonth,
            )
            calendarDay(date, lunar)
        }
    }

    fun dayCanChi(date: LocalDate): CanChi {
        val dayNumber = julianDay(date)
        return canChi(dayNumber + 9, dayNumber + 1)
    }

    fun monthCanChi(lunar: LunarDate): CanChi = canChi(lunar.year * 12 + lunar.month + 3, lunar.month + 1)

    fun yearCanChi(lunarYear: Int): CanChi = canChi(lunarYear + 6, lunarYear + 8)

    fun solarTermOf(date: LocalDate): SolarTerm {
        val longitude = sunLongitude(julianDay(date) + 1 - 0.5 - TIME_ZONE_HOURS / 24)
        return SolarTerm.entries[floor(longitude / PI * 12).toInt().mod(SolarTerm.entries.size)]
    }

    fun solarTermStarts(year: Int): List<Pair<SolarTerm, LocalDate>> {
        val first = LocalDate(year, 1, 1)
        val dates = (-1 until first.daysUntil(LocalDate(year + 1, 1, 1))).map { first.plus(it, DateTimeUnit.DAY) }
        val terms = dates.map(::solarTermOf)
        return (1 until dates.size).filter { terms[it] != terms[it - 1] }.map { terms[it] to dates[it] }
    }

    fun hourChi(time: LocalTime): Chi = Chi.entries[((time.hour + 1) / 2).mod(Chi.entries.size)]

    private fun calendarDay(date: LocalDate, lunar: LunarDate): CalendarDay = CalendarDay(
        date = date,
        lunar = lunar,
        dayCanChi = dayCanChi(date),
        monthCanChi = monthCanChi(lunar),
        yearCanChi = yearCanChi(lunar.year),
        solarTerm = solarTermOf(date),
    )

    private fun canChi(canIndex: Int, chiIndex: Int): CanChi = CanChi(
        can = Can.entries[canIndex.mod(Can.entries.size)],
        chi = Chi.entries[chiIndex.mod(Chi.entries.size)],
    )

    private fun solsticeYearOf(lunarYear: Int): SolsticeYear =
        SolsticeYear(lunarYear, lunarMonth11(lunarYear - 1), lunarMonth11(lunarYear))

    private fun solsticeYearContaining(monthStart: Int, solarYear: Int): SolsticeYear {
        val month11 = lunarMonth11(solarYear)
        return if (month11 >= monthStart) {
            SolsticeYear(solarYear, lunarMonth11(solarYear - 1), month11)
        } else {
            SolsticeYear(solarYear + 1, month11, lunarMonth11(solarYear + 1))
        }
    }

    private fun monthStartOf(dayNumber: Int): Int {
        var k = floor((dayNumber - NEW_MOON_ZERO_JULIAN_DAY) / SYNODIC_MONTH_DAYS).toInt() + 1
        var monthStart = newMoonDay(k)
        while (monthStart > dayNumber) monthStart = newMoonDay(--k)
        return monthStart
    }

    private fun julianDay(date: LocalDate): Int = (date.toEpochDays() + JULIAN_DAY_AT_EPOCH).toInt()

    private fun dateOf(dayNumber: Int): LocalDate = LocalDate.fromEpochDays(dayNumber - JULIAN_DAY_AT_EPOCH)

    private fun newMoonDay(k: Int): Int = floor(newMoon(k) + 0.5 + TIME_ZONE_HOURS / 24).toInt()

    private fun sunSector(dayNumber: Int): Int =
        floor(sunLongitude(dayNumber - 0.5 - TIME_ZONE_HOURS / 24) / PI * 6).toInt()

    private fun lunarMonth11(year: Int): Int {
        val k = floor((julianDay(LocalDate(year, 12, 31)) - 2415021) / SYNODIC_MONTH_DAYS).toInt()
        val newMoon = newMoonDay(k)
        return if (sunSector(newMoon) >= 9) newMoonDay(k - 1) else newMoon
    }

    private fun leapMonthOffset(month11: Int): Int {
        val k = floor((month11 - NEW_MOON_ZERO_JULIAN_DAY) / SYNODIC_MONTH_DAYS + 0.5).toInt()
        var offset = 1
        var sector = sunSector(newMoonDay(k + offset))
        do {
            val previous = sector
            offset++
            sector = sunSector(newMoonDay(k + offset))
        } while (sector != previous && offset < 14)
        return offset - 1
    }

    private fun newMoon(k: Int): Double {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * DEGREE)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * DEGREE) + 0.0021 * sin(2 * DEGREE * m)
        c1 = c1 - 0.4068 * sin(mpr * DEGREE) + 0.0161 * sin(DEGREE * 2 * mpr)
        c1 = c1 - 0.0004 * sin(DEGREE * 3 * mpr)
        c1 = c1 + 0.0104 * sin(DEGREE * 2 * f) - 0.0051 * sin(DEGREE * (m + mpr))
        c1 = c1 - 0.0074 * sin(DEGREE * (m - mpr)) + 0.0004 * sin(DEGREE * (2 * f + m))
        c1 = c1 - 0.0004 * sin(DEGREE * (2 * f - m)) - 0.0006 * sin(DEGREE * (2 * f + mpr))
        c1 = c1 + 0.0010 * sin(DEGREE * (2 * f - mpr)) + 0.0005 * sin(DEGREE * (2 * mpr + m))
        val deltaT = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        return jd1 + c1 - deltaT
    }

    private fun sunLongitude(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525
        val t2 = t * t
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(DEGREE * m)
        dl = dl + (0.019993 - 0.000101 * t) * sin(DEGREE * 2 * m) + 0.000290 * sin(DEGREE * 3 * m)
        val l = (l0 + dl) * DEGREE
        return l - PI * 2 * floor(l / (PI * 2))
    }

    private class SolsticeYear(val lunarYear: Int, val start: Int, val end: Int) {
        private val leapOffset: Int? = if (end - start > 365) leapMonthOffset(start) else null

        fun lunarDate(monthStart: Int, day: Int): LunarDate {
            val diff = (monthStart - start) / 29
            val leap = leapOffset
            val shifted = if (leap != null && diff >= leap) diff + 10 else diff + 11
            val month = if (shifted > 12) shifted - 12 else shifted
            val year = if (month >= 11 && diff < 4) lunarYear - 1 else lunarYear
            return LunarDate(day, month, year, diff == leap)
        }

        fun months(): List<LunarMonth> {
            val k = floor((start - NEW_MOON_ZERO_JULIAN_DAY) / SYNODIC_MONTH_DAYS + 0.5).toInt()
            val starts = (0..(if (leapOffset == null) 12 else 13)).map { newMoonDay(k + it) }
            return starts.zipWithNext { monthStart, nextStart ->
                val label = lunarDate(monthStart, 1)
                LunarMonth(label.month, label.year, label.isLeapMonth, dateOf(monthStart), nextStart - monthStart)
            }
        }

        fun next(): SolsticeYear = SolsticeYear(lunarYear + 1, end, lunarMonth11(lunarYear + 1))
    }
}
