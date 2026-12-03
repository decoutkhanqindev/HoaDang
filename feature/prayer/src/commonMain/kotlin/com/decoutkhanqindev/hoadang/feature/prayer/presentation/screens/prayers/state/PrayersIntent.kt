package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.state

sealed interface PrayersIntent {
    data object NavigateToSearch : PrayersIntent

    data class NavigateToPrayer(val prayerId: String, val source: String) : PrayersIntent {
        companion object {
            const val SOURCE_FAVORITE = "favorite"
            const val SOURCE_RECENT = "recent"
        }
    }

    data class NavigateToCategory(val categoryId: String) : PrayersIntent

    data object NavigateToFestivals : PrayersIntent

    data object Retry : PrayersIntent
}
