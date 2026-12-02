package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state

sealed interface MemorialIntent {
    sealed interface Page : MemorialIntent {
        data object NavigateToPrayer : Page

        data class ToggleOffering(val index: Int) : Page

        data object NavigateToEdit : Page

        data object NavigateBack : Page

        data object TickClock : Page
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
