package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.DatePickerUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.form.FieldErrorValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.ReminderSheetUiModel
import kotlinx.datetime.LocalDate

data class EventFormState(
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val hasChanges: Boolean = false,
    val showDiscardConfirm: Boolean = false,
    val showDeleteConfirm: Boolean = false,
    val fields: EventFieldsState = EventFieldsState(),
    val date: EventDateState = EventDateState(),
    val reminder: ReminderSheetUiModel = ReminderSheetUiModel(daysBefore = 1, isEveningEnabled = null),
    val reminderSheet: ReminderSheetUiModel = ReminderSheetUiModel(daysBefore = 1, isEveningEnabled = null),
) {
    val isOverlayOpen: Boolean
        get() = date.picker.isVisible || reminderSheet.isVisible || showDiscardConfirm || showDeleteConfirm
}

data class EventFieldsState(
    val title: String = "",
    val titleError: FieldErrorValue? = null,
    val isYearly: Boolean = true,
)

data class EventDateState(
    val isLunar: Boolean = true,
    val hasDate: Boolean = false,
    val day: Int = 1,
    val month: Int = 1,
    val year: Int = 2026,
    val isLeapMonth: Boolean = false,
    val dateText: String? = null,
    val nextText: String? = null,
    val nextDate: LocalDate? = null,
    val dateError: FieldErrorValue? = null,
    val picker: DatePickerUiModel = DatePickerUiModel(),
)
