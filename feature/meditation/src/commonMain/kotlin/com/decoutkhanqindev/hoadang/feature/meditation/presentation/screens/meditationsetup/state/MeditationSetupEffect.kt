package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.state

sealed interface MeditationSetupEffect {
    data object NavigateToPrepare : MeditationSetupEffect

    data object NavigateToMeditation : MeditationSetupEffect

    data object NavigateBack : MeditationSetupEffect
}
