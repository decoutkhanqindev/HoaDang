package com.decoutkhanqindev.hoadang.feature.calendar

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveDayItemsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveUpcomingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveAnniversariesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.ObserveDayAnniversariesUseCase
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.CalendarContent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.CalendarViewModel
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.time.Clock
import kotlin.time.Instant

private class FixedClock(private val instant: Instant) : Clock {
    override fun now(): Instant = instant
}

private fun calendarViewModel(): CalendarViewModel {
    val calendar = FakeCalendarRepository()
    val content = FakeContentRepository()
    val deceased = FakeDeceasedRepository(
        listOf(
            Deceased(
                id = 1,
                fullName = "Nguyễn Thị Lan",
                relation = Relation.PATERNAL_GRANDMOTHER,
                customRelation = null,
                deathDate = LunarDate(8, 11, 1998, false),
                photoPath = null,
                note = null,
                reminder = AnniversaryReminder(),
            ),
        ),
    )
    val events = FakePersonalEventRepository()
    val occasions = FakeOccasionRepository()
    return CalendarViewModel(
        observeMonthGridUseCase = ObserveMonthGridUseCase(calendar, deceased, occasions, content),
        getCalendarDayUseCase = GetCalendarDayUseCase(calendar, content),
        observeDayItemsUseCase = ObserveDayItemsUseCase(deceased, events, occasions, content),
        observeDayAnniversariesUseCase = ObserveDayAnniversariesUseCase(deceased, content),
        observeUpcomingUseCase = ObserveUpcomingUseCase(deceased, events, occasions, content),
        observeAnniversariesUseCase = ObserveAnniversariesUseCase(deceased, content),
        portraitManager = FakePortraitManager(),
        analytics = FakeAnalytics(),
        clock = FixedClock(LocalDateTime.parse("2026-12-08T06:30").toInstant(TimeZone.UTC)),
        timeZone = { TimeZone.UTC },
    )
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showCalendar() {
    val viewModel = calendarViewModel()
    setContent {
        Theme {
            val state by viewModel.state.collectAsState()
            CalendarContent(state = state, onIntent = viewModel::onIntent)
        }
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.swipeTwiceThenTodayScenario() {
    showCalendar()
    onNode(hasText("Tháng Mười Hai")).assertExists()

    swipeAt("Thứ Tư 16 tháng 12")
    onNode(hasText("Tháng Một")).assertExists()
    swipeAt("Thứ Năm 14 tháng 1")
    onNode(hasText("Tháng Hai")).assertExists()

    onNode(hasText("Hôm nay") and hasClickAction()).performClick()
    waitForIdle()

    onNode(hasText("Tháng Mười Hai")).assertExists()
    onNode(hasText("THỨ BA"), useUnmergedTree = true).assertExists()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.swipeAt(cellDescription: String) {
    val y = onNode(hasContentDescription(cellDescription, substring = true)).fetchSemanticsNode().boundsInRoot.center.y
    onRoot().performTouchInput {
        swipe(start = Offset(width * 0.85f, y), end = Offset(width * 0.15f, y), durationMillis = 300)
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.anniversaryCellReadsOneSentenceScenario() {
    showCalendar()

    onNode(hasContentDescription("Thứ Tư 16 tháng 12, 8 tháng 11 âm, có ngày giỗ")).assertExists()
    onNode(hasContentDescription("Thứ Ba 8 tháng 12, 30 tháng 10 âm, hôm nay")).assertExists()
}
