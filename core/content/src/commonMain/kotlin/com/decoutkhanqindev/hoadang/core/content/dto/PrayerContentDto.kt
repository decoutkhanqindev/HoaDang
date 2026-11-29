package com.decoutkhanqindev.hoadang.core.content.dto

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class PrayerContentDto(
    val id: String,
    val code: String,
    val title: String,
    val categoryId: String,
    val minutes: Int,
    val whenToUse: String,
    val offerings: List<OfferingItemContentDto> = emptyList(),
    val body: String,
    val source: String,
    val reviewedBy: String,
    val reviewedAt: LocalDate
)
