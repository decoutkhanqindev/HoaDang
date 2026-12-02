package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice.state

sealed interface PracticeIntent {
    data object NavigateToInstrument : PracticeIntent

    data object NavigateToMala : PracticeIntent

    data object NavigateToSutras : PracticeIntent

    data object NavigateToMeditation : PracticeIntent

    data object NavigateToMindfulnessBell : PracticeIntent

    data class NavigateToReader(val contentId: String) : PracticeIntent
}
