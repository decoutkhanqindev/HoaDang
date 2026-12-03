package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.DatePickerUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.deceasedform.AnniversaryPreviewUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.form.FieldErrorValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorial.ReminderSheetUiModel

data class DeceasedFormState(
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val hasChanges: Boolean = false,
    val showDiscardConfirm: Boolean = false,
    val errorRevision: Int = 0,
    val fields: DeceasedFieldsState = DeceasedFieldsState(),
    val date: DeceasedDateState = DeceasedDateState(),
    val reminder: ReminderSheetUiModel = ReminderSheetUiModel(),
    val reminderSheet: ReminderSheetUiModel = ReminderSheetUiModel(),
) {
    val isOverlayOpen: Boolean get() = date.picker.isVisible || reminderSheet.isVisible || showDiscardConfirm
}

data class DeceasedFieldsState(
    val fullName: String = "",
    val relation: RelationValue? = null,
    val customRelation: String = "",
    val note: String = "",
    val fullNameError: FieldErrorValue? = null,
    val relationError: FieldErrorValue? = null,
    val customRelationError: FieldErrorValue? = null,
)

data class DeceasedDateState(
    val deathDate: LunarDate? = null,
    val deathLunarFull: String? = null,
    val deathSolarText: String? = null,
    val thisYear: AnniversaryPreviewUiModel? = null,
    val dateError: FieldErrorValue? = null,
    val picker: DatePickerUiModel = DatePickerUiModel(),
)
