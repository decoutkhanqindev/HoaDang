package com.decoutkhanqindev.hoadang.core.domain.anniversary

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.Anniversary
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

fun anniversaryDate(deathDate: LunarDate, lunarYear: Int, rules: AnniversaryRules): LocalDate? {
    val lunar = LunarDate(deathDate.day, deathDate.month, lunarYear, false)
    return LunarCalendar.toSolar(lunar)
        ?: if (deathDate.day == 30 && rules.missingDay30Rule == MissingDay30Rule.USE_DAY_29) {
            LunarCalendar.toSolar(LunarDate(29, deathDate.month, lunarYear, false))
        } else {
            null
        }
}

fun anniversaryKind(yearNumber: Int, rules: AnniversaryRules): AnniversaryKind =
    when (yearNumber) {
        rules.firstYear -> AnniversaryKind.FIRST
        rules.finalYear -> AnniversaryKind.FINAL
        else -> AnniversaryKind.REGULAR
    }

fun nextAnniversary(deceased: Deceased, today: LocalDate, rules: AnniversaryRules): Anniversary? {
    val deathDate = deceased.deathDate
    val todayLunar = LunarCalendar.toLunar(today)
    var y = maxOf(todayLunar.year, deathDate.year + 1)
    var date = anniversaryDate(deathDate, y, rules) ?: return null
    if (date < today) {
        y++
        date = anniversaryDate(deathDate, y, rules) ?: return null
    }
    val yearNumber = y - deathDate.year
    val kind = anniversaryKind(yearNumber, rules)
    val nextLunar = LunarCalendar.toLunar(date)
    val daysLeft = today.daysUntil(date)
    return Anniversary(
        deceased = deceased,
        nextDate = date,
        nextLunar = nextLunar,
        kind = kind,
        yearNumber = yearNumber,
        daysLeft = daysLeft
    )
}

fun anniversaryOn(deceased: Deceased, date: LocalDate, today: LocalDate, rules: AnniversaryRules): Anniversary? {
    val lunar = LunarCalendar.toLunar(date)
    if (lunar.year <= deceased.deathDate.year) return null
    if (anniversaryDate(deceased.deathDate, lunar.year, rules) != date) return null
    val yearNumber = lunar.year - deceased.deathDate.year
    return Anniversary(
        deceased = deceased,
        nextDate = date,
        nextLunar = lunar,
        kind = anniversaryKind(yearNumber, rules),
        yearNumber = yearNumber,
        daysLeft = today.daysUntil(date),
    )
}
