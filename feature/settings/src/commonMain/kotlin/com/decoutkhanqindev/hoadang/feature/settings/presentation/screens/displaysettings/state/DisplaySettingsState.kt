package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state

import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.MiniLeafUiModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.ReaderBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.InterestValue

data class DisplaySettingsState(
    val fontLevel: FontLevelValue = FontLevelValue.NORMAL,
    val readerBackground: ReaderBackgroundValue = ReaderBackgroundValue.LIGHT,
    val interest: InterestValue = InterestValue.BOTH,
    val isHapticEnabled: Boolean = true,
    val preview: MiniLeafUiModel? = null,
)
