package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.state

import org.jetbrains.compose.resources.StringResource

sealed interface WidgetSettingsEffect {
    data class ShowMessage(val message: StringResource) : WidgetSettingsEffect

    data object NavigateBack : WidgetSettingsEffect
}
