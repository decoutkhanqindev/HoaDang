package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.state

sealed interface SutrasEffect {
    data object NavigateToSearch : SutrasEffect

    data class NavigateToSutra(val sutraId: String) : SutrasEffect

    data class NavigateToCategory(val categoryId: String) : SutrasEffect

    data class NavigateToReader(val sutraId: String) : SutrasEffect

    data object NavigateBack : SutrasEffect
}
