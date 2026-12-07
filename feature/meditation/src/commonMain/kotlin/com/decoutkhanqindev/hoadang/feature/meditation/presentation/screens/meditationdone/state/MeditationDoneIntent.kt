package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.state

sealed interface MeditationDoneIntent {
    data object NavigateToPractice : MeditationDoneIntent
}
