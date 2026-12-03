package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.state

sealed interface PrayersEffect {
    data object NavigateToSearch : PrayersEffect

    data class NavigateToPrayer(val prayerId: String, val source: String) : PrayersEffect

    data class NavigateToCategory(val categoryId: String) : PrayersEffect

    data object NavigateToFestivals : PrayersEffect
}
