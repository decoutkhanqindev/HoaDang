package com.decoutkhanqindev.hoadang.feature.today

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetLunarMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveDayItemsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveUpcomingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.HideReminderCardUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveAppShellSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.TodayContent
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.TodayViewModel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant

private class FixedClock(private val instant: Instant) : Clock {
    override fun now(): Instant = instant
}

private fun todayViewModel(
    analytics: FakeAnalytics,
    permission: PermissionStatus = PermissionStatus.GRANTED,
): TodayViewModel {
    val calendar = FakeCalendarRepository()
    val content = FakeContentRepository()
    val deceased = FakeDeceasedRepository()
    val events = FakePersonalEventRepository()
    val occasions = FakeOccasionRepository()
    val appShell = FakeAppShellSettingsRepository()
    val reminders = FakeReminderSettingsRepository()
    return TodayViewModel(
        getCalendarDayUseCase = GetCalendarDayUseCase(calendar, content),
        observeUpcomingUseCase = ObserveUpcomingUseCase(deceased, events, occasions, content),
        observeDayItemsUseCase = ObserveDayItemsUseCase(deceased, events, occasions, content),
        observeMonthGridUseCase = ObserveMonthGridUseCase(calendar, deceased, occasions, content),
        getLunarMonthGridUseCase = GetLunarMonthGridUseCase(calendar),
        observeAppShellSettingsUseCase = ObserveAppShellSettingsUseCase(appShell),
        hideReminderCardUseCase = HideReminderCardUseCase(appShell),
        observeReminderSettingsUseCase = ObserveReminderSettingsUseCase(reminders),
        permissionManager = FakePermissionManager(permission),
        analytics = analytics,
        clock = FixedClock(LocalDateTime.parse("2026-12-08T08:00").toInstant(TimeZone.UTC)),
        timeZone = { TimeZone.UTC },
    )
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showToday(viewModel: TodayViewModel) {
    setContent {
        Theme(isDark = false) {
            val state by viewModel.state.collectAsState()
            TodayContent(state = state, onIntent = viewModel::onIntent)
        }
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.swipeLeafLeft(weekday: String) {
    onNode(hasContentDescription(weekday, substring = true)).performTouchInput {
        swipeLeft(startX = right * 0.9f, endX = right * 0.1f)
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.swipeTwiceThenTodayScenario() {
    val analytics = FakeAnalytics()
    showToday(todayViewModel(analytics))

    swipeLeafLeft("Thứ Ba, 8 tháng 12 năm 2026")
    swipeLeafLeft("Thứ Tư, 9 tháng 12 năm 2026")

    onNode(hasContentDescription("Thứ Năm, 10 tháng 12 năm 2026", substring = true)).assertExists()
    onNodeWithText("10 tháng 12").assertExists()

    onNode(hasText("Hôm nay") and hasClickAction()).performClick()
    waitForIdle()

    onNode(hasContentDescription("Thứ Ba, 8 tháng 12 năm 2026", substring = true)).assertExists()
    onNodeWithText("Hôm nay").assertExists()
    assertEquals(
        listOf(
            "day_view" to mapOf<String, Any?>("source" to "swipe", "offset_days" to 1),
            "day_view" to mapOf<String, Any?>("source" to "swipe", "offset_days" to 2),
            "day_view" to mapOf<String, Any?>("source" to "today", "offset_days" to 0),
        ),
        analytics.events,
    )
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.pickDayFromSheetScenario() {
    val analytics = FakeAnalytics()
    showToday(todayViewModel(analytics))

    onNode(hasContentDescription("Chọn ngày khác")).performClick()
    waitForIdle()
    onNode(hasContentDescription("Thứ Tư 23 tháng 12, rằm tháng 11")).performClick()
    onNodeWithText("Thứ Tư, 23/12/2026 · rằm tháng 11, Bính Ngọ").assertExists()
    onNodeWithText("Xem ngày này").performScrollTo().performClick()
    waitForIdle()

    onNode(hasContentDescription("Thứ Tư, 23 tháng 12 năm 2026", substring = true)).assertExists()
    onNodeWithText("23 tháng 12").assertExists()
    assertEquals(
        listOf("day_view" to mapOf<String, Any?>("source" to "picker", "offset_days" to 15)),
        analytics.events,
    )
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.leafReadsAsOneSentenceScenario() {
    showToday(todayViewModel(FakeAnalytics()))

    onNode(
        hasContentDescription(
            "Thứ Ba, 8 tháng 12 năm 2026. Âm lịch 30 tháng 10 năm Bính Ngọ. Ngày Bính Thìn, tháng Kỷ Hợi, tiết Đại tuyết.",
        ),
    ).assertExists()
    assertEquals(0, onAllNodesWithText("Bính Thìn").fetchSemanticsNodes().size)
    assertEquals(0, onAllNodesWithText("8").fetchSemanticsNodes().size)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.hideReminderCardScenario() {
    showToday(todayViewModel(FakeAnalytics(), permission = PermissionStatus.DENIED))

    onNodeWithText("Nhắc mùng 1, rằm đang tắt").performScrollTo().assertExists()
    onNode(hasText("Bật nhắc") and hasClickAction()).assertExists()

    onNode(hasText("Ẩn") and hasClickAction()).performScrollTo().performClick()
    waitForIdle()

    onNodeWithText("Nhắc mùng 1, rằm đang tắt").assertDoesNotExist()
}
