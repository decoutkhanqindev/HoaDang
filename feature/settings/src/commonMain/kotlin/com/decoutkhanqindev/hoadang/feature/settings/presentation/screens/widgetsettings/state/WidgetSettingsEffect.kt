package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.state

sealed interface WidgetSettingsEffect {
    data object NavigateBack : WidgetSettingsEffect
}
