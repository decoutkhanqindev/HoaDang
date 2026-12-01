package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDatePickerSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppLunarDateSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMonthGridCell
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderLineSpacing
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderSettingsSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReminderSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHostState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSoundOption
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSoundPickerSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppStepper
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWheelColumn
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppSheetHost
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private fun lunarColumns(isInvalid: Boolean): List<AppWheelColumn> = listOf(
    AppWheelColumn(items = (1..30).map { it.toString() }, selectedIndex = 29, label = "Ngày", width = 60.dp, isInvalid = isInvalid),
    AppWheelColumn(items = (1..12).map { "tháng $it" }, selectedIndex = 10, label = "Tháng", width = 116.dp),
)

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.lunarSheetBlocksInvalidDateScenario() {
    var error by mutableStateOf<String?>(null)
    var confirms = 0
    val tokens = mutableListOf<HapticToken>()
    setContent {
        Theme(onHaptic = { tokens += it }) {
            AppLunarDateSheet(
                isVisible = true,
                title = "Ngày mất (âm lịch)",
                columns = lunarColumns(isInvalid = error != null),
                onSelect = { _, _ -> },
                resultText = "Dương lịch: Thứ Bảy, 26/12/1998",
                errorText = error,
                onConfirm = { confirms++ },
                onDismiss = {},
                isLeapMonth = false,
                leapNote = "Năm mẫu không có tháng nhuận",
                isLeapEnabled = false,
            )
        }
    }

    onNodeWithText("Xong").assertIsEnabled().performClick()
    assertEquals(1, confirms)

    error = "Tháng 11 chỉ có 29 ngày"
    waitForIdle()

    onNodeWithText("Xong").assertIsNotEnabled().performClick()
    onNodeWithText("Tháng 11 chỉ có 29 ngày").assertExists()
    onNodeWithText("Tháng nhuận").assertExists()
    assertEquals(1, confirms)
    assertEquals(listOf(HapticToken.REJECT), tokens)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.reminderSheetDaysScenario() {
    val days = mutableListOf<Int>()
    setContent {
        Theme {
            AppReminderSheet(
                isVisible = true,
                title = "Nhắc ngày giỗ",
                daysBefore = 30,
                onDaysChange = { days += it },
                minuteOfDay = 9 * 60,
                timeLabel = "9:00 sáng",
                onMinuteOfDayChange = {},
                summary = null,
                onConfirm = {},
                onDismiss = {},
            )
        }
    }

    onNodeWithContentDescription("Trước 30 ngày").assertIsSelected()
    onNodeWithContentDescription("Trước 7 ngày").performClick()
    onNodeWithContentDescription("Thêm").assertIsNotEnabled()
    onNodeWithContentDescription("Bớt").performClick()
    onAllNodesWithContentDescription("Nhắc thêm chiều hôm trước", substring = true).assertCountEquals(0)
    onAllNodesWithContentDescription("Giờ").assertCountEquals(0)
    onNodeWithContentDescription("Giờ nhắc").performClick()
    waitForIdle()
    onNodeWithContentDescription("Giờ").assertExists()
    assertEquals(listOf(7, 29), days)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.stepperRepeatsWhileHeldScenario() {
    var value by mutableStateOf(1)
    setContent {
        Theme {
            AppStepper(
                value = value.toString(),
                onDecrease = { value-- },
                onIncrease = { value++ },
            )
        }
    }

    mainClock.autoAdvance = false
    onNodeWithContentDescription("Thêm").performTouchInput { down(center) }
    mainClock.advanceTimeBy(650)
    onNodeWithContentDescription("Thêm").performTouchInput { up() }
    mainClock.advanceTimeBy(400)
    mainClock.autoAdvance = true
    waitForIdle()

    assertEquals(5, value)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.soundPickerPreviewScenario() {
    val selected = mutableListOf<String>()
    val previewed = mutableListOf<String>()
    setContent {
        Theme {
            AppSoundPickerSheet(
                isVisible = true,
                title = "Tiếng chuông bắt đầu",
                options = listOf(
                    AppSoundOption(id = "family", name = "Chuông gia đình", description = "Ấm, ngân vừa"),
                    AppSoundOption(id = "temple", name = "Chuông chùa", description = null),
                ),
                selectedId = "family",
                onSelect = { selected += it },
                onPreview = { previewed += it },
                onDismiss = {},
            )
        }
    }

    onNodeWithContentDescription("Nghe thử Chuông chùa")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        .performClick()
    onNodeWithText("Chuông chùa")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
        .performClick()
    assertEquals(listOf("temple"), previewed)
    assertEquals(listOf("temple"), selected)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.readerSettingsBackgroundScenario() {
    val backgrounds = mutableListOf<AppReaderBackground>()
    val spacings = mutableListOf<AppReaderLineSpacing>()
    setContent {
        Theme {
            AppReaderSettingsSheet(
                isVisible = true,
                fontStep = 2,
                background = AppReaderBackground.LIGHT,
                lineSpacing = AppReaderLineSpacing.WIDE,
                isKeepScreenOn = true,
                onFontStepChange = {},
                onBackgroundSelect = { backgrounds += it },
                onLineSpacingSelect = { spacings += it },
                onKeepScreenOnChange = {},
                onDismiss = {},
            )
        }
    }

    onNodeWithText("Sáng").assertIsSelected()
    onNodeWithText("Ngà")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
        .performClick()
    onNodeWithText("Rất rộng").performClick()
    onNodeWithContentDescription("Cỡ chữ").assertExists()
    assertEquals(listOf(AppReaderBackground.IVORY), backgrounds)
    assertEquals(listOf(AppReaderLineSpacing.EXTRA_WIDE), spacings)
}

private fun pickerCells(month: Int): List<AppMonthGridCell> = (1..35).map { day ->
    AppMonthGridCell(
        primary = day.toString(),
        secondary = "",
        isSecondaryAccent = false,
        isInMonth = day <= 30,
        isSunday = day % 7 == 0,
        isFullMoon = false,
        isNewMoon = false,
        hasOccasion = false,
        hasAnniversary = false,
        isDayOff = false,
        contentDescription = "Ngày $day tháng $month",
    )
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.sheetClosesOnlyPastTheDragThresholdScenario() {
    var dismissals = 0
    val tokens = mutableListOf<HapticToken>()
    setContent {
        Theme(onHaptic = { tokens += it }) {
            AppSheet(isVisible = true, onDismissRequest = { dismissals++ }) {
                BasicText(text = "Nội dung sheet", modifier = Modifier.height(240.dp))
            }
        }
    }

    onNodeWithText("Nội dung sheet").performTouchInput {
        swipeDown(startY = top + 10f, endY = top + 40f, durationMillis = 1_000)
    }
    waitForIdle()
    assertEquals(0, dismissals)
    assertEquals(emptyList(), tokens)

    onNodeWithText("Nội dung sheet").performTouchInput {
        swipeDown(startY = top + 10f, endY = bottom, durationMillis = 1_000)
    }
    waitForIdle()
    assertEquals(1, dismissals)
    assertEquals(listOf(HapticToken.THRESHOLD), tokens)

    onNodeWithContentDescription("Đóng").performClick()
    assertEquals(2, dismissals)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.sheetHostShowsTheSheetAndClosesTheTopOneScenario() {
    val host = AppSheetHostState()
    var dismissals = 0
    setContent {
        Theme {
            CompositionLocalProvider(LocalAppSheetHost provides host) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AppSheet(isVisible = true, onDismissRequest = { dismissals++ }) {
                        BasicText(text = "Sheet ở gốc")
                    }
                    AppSheetHost(state = host)
                }
            }
        }
    }

    onNodeWithText("Sheet ở gốc").assertExists()
    assertTrue(host.hasOpenSheet)
    host.dismissTopSheet()
    assertEquals(1, dismissals)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.datePickerSwipesMonthsPastThresholdScenario() {
    var month by mutableStateOf(12)
    var nexts = 0
    var previouses = 0
    setContent {
        Theme {
            AppDatePickerSheet(
                isVisible = true,
                isLunar = false,
                onModeChange = {},
                monthTitle = "Tháng $month",
                monthSubtitle = "",
                cells = pickerCells(month),
                selectedIndex = 0,
                onSelect = {},
                selectedLine = "",
                onPreviousMonth = {
                    previouses++
                    month--
                },
                onNextMonth = {
                    nexts++
                    month++
                },
                onToday = {},
                onConfirm = {},
                onDismiss = {},
            )
        }
    }

    onNodeWithContentDescription("Ngày 18 tháng 12").performTouchInput {
        swipeLeft(startX = right, endX = right - 4f, durationMillis = 1_000)
    }
    waitForIdle()
    assertEquals(0, nexts)

    onNodeWithContentDescription("Ngày 18 tháng 12").performTouchInput {
        swipeLeft(startX = centerX + width * 2.5f, endX = centerX - width * 2.5f, durationMillis = 1_000)
    }
    waitForIdle()
    assertEquals(1, nexts)
    onNodeWithText("Tháng 13").assertExists()
    onNodeWithContentDescription("Ngày 18 tháng 13").assertExists()

    onNodeWithContentDescription("Ngày 18 tháng 13").performTouchInput {
        swipeRight(startX = centerX - width * 2.5f, endX = centerX + width * 2.5f, durationMillis = 1_000)
    }
    waitForIdle()
    assertEquals(1, previouses)
}
