package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.state

sealed interface MeditationIntent {
    data class ChangeScreenVisibility(val isVisible: Boolean) : MeditationIntent

    data object PauseMeditation : MeditationIntent

    data object ResumeMeditation : MeditationIntent

    data object ShowEndConfirm : MeditationIntent

    data object DismissEndConfirm : MeditationIntent

    data object ConfirmEndMeditation : MeditationIntent
}
