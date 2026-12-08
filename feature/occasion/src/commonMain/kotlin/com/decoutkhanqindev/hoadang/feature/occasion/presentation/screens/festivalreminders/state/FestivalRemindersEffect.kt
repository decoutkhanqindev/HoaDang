package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.state

sealed interface FestivalRemindersEffect {
    data object NavigateBack : FestivalRemindersEffect
}
