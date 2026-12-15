package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state

sealed interface MemorialIntent {
    sealed interface Page : MemorialIntent {
        data object NavigateToPrayer : Page

        data object NavigateToEdit : Page

        data object NavigateBack : Page

        data object TickClock : Page
    }

    sealed interface Offering : MemorialIntent {
        data class ToggleOffering(val index: Int) : Offering

        data object ShowAddOffering : Offering

        data object DismissAddOffering : Offering

        data class ChangeOfferingName(val name: String) : Offering

        data object ConfirmAddOffering : Offering

        data class ShowRemoveOffering(val customId: Long) : Offering

        data object DismissRemoveOffering : Offering

        data object ConfirmRemoveOffering : Offering
    }

    sealed interface Reminder : MemorialIntent {
        data object ShowReminderSheet : Reminder

        data object DismissReminderSheet : Reminder

        data class ChangeReminderDays(val days: Int) : Reminder

        data class ChangeReminderTime(val minuteOfDay: Int) : Reminder

        data class ToggleEveningReminder(val isEnabled: Boolean) : Reminder

        data object ConfirmReminder : Reminder
    }

    sealed interface Delete : MemorialIntent {
        data object ShowDeleteConfirm : Delete

        data object DismissDeleteConfirm : Delete

        data object ConfirmDelete : Delete
    }
}
