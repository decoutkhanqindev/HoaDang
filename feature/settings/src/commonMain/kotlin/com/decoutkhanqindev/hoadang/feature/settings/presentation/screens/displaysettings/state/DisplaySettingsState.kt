package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state

import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.MiniLeafUiModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.ThemeModeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.ReaderBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.InterestValue

data class DisplaySettingsState(
    val fontLevel: FontLevelValue = FontLevelValue.NORMAL,
    val themeMode: ThemeModeValue = ThemeModeValue.SYSTEM,
    val readerBackground: ReaderBackgroundValue = ReaderBackgroundValue.LIGHT,
    val interest: InterestValue = InterestValue.BOTH,
    val preview: MiniLeafUiModel? = null,
)
