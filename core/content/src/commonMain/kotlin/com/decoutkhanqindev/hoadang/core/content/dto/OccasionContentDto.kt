package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class OccasionContentDto(
    val id: String,
    val name: String,
    val category: String,
    val rule: OccasionRuleContentDto,
    val summary: String,
    val offerings: List<OfferingItemContentDto> = emptyList(),
    val vegetarianOfferings: List<OfferingItemContentDto>? = null,
    val prayerIds: List<String> = emptyList(),
    val tips: List<String> = emptyList(),
    val isDayOff: Boolean = false,
    val isReminderDefault: Boolean = false
)
