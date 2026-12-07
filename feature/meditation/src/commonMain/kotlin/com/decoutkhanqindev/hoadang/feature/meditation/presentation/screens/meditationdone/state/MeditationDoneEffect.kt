package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.state

sealed interface MeditationDoneEffect {
    data object NavigateToPractice : MeditationDoneEffect
}
