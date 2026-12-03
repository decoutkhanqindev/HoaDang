package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state

import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderLineSpacing
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel

sealed interface ReaderIntent {
    sealed interface Reader : ReaderIntent {
        data object ShowSettingsSheet : Reader

        data object DismissSettingsSheet : Reader

        data class ChangeFontStep(val step: Int) : Reader

        data class SelectBackground(val background: AppReaderBackground) : Reader

        data class SelectLineSpacing(val lineSpacing: AppReaderLineSpacing) : Reader

        data class ToggleKeepScreenOn(val isEnabled: Boolean) : Reader

        data class ChangePosition(val position: ReadingPositionUiModel) : Reader

        data object ContinueReading : Reader

        data object ReadFromStart : Reader

        data object ClearScrollTarget : Reader

        data object PauseForBackground : Reader
    }

    sealed interface Toc : ReaderIntent {
        data object ShowToc : Toc

        data object DismissToc : Toc

        data class SelectPart(val partIndex: Int) : Toc
    }

    sealed interface More : ReaderIntent {
        data object ShowMoreSheet : More

        data object DismissMoreSheet : More

        data object ShareCurrentParagraph : More

        data object ShowReportSheet : More

        data object DismissReportSheet : More

        data class ChangeReportNote(val text: String) : More

        data object OpenReportEmail : More

        data object OpenReportForm : More

        data class ReportEmailResult(val isOpened: Boolean) : More

        data class ReportFormResult(val isOpened: Boolean) : More
    }

    data object Retry : ReaderIntent

    data object NavigateBack : ReaderIntent
}
