package com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.reminder

import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.domain.calendar.solarTermName
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule

data class OccasionToggleUiModel(
    val occasionId: String,
    val name: String,
    val lunarDate: String?,
    val solarTermName: String?,
    val solarDayMonth: String?,
    val isEnabled: Boolean,
)

fun Occasion.toToggleUiModel(isEnabled: Boolean): OccasionToggleUiModel {
    val rule = rule
    return OccasionToggleUiModel(
        occasionId = id,
        name = name,
        lunarDate = (rule as? OccasionDateRule.LunarYearly)?.let { lunarDateText(it.day, it.month, false) },
        solarTermName = (rule as? OccasionDateRule.SolarTermDay)?.let { solarTermName(it.term) },
        solarDayMonth = (rule as? OccasionDateRule.SolarYearly)?.let { "${it.day}/${it.month}" },
        isEnabled = isEnabled,
    )
}
