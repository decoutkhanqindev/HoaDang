package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.state

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerListItemUiModel

data class PrayerCategoryState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val title: String = "",
    val items: List<PrayerListItemUiModel> = emptyList(),
)
