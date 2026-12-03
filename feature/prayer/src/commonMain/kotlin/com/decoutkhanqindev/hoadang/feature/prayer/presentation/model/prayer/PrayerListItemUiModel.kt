package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer

import com.decoutkhanqindev.hoadang.core.domain.model.Prayer

data class PrayerListItemUiModel(
    val prayerId: String,
    val title: String,
    val whenShort: String,
    val minutes: Int,
    val isFavorite: Boolean,
)

fun Prayer.toListItemUiModel(isFavorite: Boolean) = PrayerListItemUiModel(
    prayerId = id,
    title = title,
    whenShort = whenToUse,
    minutes = minutes,
    isFavorite = isFavorite,
)
