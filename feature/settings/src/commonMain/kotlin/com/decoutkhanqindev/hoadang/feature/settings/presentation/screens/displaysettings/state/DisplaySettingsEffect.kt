package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state

import org.jetbrains.compose.resources.StringResource

sealed interface DisplaySettingsEffect {
    data class ShowMessage(val message: StringResource) : DisplaySettingsEffect

    data object NavigateBack : DisplaySettingsEffect
}
