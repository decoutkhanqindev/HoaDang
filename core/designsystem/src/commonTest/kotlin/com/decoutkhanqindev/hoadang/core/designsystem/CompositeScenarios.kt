package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDayLeaf
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMemorialCard
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMonthGrid
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMonthGridCell
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderLineSpacing
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderPage
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderPart
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTieTag
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWidgetHowTo
import com.decoutkhanqindev.hoadang.core.designsystem.motion.rememberFrameClock
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_mo
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private fun hourLabels(): List<String> = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")

private fun monthCells(): List<AppMonthGridCell> = (0 until 35).map { index ->
    AppMonthGridCell(
        primary = (index + 1).toString(),
        secondary = (index + 2).toString(),
        isSecondaryAccent = false,
        isInMonth = true,
        isSunday = index % 7 == 6,
        isFullMoon = false,
        isNewMoon = false,
        hasOccasion = false,
        hasAnniversary = false,
        isDayOff = false,
        contentDescription = "Ngày ${index + 1}",
    )
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.monthGridSelectsScenario() {
    val selections = mutableListOf<Int>()
    val tokens = mutableListOf<HapticToken>()
    setContent {
        Theme(onHaptic = { tokens += it }) {
            AppMonthGrid(cells = monthCells(), selectedIndex = 7, onSelect = { selections += it })
        }
    }

    onNodeWithContentDescription("Ngày 8")
        .assertIsSelected()
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
    onNodeWithContentDescription("Ngày 23")
        .assertIsNotSelected()
        .assertHeightIsAtLeast(48.dp)
        .assertWidthIsAtLeast(44.dp)
        .performClick()
    assertEquals(listOf(22), selections)
    assertEquals(listOf(HapticToken.TOGGLE), tokens)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.dayLeafReadsOneSentenceScenario() {
    var pickCount = 0
    setContent {
        Theme {
            AppDayLeaf(
                weekday = "Thứ Ba",
                monthYear = "Tháng 12 · 2026",
                solarDay = "8",
                sealLabel = "ÂM LỊCH",
                lunarDay = "30",
                lunarMonth = "tháng 10",
                lunarYear = "năm Bính Ngọ",
                dayCanChi = "Bính Thìn",
                monthCanChi = "Kỷ Hợi",
                solarTerm = "Đại tuyết",
                hourLabels = hourLabels(),
                goodHourIndexes = setOf(2, 4),
                currentHourIndex = null,
                contentDescription = "Thứ Ba, 8 tháng 12 năm 2026",
                onSolarDayClick = { pickCount++ },
            )
        }
    }

    onNodeWithContentDescription("Thứ Ba, 8 tháng 12 năm 2026").assertExists()
    onAllNodesWithText("Bính Thìn").assertCountEquals(0)
    onNodeWithContentDescription("Giờ hoàng đạo: Dần, Thìn").assertExists()
    onNodeWithContentDescription("Chọn ngày khác")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        .performClick()
    assertEquals(1, pickCount)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.dayLeafWithoutHoursScenario() {
    setContent {
        Theme {
            AppDayLeaf(
                weekday = "Thứ Ba",
                monthYear = "Tháng 12 · 2026",
                solarDay = "8",
                sealLabel = "ÂM LỊCH",
                lunarDay = "30",
                lunarMonth = "tháng 10",
                lunarYear = "năm Bính Ngọ",
                dayCanChi = "Bính Thìn",
                monthCanChi = "Kỷ Hợi",
                solarTerm = "Đại tuyết",
                hourLabels = hourLabels(),
                goodHourIndexes = null,
                currentHourIndex = null,
                contentDescription = "Thứ Ba, 8 tháng 12 năm 2026",
            )
        }
    }

    onAllNodesWithContentDescription("Giờ hoàng đạo", substring = true).assertCountEquals(0)
    onAllNodesWithContentDescription("Chọn ngày khác").assertCountEquals(0)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.memorialCardIsOneButtonScenario() {
    var clicks = 0
    setContent {
        Theme {
            AppMemorialCard(
                relationLabel = "Bà nội",
                fullName = "Nguyễn Thị Lan",
                dateLine = "8/11 âm · Thứ Tư 16/12",
                kindLine = "Giỗ thường · năm thứ 28",
                daysLeft = 8,
                photo = null,
                contentDescription = "Ngày giỗ Bà nội, còn 8 ngày",
                onClick = { clicks++ },
            )
        }
    }

    onNodeWithContentDescription("Ngày giỗ Bà nội, còn 8 ngày")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick))
        .assertHeightIsAtLeast(48.dp)
        .performClick()
    onAllNodesWithText("Nguyễn Thị Lan").assertCountEquals(0)
    assertEquals(1, clicks)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.tieTagClickScenario() {
    var clicks = 0
    setContent {
        Theme {
            AppTieTag(
                icon = Res.drawable.ic_hd_mo,
                text = "Gõ mõ",
                onClick = { clicks++ },
                modifier = Modifier.testTag("tag"),
            )
        }
    }

    onNodeWithText("Gõ mõ")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        .assertHeightIsAtLeast(48.dp)
        .performClick()
    assertEquals(1, clicks)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.readerPageHeadingScenario() {
    setContent {
        Theme {
            AppReaderPage(
                parts = listOf(
                    AppReaderPart(
                        id = "p1",
                        eyebrow = "PHẦN 1/2",
                        title = "Phần mẫu 1",
                        paragraphs = listOf(AnnotatedString("Đoạn mẫu 1"), AnnotatedString("Đoạn mẫu 2")),
                    ),
                ),
                fontStep = 2,
                lineSpacing = AppReaderLineSpacing.WIDE,
                background = AppReaderBackground.IVORY,
                progress = { 0.5f },
                progressLabel = "phần 1/2",
                listState = rememberLazyListState(),
            )
        }
    }

    onNodeWithText("Phần mẫu 1").assert(isHeading())
    onNodeWithText("Đoạn mẫu 2").assertExists()
    onNodeWithText("phần 1/2").assertExists()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.widgetHowToTabsScenario() {
    val selections = mutableListOf<Int>()
    setContent {
        Theme {
            AppWidgetHowTo(
                selectedIndex = 0,
                onSelect = { selections += it },
                steps = listOf("Bước mẫu một", "Bước mẫu hai"),
            )
        }
    }

    onNodeWithText("Android").assertIsSelected()
    onNodeWithText("iPhone")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        .performClick()
    onNodeWithText("Bước mẫu hai", substring = true).assertExists()
    assertEquals(listOf(1), selections)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.frameClockRunsOnlyWhileRunningScenario() {
    var isRunning by mutableStateOf(true)
    val frames = mutableListOf<Float>()
    mainClock.autoAdvance = false
    setContent {
        Theme {
            rememberFrameClock(isRunning = isRunning, onFrame = { frames += it })
        }
    }

    mainClock.advanceTimeBy(200)
    val whileRunning = frames.size
    isRunning = false
    mainClock.advanceTimeByFrame()
    mainClock.advanceTimeByFrame()
    val afterStop = frames.size
    mainClock.advanceTimeBy(200)

    assertTrue(whileRunning >= 5)
    assertTrue(frames.all { it > 0f && it < 0.05f })
    assertEquals(afterStop, frames.size)
}
