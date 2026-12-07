package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.state

sealed interface MeditationPrepareIntent {
    data object NavigateToMeditation : MeditationPrepareIntent

    data object NavigateBack : MeditationPrepareIntent
}
