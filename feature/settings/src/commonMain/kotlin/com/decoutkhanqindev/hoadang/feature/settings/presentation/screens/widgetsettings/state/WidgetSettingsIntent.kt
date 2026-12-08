package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.state

import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.settings.WidgetTypeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetTextColorValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetTextSizeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetWideModeValue

sealed interface WidgetSettingsIntent {
    data class SelectWidgetType(val type: WidgetTypeValue) : WidgetSettingsIntent
    data class SelectBackground(val background: WidgetBackgroundValue) : WidgetSettingsIntent
    data class ChangeOpacity(val percent: Int) : WidgetSettingsIntent
    data class SelectTextColor(val textColor: WidgetTextColorValue) : WidgetSettingsIntent
    data class SelectTextSize(val textSize: WidgetTextSizeValue) : WidgetSettingsIntent
    data class SelectWideMode(val wideMode: WidgetWideModeValue) : WidgetSettingsIntent
    data class ToggleEventLine(val isEnabled: Boolean) : WidgetSettingsIntent
    data class SelectCountdownTarget(val id: String) : WidgetSettingsIntent
    data object ShowHowTo : WidgetSettingsIntent
    data object DismissHowTo : WidgetSettingsIntent
    data class SelectHowToPlatform(val index: Int) : WidgetSettingsIntent
    data object NavigateBack : WidgetSettingsIntent
}
