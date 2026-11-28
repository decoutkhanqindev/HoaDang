package com.decoutkhanqindev.hoadang.core.domain.model

data class Occasion(
    val id: String,
    val name: String,
    val category: String,
    val rule: OccasionDateRule,
    val summary: String,
    val offerings: List<OfferingItem>,
    val vegetarianOfferings: List<OfferingItem>?,
    val prayerIds: List<String>,
    val tips: List<String>,
    val isDayOff: Boolean,
    val isReminderDefault: Boolean,
)
