package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.state

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerCategoryUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerSearchResultUiModel

data class PrayerSearchState(
    val query: String = "",
    val results: List<PrayerSearchResultUiModel> = emptyList(),
    val hasSearched: Boolean = false,
    val categories: List<PrayerCategoryUiModel> = emptyList(),
)
