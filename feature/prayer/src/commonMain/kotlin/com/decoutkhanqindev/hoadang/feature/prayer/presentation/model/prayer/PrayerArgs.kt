package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer

data class PrayerArgs(
    val prayerId: String,
    val dateIso: String?,
    val deceasedId: Long?,
    val source: String,
)
