package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppCheckRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppChip
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppFoldRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppOptionRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSlider
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppStepIndicator
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppStepper
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppValueRow
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.switchRowTogglesScenario() {
    val changes = mutableListOf<Boolean>()
    val tokens = mutableListOf<HapticToken>()
    setContent {
        Theme(onHaptic = { tokens += it }) {
            AppSwitchRow(
                title = "Rung khi chạm",
                isChecked = false,
                onCheckedChange = { changes += it },
                modifier = Modifier.testTag("row"),
            )
        }
    }

    onNodeWithTag("row")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
        .assertIsOff()
        .performClick()
    assertEquals(listOf(true), changes)
    assertEquals(listOf(HapticToken.TOGGLE), tokens)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.disabledSwitchRowScenario() {
    val changes = mutableListOf<Boolean>()
    setContent {
        Theme {
            AppSwitchRow(
                title = "Âm báo",
                isChecked = true,
                onCheckedChange = { changes += it },
                modifier = Modifier.testTag("row"),
                isEnabled = false,
            )
        }
    }

    onNodeWithTag("row").performClick()
    assertEquals(emptyList(), changes)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.optionRowSelectsScenario() {
    var clicks = 0
    val tokens = mutableListOf<HapticToken>()
    setContent {
        Theme(onHaptic = { tokens += it }) {
            Column {
                AppOptionRow(label = "Sáng", isSelected = true, onClick = {}, modifier = Modifier.testTag("light"))
                AppOptionRow(label = "Tối", isSelected = false, onClick = { clicks++ }, modifier = Modifier.testTag("dark"))
            }
        }
    }

    onNodeWithTag("light")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
        .assertIsSelected()
    onNodeWithTag("dark").performClick()
    assertEquals(1, clicks)
    assertEquals(listOf(HapticToken.TOGGLE), tokens)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.checkRowUnchecksScenario() {
    val changes = mutableListOf<Boolean>()
    setContent {
        Theme {
            AppCheckRow(
                text = "Hoa tươi",
                isChecked = true,
                onCheckedChange = { changes += it },
                modifier = Modifier.testTag("row"),
            )
        }
    }

    onNodeWithTag("row")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
        .assertIsOn()
        .performClick()
    assertEquals(listOf(false), changes)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.stepperRespectsBoundsScenario() {
    var decreases = 0
    var increases = 0
    setContent {
        Theme {
            AppStepper(
                value = "30",
                onDecrease = { decreases++ },
                onIncrease = { increases++ },
                isIncreaseEnabled = false,
            )
        }
    }

    onNodeWithContentDescription("Thêm")
        .assertWidthIsAtLeast(48.dp)
        .assertHeightIsAtLeast(48.dp)
        .performClick()
    onNodeWithContentDescription("Bớt")
        .assertWidthIsAtLeast(48.dp)
        .assertHeightIsAtLeast(48.dp)
        .performClick()
    assertEquals(0, increases)
    assertEquals(1, decreases)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.rowTouchTargetsScenario() {
    setContent {
        Theme {
            Column {
                AppChip(text = "Đúng ngày", isSelected = false, onClick = {}, modifier = Modifier.testTag("chip"))
                AppValueRow(title = "Giờ nhắc", onClick = {}, value = "18:00", modifier = Modifier.testTag("value"))
                AppFoldRow(title = "Lễ vật", isExpanded = false, onToggle = {}, modifier = Modifier.testTag("fold"))
            }
        }
    }

    onNodeWithTag("chip").assertHeightIsAtLeast(48.dp)
    onNodeWithTag("value").assertHeightIsAtLeast(48.dp)
    onNodeWithTag("fold").assertHeightIsAtLeast(48.dp)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.segmentedTabsSelectScenario() {
    val selections = mutableListOf<Int>()
    setContent {
        Theme {
            AppSegmentedTabs(options = listOf("Ngày giỗ", "Sự kiện"), selectedIndex = 0, onSelect = { selections += it })
        }
    }

    onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab) and hasText("Ngày giỗ")).assertIsSelected()
    onNode(hasText("Sự kiện")).performClick()
    assertEquals(listOf(1), selections)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.stepIndicatorDescribesStepScenario() {
    setContent {
        Theme {
            AppStepIndicator(current = 2, total = 4)
        }
    }

    onNodeWithContentDescription("Bước 2 trên 4").assertExists()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.sliderSetsProgressScenario() {
    val values = mutableListOf<Int>()
    setContent {
        Theme {
            AppSlider(
                value = { 70 },
                valueRange = 0..100,
                onValueChange = { values += it },
                contentDescription = "Âm lượng",
                modifier = Modifier.testTag("slider"),
            )
        }
    }

    onNodeWithTag("slider")
        .assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ProgressBarRangeInfo,
                ProgressBarRangeInfo(70f, 0f..100f, 99),
            ),
        )
        .performSemanticsAction(SemanticsActions.SetProgress) { it(40f) }
    assertEquals(listOf(40), values)
}
