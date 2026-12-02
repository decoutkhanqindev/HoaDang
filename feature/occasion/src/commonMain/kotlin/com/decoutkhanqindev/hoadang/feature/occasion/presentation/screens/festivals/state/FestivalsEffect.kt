package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.state

import kotlinx.datetime.LocalDate

sealed interface FestivalsEffect {
    data class NavigateToFestival(val occasionId: String) : FestivalsEffect
    data class NavigateToPrayer(val prayerId: String, val dateIso: String) : FestivalsEffect
    data object NavigateToPrayerSearch : FestivalsEffect
    data object NavigateToPrayers : FestivalsEffect
}
