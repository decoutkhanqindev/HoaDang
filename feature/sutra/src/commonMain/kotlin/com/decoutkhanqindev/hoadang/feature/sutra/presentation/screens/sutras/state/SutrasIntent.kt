package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.state

sealed interface SutrasIntent {
    data object NavigateToSearch : SutrasIntent

    data class NavigateToSutra(val sutraId: String) : SutrasIntent

    data class NavigateToCategory(val categoryId: String) : SutrasIntent

    data class NavigateToReader(val sutraId: String) : SutrasIntent

    data object NavigateBack : SutrasIntent

    data object Retry : SutrasIntent
}
