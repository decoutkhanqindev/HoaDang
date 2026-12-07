package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.state

sealed interface SutraListIntent {
    data class NavigateToSutra(val sutraId: String) : SutraListIntent

    data class ToggleFavorite(val sutraId: String) : SutraListIntent

    data object NavigateBack : SutraListIntent

    data object Retry : SutraListIntent
}
