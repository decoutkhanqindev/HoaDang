package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.state

import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.SetupSheetValue

sealed interface MeditationSetupIntent {
    data class SelectDuration(val minutes: Int) : MeditationSetupIntent

    data class ShowSheet(val sheet: SetupSheetValue) : MeditationSetupIntent

    data object DismissSheet : MeditationSetupIntent

    data class ChangeDraftDuration(val minutes: Int) : MeditationSetupIntent

    data object ConfirmDuration : MeditationSetupIntent

    data class SelectBell(val slot: SetupSheetValue, val soundId: String) : MeditationSetupIntent

    data class PreviewBell(val soundId: String) : MeditationSetupIntent

    data class ToggleInterval(val isEnabled: Boolean) : MeditationSetupIntent

    data class SelectInterval(val minutes: Int) : MeditationSetupIntent

    data class TogglePrepare(val isEnabled: Boolean) : MeditationSetupIntent

    data object StartMeditation : MeditationSetupIntent

    data object NavigateBack : MeditationSetupIntent
}
