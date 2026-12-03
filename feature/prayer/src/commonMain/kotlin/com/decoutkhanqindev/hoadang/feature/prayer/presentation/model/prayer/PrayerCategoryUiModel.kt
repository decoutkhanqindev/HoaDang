package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer

import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory

data class PrayerCategoryUiModel(
    val categoryId: String,
    val name: String,
    val count: Int,
    val iconKey: String,
)

fun ContentCategory.toUiModel() = PrayerCategoryUiModel(categoryId = id, name = name, count = count, iconKey = iconKey)
