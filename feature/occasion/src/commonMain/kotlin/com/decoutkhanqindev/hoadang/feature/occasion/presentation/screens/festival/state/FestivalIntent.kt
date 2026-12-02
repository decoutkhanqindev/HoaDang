package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state

sealed interface FestivalIntent {
    data class ToggleOffering(val index: Int) : FestivalIntent
    data class SelectOfferingVariant(val isVegetarian: Boolean) : FestivalIntent
    data class ToggleReminder(val isEnabled: Boolean) : FestivalIntent
    data object EnableNotifications : FestivalIntent
    data class NotificationPermissionResult(val isGranted: Boolean) : FestivalIntent
    data class NavigateToPrayer(val prayerId: String) : FestivalIntent
    data object ShareFestival : FestivalIntent
    data object NavigateBack : FestivalIntent
}
