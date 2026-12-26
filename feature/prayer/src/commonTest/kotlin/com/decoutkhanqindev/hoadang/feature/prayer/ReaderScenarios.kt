@file:OptIn(ExperimentalTestApi::class)

package com.decoutkhanqindev.hoadang.feature.prayer

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadableHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadablePartUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.ReaderContent
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderChromeState
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderState
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderTocState

private fun longReaderState() = ReaderState(
    isLoading = false,
    header = ReadableHeaderUiModel(title = "Bài mẫu", code = "MAU-05", contentVersion = "0.1.0"),
    parts = (0 until 39).map { part ->
        ReadablePartUiModel(
            index = part,
            title = "Phần mẫu ${part + 1}",
            paragraphs = (1..6).map { "Đoạn mẫu $it của phần ${part + 1} ".repeat(12) },
        )
    },
)

fun ComposeUiTest.jumpToPartScenario() {
    setContent {
        Theme(motionLevel = MotionLevel.MINIMAL) {
            ReaderContent(
                state = longReaderState().copy(reader = ReaderChromeState(scrollTarget = ReadingPositionUiModel.partStart(7))),
                onIntent = {},
            )
        }
    }

    onNodeWithText("Phần mẫu 8").assertIsDisplayed()
    onNodeWithText("phần 8/39").assertIsDisplayed()
}

fun ComposeUiTest.tocOpensAtCurrentPartScenario() {
    setContent {
        Theme(motionLevel = MotionLevel.MINIMAL) {
            ReaderContent(
                state = longReaderState().copy(
                    position = ReadingPositionUiModel.partStart(29),
                    toc = ReaderTocState(showToc = true),
                ),
                onIntent = {},
            )
        }
    }

    onNodeWithText("đang đọc", substring = true).assertIsDisplayed()
}
