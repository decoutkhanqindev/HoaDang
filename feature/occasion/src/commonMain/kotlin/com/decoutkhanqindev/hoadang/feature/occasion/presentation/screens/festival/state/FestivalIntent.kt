package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state

sealed interface FestivalIntent {
    sealed interface Page : FestivalIntent {
        data class NavigateToPrayer(val prayerId: String) : Page

        data object ShareFestival : Page

        data object NavigateBack : Page
    }

    sealed interface Offering : FestivalIntent {
        data class ToggleOffering(val index: Int) : Offering

        data class SelectOfferingVariant(val isVegetarian: Boolean) : Offering

        data object ShowAddOffering : Offering

        data object DismissAddOffering : Offering

        data class ChangeOfferingName(val name: String) : Offering

        data object ConfirmAddOffering : Offering

        data class ShowRemoveOffering(val customId: Long) : Offering

        data object DismissRemoveOffering : Offering

        data object ConfirmRemoveOffering : Offering
    }

    sealed interface Reminder : FestivalIntent {
        data class ToggleReminder(val isEnabled: Boolean) : Reminder

        data object EnableNotifications : Reminder

        data class NotificationPermissionResult(val isGranted: Boolean) : Reminder
    }
}
