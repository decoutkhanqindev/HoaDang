package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state

import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderLineSpacing
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ResumeUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.toAppBackground
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.toAppLineSpacing
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.toDomain

data class ReaderChromeState(
    val fontStep: Int = ReaderSettings.DEFAULT_FONT_STEP,
    val background: AppReaderBackground = AppReaderBackground.LIGHT,
    val lineSpacing: AppReaderLineSpacing = AppReaderLineSpacing.WIDE,
    val isKeepScreenOn: Boolean = true,
    val showSettingsSheet: Boolean = false,
    val resume: ResumeUiModel? = null,
    val scrollTarget: ReadingPositionUiModel? = null,
) {
    fun withSettings(settings: ReaderSettings) = copy(
        fontStep = settings.fontStep,
        background = settings.background.toAppBackground(),
        lineSpacing = settings.lineSpacing.toAppLineSpacing(),
        isKeepScreenOn = settings.isKeepScreenOn,
    )

    fun toSettings() = ReaderSettings(
        fontStep = fontStep,
        background = background.toDomain(),
        lineSpacing = lineSpacing.toDomain(),
        isKeepScreenOn = isKeepScreenOn,
    )
}
