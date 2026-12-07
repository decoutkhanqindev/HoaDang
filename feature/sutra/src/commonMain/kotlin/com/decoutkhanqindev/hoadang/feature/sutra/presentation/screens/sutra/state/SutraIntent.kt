package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state

sealed interface SutraIntent {
    data object NavigateToReader : SutraIntent

    data object ToggleFavorite : SutraIntent

    data object ShareSutra : SutraIntent

    data object NavigateBack : SutraIntent

    data object Retry : SutraIntent
}
