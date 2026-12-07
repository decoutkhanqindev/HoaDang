package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.state

sealed interface MeditationEffect {
    data class NavigateToDone(val actualMinutes: Int) : MeditationEffect

    data object NavigateBack : MeditationEffect
}
