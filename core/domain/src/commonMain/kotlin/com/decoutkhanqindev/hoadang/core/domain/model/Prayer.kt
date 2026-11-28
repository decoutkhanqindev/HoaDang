package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDate

data class Prayer(
    val id: String,
    val code: String,
    val title: String,
    val categoryId: String,
    val minutes: Int,
    val whenToUse: String,
    val offerings: List<OfferingItem>,
    val body: List<PrayerBlock>,
    val source: String,
    val reviewedBy: String,
    val reviewedAt: LocalDate,
)
