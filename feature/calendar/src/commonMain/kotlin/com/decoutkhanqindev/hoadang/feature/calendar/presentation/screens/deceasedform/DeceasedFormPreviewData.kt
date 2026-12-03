package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.AnniversaryKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.datepicker.DatePickerUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.deceasedform.AnniversaryPreviewUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.form.FieldErrorValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedDateState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedFieldsState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedFormState
import kotlinx.datetime.LocalDate

object DeceasedFormPreviewData {
    fun filled(): DeceasedFormState = DeceasedFormState(
        fields = DeceasedFieldsState(fullName = "Nguyễn Thị Lan", relation = RelationValue.PATERNAL_GRANDMOTHER),
        date = DeceasedDateState(
            deathDate = LunarDate(8, 11, 1998, false),
            deathLunarFull = "8 tháng 11 năm Mậu Dần",
            deathSolarText = "Thứ Bảy 26/12/1998",
            thisYear = AnniversaryPreviewUiModel(
                nextDate = LocalDate(2026, 12, 16),
                nextDateText = "Thứ Tư 16/12/2026",
                kind = AnniversaryKindValue.REGULAR,
                yearNumber = 28,
            ),
        ),
    )

    fun errors(): DeceasedFormState = DeceasedFormState(
        fields = DeceasedFieldsState(
            relation = RelationValue.OTHER,
            fullNameError = FieldErrorValue.REQUIRED,
            customRelationError = FieldErrorValue.REQUIRED,
        ),
        date = DeceasedDateState(dateError = FieldErrorValue.REQUIRED),
    )

    fun picker(): DeceasedFormState = filled().let { state ->
        state.copy(
            date = state.date.copy(
                picker = DatePickerUiModel(
                    isVisible = true,
                    day = 8,
                    month = 11,
                    year = 1998,
                    yearLeapMonth = 5,
                    yearCanChi = "Mậu Dần",
                    yearLabels = (1900..2026).map { "$it" },
                    resultText = "Thứ Bảy, 26/12/1998",
                ),
            ),
        )
    }
}
