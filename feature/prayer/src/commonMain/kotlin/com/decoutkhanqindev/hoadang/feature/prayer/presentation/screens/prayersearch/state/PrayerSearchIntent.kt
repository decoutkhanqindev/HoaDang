package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.state

sealed interface PrayerSearchIntent {
    data class ChangeQuery(val text: String) : PrayerSearchIntent

    data object ClearQuery : PrayerSearchIntent

    data class NavigateToPrayer(val prayerId: String) : PrayerSearchIntent

    data class NavigateToCategory(val categoryId: String) : PrayerSearchIntent

    data object NavigateBack : PrayerSearchIntent
}
