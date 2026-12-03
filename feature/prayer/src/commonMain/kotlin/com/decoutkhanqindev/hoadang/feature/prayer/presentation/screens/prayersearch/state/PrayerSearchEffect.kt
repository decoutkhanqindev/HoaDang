package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.state

sealed interface PrayerSearchEffect {
    data class NavigateToPrayer(val prayerId: String, val source: String) : PrayerSearchEffect

    data class NavigateToCategory(val categoryId: String) : PrayerSearchEffect

    data object NavigateBack : PrayerSearchEffect
}
