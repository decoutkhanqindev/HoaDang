package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.AnniversaryKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MemorialCardUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorials.EventStubUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state.MemorialsState

object MemorialsPreviewData {
    fun listState(fullName: String = "Nguyễn Thị Lan"): MemorialsState = MemorialsState(
        isLoading = false,
        memorials = listOf(
            MemorialCardUiModel(
                deceasedId = 1,
                fullName = fullName,
                relation = RelationValue.PATERNAL_GRANDMOTHER,
                customRelation = null,
                photo = null,
                lunarDayMonth = "8/11",
                lunarDateText = "8 tháng 11",
                weekdayName = "Thứ Tư",
                dayMonth = "16/12",
                dayMonthName = "16 tháng 12",
                daysLeft = 8,
                kind = AnniversaryKindValue.REGULAR,
                yearNumber = 28,
            ),
            MemorialCardUiModel(
                deceasedId = 2,
                fullName = "Nguyễn Văn Phúc",
                relation = RelationValue.PATERNAL_GRANDFATHER,
                customRelation = null,
                photo = null,
                lunarDayMonth = "12/1",
                lunarDateText = "12 tháng Giêng",
                weekdayName = "Thứ Tư",
                dayMonth = "17/2",
                dayMonthName = "17 tháng 2",
                daysLeft = 71,
                kind = AnniversaryKindValue.REGULAR,
                yearNumber = 15,
            ),
            MemorialCardUiModel(
                deceasedId = 3,
                fullName = "Trần Văn Hải",
                relation = RelationValue.MATERNAL_GRANDFATHER,
                customRelation = null,
                photo = null,
                lunarDayMonth = "25/3",
                lunarDateText = "25 tháng 3",
                weekdayName = "Thứ Bảy",
                dayMonth = "1/5",
                dayMonthName = "1 tháng 5",
                daysLeft = 144,
                kind = AnniversaryKindValue.FINAL,
                yearNumber = 3,
            ),
        ),
        events = listOf(
            EventStubUiModel(
                eventId = 1,
                title = "Sinh nhật mẹ",
                weekdayName = "Thứ Tư",
                day = 27,
                month = 1,
                isLunar = true,
                dateText = "20 tháng Chạp",
                daysLeft = 50,
                isPast = false,
            ),
            EventStubUiModel(
                eventId = 2,
                title = "Kỷ niệm ngày cưới",
                weekdayName = "Thứ Năm",
                day = 18,
                month = 3,
                isLunar = false,
                dateText = "18/3",
                daysLeft = 100,
                isPast = false,
            ),
        ),
    )
}
