package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state

sealed interface DisplaySettingsEffect {
    data object NavigateBack : DisplaySettingsEffect
}
