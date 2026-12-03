package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue

sealed interface DeceasedFormIntent {
    sealed interface Field : DeceasedFormIntent {
        data class ChangeFullName(val text: String) : Field

        data class SelectRelation(val relation: RelationValue) : Field

        data class ChangeCustomRelation(val text: String) : Field

        data class ChangeNote(val text: String) : Field
    }

    sealed interface Date : DeceasedFormIntent {
        data object ShowLunarDatePicker : Date

        data object ShowSolarDatePicker : Date

        data object DismissDatePicker : Date

        data class ChangePickerDate(val day: Int, val month: Int, val year: Int) : Date

        data class ToggleLeapMonth(val isEnabled: Boolean) : Date

        data object ConfirmDate : Date
    }

    sealed interface Reminder : DeceasedFormIntent {
        data object ShowReminderSheet : Reminder

        data object DismissReminderSheet : Reminder

        data class ChangeReminderDays(val days: Int) : Reminder

        data class ChangeReminderTime(val minuteOfDay: Int) : Reminder

        data class ToggleEveningReminder(val isEnabled: Boolean) : Reminder

        data object ConfirmReminder : Reminder
    }

    sealed interface Photo : DeceasedFormIntent {
        data object PickPhoto : Photo

        data class PhotoPickerResult(val sourcePath: String?) : Photo

        data class PortraitCropResult(val tmpPath: String) : Photo

        data object ShowPortraitSheet : Photo

        data object DismissPortraitSheet : Photo

        data object NavigateToPortraitCrop : Photo

        data object RemovePhoto : Photo

        data class UndoRemovePhotoResult(val isUndone: Boolean) : Photo
    }

    sealed interface Form : DeceasedFormIntent {
        data object ConfirmSave : Form

        data object NavigateBack : Form

        data object ConfirmDiscard : Form

        data object DismissDiscard : Form
    }
}
