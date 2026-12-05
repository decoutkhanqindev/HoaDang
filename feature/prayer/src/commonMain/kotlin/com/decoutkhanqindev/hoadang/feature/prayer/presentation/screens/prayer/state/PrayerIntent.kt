package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state

import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderLineSpacing
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import kotlinx.datetime.LocalDate

sealed interface PrayerIntent {
    sealed interface Fill : PrayerIntent {
        data object ShowDatePicker : Fill

        data object DismissDatePicker : Fill

        data class ChangePickerMode(val isLunar: Boolean) : Fill

        data class ChangePickerMonth(val offset: Int) : Fill

        data class SelectPickerDate(val date: LocalDate) : Fill

        data object SelectPickerToday : Fill

        data object ConfirmPickerDate : Fill

        data object NavigateToDevoteeInfo : Fill
    }

    sealed interface Reader : PrayerIntent {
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

    sealed interface More : PrayerIntent {
        data object ShowMoreSheet : More

        data object DismissMoreSheet : More

        data object SharePrayerText : More

        data object ShowReportSheet : More

        data object DismissReportSheet : More

        data class ChangeReportNote(val text: String) : More

        data object OpenReportEmail : More

        data object OpenReportForm : More

        data class ReportEmailResult(val isOpened: Boolean) : More

        data class ReportFormResult(val isOpened: Boolean) : More
    }

    data object ToggleFavorite : PrayerIntent

    data object Retry : PrayerIntent

    data object NavigateBack : PrayerIntent
}
