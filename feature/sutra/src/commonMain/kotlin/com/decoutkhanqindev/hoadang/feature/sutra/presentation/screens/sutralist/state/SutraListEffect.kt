package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.state

import org.jetbrains.compose.resources.StringResource

sealed interface SutraListEffect {
    data class NavigateToSutra(val sutraId: String) : SutraListEffect

    data class ShowMessage(val message: StringResource) : SutraListEffect

    data object NavigateBack : SutraListEffect
}
