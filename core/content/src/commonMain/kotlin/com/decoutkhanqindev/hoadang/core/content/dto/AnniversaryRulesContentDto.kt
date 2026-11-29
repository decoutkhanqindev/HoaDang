package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.serialization.Serializable

@Serializable
data class AnniversaryRulesContentDto(
    val firstYear: Int,
    val finalYear: Int,
    val leapMonthRule: String,
    val missingDay30Rule: String,
    val prayerIds: Map<String, String> = emptyMap()
)
