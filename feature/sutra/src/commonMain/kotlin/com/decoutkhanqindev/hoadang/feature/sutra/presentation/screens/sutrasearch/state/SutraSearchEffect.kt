package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.state

sealed interface SutraSearchEffect {
    data class NavigateToSutra(val sutraId: String) : SutraSearchEffect

    data class NavigateToCategory(val categoryId: String) : SutraSearchEffect

    data object NavigateBack : SutraSearchEffect
}
