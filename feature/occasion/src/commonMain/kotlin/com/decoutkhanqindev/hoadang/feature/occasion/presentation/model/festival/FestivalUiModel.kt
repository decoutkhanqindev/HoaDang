package com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.festival

import com.decoutkhanqindev.hoadang.core.common.dayMonth
import com.decoutkhanqindev.hoadang.core.common.dayMonthName
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.lunarMonthName
import com.decoutkhanqindev.hoadang.core.common.solarDateWithWeekday
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.common.weekdayShort
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.solarTermName
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionInstance
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

data class FestivalHighlightUiModel(
    val occasionId: String,
    val name: String,
    val summary: String,
    val date: LocalDate,
    val weekdayName: String,
    val dayMonth: String,
    val daysLeft: Int,
    val lunarDay: Int,
    val lunarMonthName: String,
    val prayerId: String?,
)

data class FestivalRowUiModel(
    val occasionId: String,
    val name: String,
    val date: LocalDate,
    val weekdayShort: String,
    val day: Int,
    val month: Int,
    val lunarDateText: String?,
    val solarTermName: String?,
    val daysLeft: Int,
    val isPast: Boolean,
)

data class FestivalHeaderUiModel(
    val occasionId: String,
    val category: String,
    val name: String,
    val summary: String,
    val instanceDate: LocalDate,
    val weekdayName: String,
    val lunarDateText: String,
    val solarTermName: String?,
    val daysLeft: Int,
)

data class OfferingItemUiModel(
    val index: Int,
    val text: String,
    val note: String?,
    val isChecked: Boolean,
)

data class PrayerLinkUiModel(
    val prayerId: String,
    val title: String,
    val minutes: Int,
)

fun OccasionInstance.toHighlightUiModel(): FestivalHighlightUiModel {
    val lunar = this.lunar
    return FestivalHighlightUiModel(
        occasionId = occasion.id,
        name = occasion.name,
        summary = occasion.summary,
        date = date,
        weekdayName = weekdayName(date),
        dayMonth = dayMonth(date),
        daysLeft = daysLeft,
        lunarDay = lunar?.day ?: 1,
        lunarMonthName = lunar?.let { lunarMonthName(it.month, it.isLeapMonth) } ?: "",
        prayerId = occasion.prayerIds.firstOrNull(),
    )
}

fun OccasionInstance.toRowUiModel(): FestivalRowUiModel {
    val lunar = this.lunar
    val solarTerm = occasion.rule.let { rule ->
        if (rule is com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule.SolarTermDay) {
            solarTermName(rule.term)
        } else null
    }
    return FestivalRowUiModel(
        occasionId = occasion.id,
        name = occasion.name,
        date = date,
        weekdayShort = weekdayShort(date),
        day = date.day,
        month = date.month.number,
        lunarDateText = lunar?.let { lunarDateText(it.day, it.month, it.isLeapMonth) },
        solarTermName = solarTerm,
        daysLeft = daysLeft,
        isPast = isPast,
    )
}

fun OccasionInstance.toHeaderUiModel(): FestivalHeaderUiModel {
    val lunar = this.lunar
    val solarTerm = occasion.rule.let { rule ->
        if (rule is com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule.SolarTermDay) {
            solarTermName(rule.term)
        } else null
    }
    return FestivalHeaderUiModel(
        occasionId = occasion.id,
        category = occasion.category,
        name = occasion.name,
        summary = occasion.summary,
        instanceDate = date,
        weekdayName = solarDateWithWeekday(date),
        lunarDateText = lunar?.let { lunarDateText(it.day, it.month, it.isLeapMonth) } ?: dayMonthName(date),
        solarTermName = solarTerm,
        daysLeft = daysLeft,
    )
}
