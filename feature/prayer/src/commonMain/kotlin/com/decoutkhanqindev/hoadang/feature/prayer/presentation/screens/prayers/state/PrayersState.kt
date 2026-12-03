package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.state

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerCardUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerCategoryUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.RecentPrayerUiModel

data class PrayersState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val favorites: List<PrayerCardUiModel> = emptyList(),
    val recent: List<RecentPrayerUiModel> = emptyList(),
    val categories: List<PrayerCategoryUiModel> = emptyList(),
)
