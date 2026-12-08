package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.state

sealed interface FestivalRemindersIntent {
    data class ToggleAll(val isEnabled: Boolean) : FestivalRemindersIntent

    data class ToggleOccasion(val occasionId: String, val isEnabled: Boolean) : FestivalRemindersIntent

    data object NavigateBack : FestivalRemindersIntent
}
