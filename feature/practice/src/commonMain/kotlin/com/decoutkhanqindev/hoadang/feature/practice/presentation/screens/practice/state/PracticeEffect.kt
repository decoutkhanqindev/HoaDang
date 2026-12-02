package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice.state

sealed interface PracticeEffect {
    data object NavigateToInstrument : PracticeEffect

    data object NavigateToMala : PracticeEffect

    data object NavigateToSutras : PracticeEffect

    data object NavigateToMeditation : PracticeEffect

    data object NavigateToMindfulnessBell : PracticeEffect

    data class NavigateToReader(val contentId: String) : PracticeEffect
}
