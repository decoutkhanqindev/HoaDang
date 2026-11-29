package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDateWheel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSearchField
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSelectField
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextField
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTimeWheel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWheelColumn
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.textFieldReportsTypingScenario() {
    val changes = mutableListOf<String>()
    setContent {
        Theme {
            AppTextField(label = "Họ tên", value = "", onValueChange = { changes += it })
        }
    }

    onNode(hasSetTextAction()).performTextInput("Lan")
    assertEquals("Lan", changes.last())
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.textFieldErrorScenario() {
    var error by mutableStateOf<String?>(null)
    val tokens = mutableListOf<HapticToken>()
    setContent {
        Theme(onHaptic = { tokens += it }) {
            AppTextField(label = "Năm mất", value = "1890", onValueChange = {}, error = error)
        }
    }

    error = "Năm phải từ 1900 tới nay"
    waitForIdle()
    error = "Năm phải từ 1900 tới nay."
    waitForIdle()

    onNode(hasSetTextAction()).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Error))
    assertEquals(listOf(HapticToken.REJECT), tokens)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.searchFieldClearsScenario() {
    var query by mutableStateOf("")
    val changes = mutableListOf<String>()
    setContent {
        Theme {
            AppSearchField(query = query, onQueryChange = { changes += it }, placeholder = "Tìm văn khấn")
        }
    }

    onNodeWithContentDescription("Xoá chữ đã nhập").assertDoesNotExist()

    query = "rằm"
    waitForIdle()
    onNodeWithContentDescription("Xoá chữ đã nhập")
        .assertWidthIsAtLeast(48.dp)
        .assertHeightIsAtLeast(48.dp)
        .performClick()
    assertEquals(listOf(""), changes)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.selectFieldClickScenario() {
    var clicks = 0
    setContent {
        Theme {
            AppSelectField(label = "Nhắc trước", value = "3 ngày", onClick = { clicks++ })
        }
    }

    onNodeWithText("3 ngày").performClick()
    assertEquals(1, clicks)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.dateWheelSemanticsScenario() {
    val selections = mutableListOf<Pair<Int, Int>>()
    setContent {
        Theme {
            AppDateWheel(
                columns = listOf(
                    AppWheelColumn(
                        items = (1..30).map { it.toString() },
                        selectedIndex = 29,
                        label = "Ngày",
                        width = 72.dp,
                        isInvalid = true,
                    ),
                    AppWheelColumn(
                        items = listOf("Giêng", "Hai", "Ba", "Tư", "Năm", "Sáu"),
                        selectedIndex = 1,
                        label = "Tháng",
                        width = 96.dp,
                    ),
                ),
                onSelect = { column, index -> selections += column to index },
            )
        }
    }

    onNodeWithContentDescription("Ngày")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "30, không có"))
    onNodeWithContentDescription("Tháng")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Hai"))
        .performSemanticsAction(SemanticsActions.SetProgress) { it(4f) }
    waitForIdle()
    assertTrue(1 to 4 in selections)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.timeWheelStateScenario() {
    setContent {
        Theme {
            AppTimeWheel(minuteOfDay = 18 * 60 + 5, onMinuteOfDayChange = {})
        }
    }

    onNodeWithContentDescription("Giờ")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "18"))
    onNodeWithContentDescription("Phút")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "05"))
}
