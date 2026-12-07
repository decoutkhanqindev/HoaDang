package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.state

sealed interface MeditationPrepareEffect {
    data object NavigateToMeditation : MeditationPrepareEffect

    data object NavigateBack : MeditationPrepareEffect
}
