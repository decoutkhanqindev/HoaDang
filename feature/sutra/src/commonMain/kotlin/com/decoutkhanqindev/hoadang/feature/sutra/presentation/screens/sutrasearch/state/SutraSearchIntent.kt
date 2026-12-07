package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.state

sealed interface SutraSearchIntent {
    data class ChangeQuery(val text: String) : SutraSearchIntent

    data object ClearQuery : SutraSearchIntent

    data class NavigateToSutra(val sutraId: String) : SutraSearchIntent

    data class NavigateToCategory(val categoryId: String) : SutraSearchIntent

    data object NavigateBack : SutraSearchIntent
}
