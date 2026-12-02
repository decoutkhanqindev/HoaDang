package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.model.MonthCell
import com.decoutkhanqindev.hoadang.core.domain.model.MonthGrid
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.AnniversaryKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.DayItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.LunarMonthUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.MemorialCardUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.RelationValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.StubSubtitleUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.UpcomingStubKindValue
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.UpcomingStubUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toDayStubUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.toMonthGridUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarMonthState
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.state.CalendarState
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus

internal object CalendarPreviewData {
    private val today = LocalDate(2026, 12, 8)
    private val anniversaryDay = LocalDate(2026, 12, 16)

    fun monthState(year: Int = 2026, month: Int = 12): CalendarState {
        val selected = if (year == today.year && month == 12) today else LocalDate(year, month, 1)
        return CalendarState(
            isLoading = false,
            month = CalendarMonthState(
                today = today,
                displayYear = year,
                displayMonth = month,
                selectedDate = selected,
                grid = monthGrid(year, month).toMonthGridUiModel(selected).copy(
                    lunarMonths = listOf(
                        LunarMonthUiModel(shortName = "${month - 2}", monthName = "tháng ${month - 2}", yearCanChi = "Bính Ngọ"),
                        LunarMonthUiModel(shortName = "${month - 1}", monthName = "tháng ${month - 1}", yearCanChi = "Bính Ngọ"),
                    ),
                ),
                selectedDay = LunarCalendar.dayOf(selected).toDayStubUiModel(StubSubtitleUiModel.Tomorrow("mùng 1 tháng 11")),
                nearestItem = UpcomingStubUiModel(
                    kind = UpcomingStubKindValue.ANNIVERSARY,
                    targetId = 1,
                    date = anniversaryDay,
                    weekdayName = "Thứ Tư",
                    day = 16,
                    month = 12,
                    relation = RelationValue.PATERNAL_GRANDMOTHER,
                    customRelation = null,
                    title = "Nguyễn Thị Lan",
                    daysLeft = 8,
                    lunarDateText = "8 tháng 11",
                    anniversaryKind = AnniversaryKindValue.REGULAR,
                ),
            ),
        )
    }

    fun memorialDayState(fullName: String = "Nguyễn Thị Lan"): CalendarState {
        val state = monthState()
        return state.copy(
            month = state.month.copy(
                selectedDate = anniversaryDay,
                grid = state.month.grid?.withSelected(anniversaryDay),
                selectedDay = LunarCalendar.dayOf(anniversaryDay)
                    .toDayStubUiModel(StubSubtitleUiModel.DaysFromToday(8, "Đại tuyết")),
                dayItems = listOf(
                    DayItemUiModel.Memorial(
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
                    ),
                ),
            ),
        )
    }

    private fun monthGrid(year: Int, month: Int): MonthGrid {
        val first = LocalDate(year, month, 1)
        val last = first.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
        val start = first.minus(first.dayOfWeek.isoDayNumber - 1, DateTimeUnit.DAY)
        val end = last.plus(7 - last.dayOfWeek.isoDayNumber, DateTimeUnit.DAY)
        val cells = generateSequence(start) { it.plus(1, DateTimeUnit.DAY) }
            .takeWhile { it <= end }
            .map { date ->
                MonthCell(
                    day = LunarCalendar.dayOf(date),
                    isInMonth = date.month == first.month,
                    isToday = date == today,
                    hasAnniversary = date == anniversaryDay,
                    hasOccasion = false,
                    isDayOff = false,
                )
            }
            .toList()
        return MonthGrid(year = year, month = month, weeks = cells.size / 7, cells = cells, lunarMonths = emptyList())
    }
}
