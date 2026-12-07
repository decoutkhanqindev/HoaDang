package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state

import org.jetbrains.compose.resources.StringResource

sealed interface SutraEffect {
    data class NavigateToReader(val sutraId: String) : SutraEffect

    data class ShareSutra(val title: String, val intro: String, val translator: String) : SutraEffect

    data class ShowMessage(val message: StringResource) : SutraEffect

    data class NavigateBack(val isMissing: Boolean) : SutraEffect
}
