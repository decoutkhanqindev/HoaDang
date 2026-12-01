package com.decoutkhanqindev.hoadang.core.data.mapper

import com.decoutkhanqindev.hoadang.core.domain.calendar.SolarTerm
import com.decoutkhanqindev.hoadang.core.content.dto.OccasionContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.OccasionRuleContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.OfferingItemContentDto
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingItem

private const val RULE_LUNAR_YEARLY = "lunar_yearly"
private const val RULE_LUNAR_MONTHLY = "lunar_monthly"
private const val RULE_SOLAR_TERM = "solar_term"
private const val RULE_SOLAR_YEARLY = "solar_yearly"

internal fun OccasionContentDto.toDomain(): Occasion? {
    val dateRule = rule.toDomain() ?: return null
    return Occasion(
        id = id,
        name = name,
        category = category,
        rule = dateRule,
        summary = summary,
        offerings = offerings.map { it.toDomain() },
        vegetarianOfferings = vegetarianOfferings?.map { it.toDomain() },
        prayerIds = prayerIds,
        tips = tips,
        isDayOff = isDayOff,
        isReminderDefault = isReminderDefault,
    )
}

internal fun OccasionRuleContentDto.toDomain(): OccasionDateRule? {
    val month = month
    val day = day
    return when (type) {
        RULE_LUNAR_YEARLY -> if (month != null && day != null) OccasionDateRule.LunarYearly(month, day) else null
        RULE_LUNAR_MONTHLY -> day?.let { OccasionDateRule.LunarMonthly(it) }
        RULE_SOLAR_TERM -> term?.toEnumOrNull<SolarTerm>()?.let { OccasionDateRule.SolarTermDay(it) }
        RULE_SOLAR_YEARLY -> if (month != null && day != null) OccasionDateRule.SolarYearly(month, day) else null
        else -> null
    }
}

internal fun OfferingItemContentDto.toDomain(): OfferingItem = OfferingItem(text = text, note = note)
