package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer

import com.decoutkhanqindev.hoadang.core.domain.model.Prayer

data class PrayerCardUiModel(
    val prayerId: String,
    val title: String,
    val categoryName: String,
)

fun Prayer.toCardUiModel(categoryNames: Map<String, String>) = PrayerCardUiModel(
    prayerId = id,
    title = title,
    categoryName = categoryNames[categoryId].orEmpty(),
)
