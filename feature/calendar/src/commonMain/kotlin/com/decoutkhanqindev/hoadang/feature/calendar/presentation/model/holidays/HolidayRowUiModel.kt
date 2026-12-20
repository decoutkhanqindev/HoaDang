package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.holidays

import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.weekdayShort
import com.decoutkhanqindev.hoadang.core.domain.calendar.solarTermName
import com.decoutkhanqindev.hoadang.core.domain.model.HolidayItem
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

enum class HolidaySubtitleValue { LUNAR, SOLAR_TERM, NONE }

data class HolidayRowUiModel(
    val date: LocalDate,
    val weekdayShort: String,
    val day: Int,
    val month: Int,
    val title: String,
    val occasionId: String?,
    val subtitle: HolidaySubtitleValue,
    val lunarDateText: String,
    val solarTermName: String?,
    val dayOffCount: Int?,
    val isDayOff: Boolean,
    val daysLeft: Int,
    val isPast: Boolean,
) {
    val key: String get() = "${occasionId ?: title}_$date"
    val isSunday: Boolean get() = date.dayOfWeek == DayOfWeek.SUNDAY
}

data class HolidayGroupUiModel(
    val year: Int,
    val month: Int,
    val rows: List<HolidayRowUiModel>,
) {
    val key: String get() = "m-$year-$month"
}

fun HolidayItem.toHolidayRowUiModel(): HolidayRowUiModel {
    val term = (rule as? OccasionDateRule.SolarTermDay)?.term
    return HolidayRowUiModel(
        date = date,
        weekdayShort = weekdayShort(date),
        day = date.day,
        month = date.month.number,
        title = title,
        occasionId = occasionId,
        subtitle = when (rule) {
            is OccasionDateRule.LunarYearly, is OccasionDateRule.LunarMonthly -> HolidaySubtitleValue.LUNAR
            is OccasionDateRule.SolarTermDay -> HolidaySubtitleValue.SOLAR_TERM
            is OccasionDateRule.SolarYearly, null -> HolidaySubtitleValue.NONE
        },
        lunarDateText = lunarDateText(lunar.day, lunar.month, lunar.isLeapMonth),
        solarTermName = term?.let(::solarTermName),
        dayOffCount = dayOffCount?.takeIf { it > 1 },
        isDayOff = isDayOff,
        daysLeft = daysLeft,
        isPast = isPast,
    )
}

fun List<HolidayRowUiModel>.toHolidayGroups(): List<HolidayGroupUiModel> =
    groupBy { it.date.year to it.month }.map { (key, rows) -> HolidayGroupUiModel(year = key.first, month = key.second, rows = rows) }
