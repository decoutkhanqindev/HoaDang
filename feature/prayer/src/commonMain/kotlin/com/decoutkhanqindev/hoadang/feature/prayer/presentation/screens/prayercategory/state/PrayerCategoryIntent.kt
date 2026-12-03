package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.state

sealed interface PrayerCategoryIntent {
    data class NavigateToPrayer(val prayerId: String) : PrayerCategoryIntent

    data class ToggleFavorite(val prayerId: String) : PrayerCategoryIntent

    data object NavigateBack : PrayerCategoryIntent

    data object Retry : PrayerCategoryIntent
}
