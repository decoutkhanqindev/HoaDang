package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state

import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.ThemeModeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.ReaderBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.InterestValue

sealed interface DisplaySettingsIntent {
    data class SelectFontLevel(val level: FontLevelValue) : DisplaySettingsIntent
    data class SelectThemeMode(val mode: ThemeModeValue) : DisplaySettingsIntent
    data class SelectReaderBackground(val background: ReaderBackgroundValue) : DisplaySettingsIntent
    data class SelectInterest(val interest: InterestValue) : DisplaySettingsIntent
    data object NavigateBack : DisplaySettingsIntent
}
