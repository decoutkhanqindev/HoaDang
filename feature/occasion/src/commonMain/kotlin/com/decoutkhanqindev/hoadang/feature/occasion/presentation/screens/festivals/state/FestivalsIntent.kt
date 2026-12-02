package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.state

import kotlinx.datetime.LocalDate

sealed interface FestivalsIntent {
    data class NavigateToFestival(val occasionId: String) : FestivalsIntent
    data class NavigateToPrayer(val prayerId: String, val date: LocalDate) : FestivalsIntent
    data object NavigateToPrayerSearch : FestivalsIntent
    data object NavigateToPrayers : FestivalsIntent
    data object Retry : FestivalsIntent
}
