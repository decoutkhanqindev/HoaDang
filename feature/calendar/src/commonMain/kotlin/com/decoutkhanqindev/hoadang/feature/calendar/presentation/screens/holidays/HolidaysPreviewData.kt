package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.holidays.HolidayRowUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.holidays.HolidaySubtitleValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.holidays.toHolidayGroups
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.state.HolidaysState
import kotlinx.datetime.LocalDate

internal object HolidaysPreviewData {
    private fun row(
        date: LocalDate,
        weekday: String,
        title: String,
        occasionId: String?,
        subtitle: HolidaySubtitleValue,
        lunar: String,
        daysLeft: Int,
        dayOffCount: Int? = null,
        isDayOff: Boolean = false,
    ) = HolidayRowUiModel(
        date = date,
        weekdayShort = weekday,
        day = date.day,
        month = date.month.ordinal + 1,
        title = title,
        occasionId = occasionId,
        subtitle = subtitle,
        lunarDateText = lunar,
        solarTermName = "Thanh minh",
        dayOffCount = dayOffCount,
        isDayOff = isDayOff,
        daysLeft = daysLeft,
        isPast = daysLeft < 0,
    )

    fun state(): HolidaysState {
        val upcoming = listOf(
            row(LocalDate(2027, 1, 1), "T6", "Tết Dương lịch", null, HolidaySubtitleValue.NONE, "", 24, isDayOff = true),
            row(LocalDate(2027, 1, 30), "T7", "Tết ông Công ông Táo", "tet_ong_tao", HolidaySubtitleValue.LUNAR, "23 tháng Chạp", 53),
            row(LocalDate(2027, 2, 6), "T7", "Tết Nguyên Đán", "tet_nguyen_dan", HolidaySubtitleValue.LUNAR, "mùng 1 tháng Giêng", 60, 5, true),
            row(LocalDate(2027, 4, 5), "T2", "Thanh minh, tảo mộ", "thanh_minh", HolidaySubtitleValue.SOLAR_TERM, "", 118),
        )
        return HolidaysState(
            isLoading = false,
            updatedAt = LocalDate(2026, 12, 1),
            yearsWithoutDayOffData = listOf(2027),
            groups = upcoming.toHolidayGroups(),
            pastRows = listOf(row(LocalDate(2026, 9, 2), "T4", "Quốc khánh", null, HolidaySubtitleValue.NONE, "", -97, isDayOff = true)),
            currentYear = 2026,
        )
    }
}
