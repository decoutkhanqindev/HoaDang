package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventDateState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFieldsState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFormState

object EventFormPreviewData {
    fun filled(): EventFormState = EventFormState(
        fields = EventFieldsState(title = "Sinh nhật mẹ"),
        date = EventDateState(
            hasDate = true,
            day = 20,
            month = 12,
            year = 2026,
            dateText = "20 tháng Chạp",
            nextText = "Thứ Tư 27/1/2027",
        ),
    )
}
