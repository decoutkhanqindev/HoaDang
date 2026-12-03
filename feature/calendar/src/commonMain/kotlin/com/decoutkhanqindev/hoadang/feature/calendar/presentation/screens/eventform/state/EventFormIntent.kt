package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state

sealed interface EventFormIntent {
    sealed interface Field : EventFormIntent {
        data class ChangeTitle(val text: String) : Field

        data class ToggleYearly(val isEnabled: Boolean) : Field
    }

    sealed interface Date : EventFormIntent {
        data class SelectCalendarType(val isLunar: Boolean) : Date

        data object ShowDatePicker : Date

        data object DismissDatePicker : Date

        data class ChangePickerDate(val day: Int, val month: Int, val year: Int) : Date

        data class ToggleLeapMonth(val isEnabled: Boolean) : Date

        data object ConfirmDate : Date
    }

    sealed interface Reminder : EventFormIntent {
        data object ShowReminderSheet : Reminder

        data object DismissReminderSheet : Reminder

        data class ChangeReminderDays(val days: Int) : Reminder

        data class ChangeReminderTime(val minuteOfDay: Int) : Reminder

        data object ConfirmReminder : Reminder
    }

    sealed interface Form : EventFormIntent {
        data object ConfirmSave : Form

        data object NavigateBack : Form

        data object ConfirmDiscard : Form

        data object DismissDiscard : Form

        data object ShowDeleteConfirm : Form

        data object DismissDeleteConfirm : Form

        data object ConfirmDelete : Form
    }
}
