@file:OptIn(ExperimentalTestApi::class)

package com.decoutkhanqindev.hoadang.feature.sutra

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.model.SutraDetailUiModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.SutraContent
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state.SutraIntent
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state.SutraState
import kotlin.test.assertEquals

fun ComposeUiTest.readButtonStaysOnScreenScenario() {
    val intents = mutableListOf<SutraIntent>()
    setContent {
        Theme(motionLevel = MotionLevel.MINIMAL) {
            SutraContent(
                state = SutraState(
                    isLoading = false,
                    detail = SutraDetailUiModel(
                        sutraId = "kinh_dai",
                        categoryName = "Kinh",
                        title = "Kinh mẫu dài",
                        minutes = 49,
                        intro = "Giới thiệu mẫu",
                        translator = "Người dịch mẫu",
                        reviewer = "Người duyệt mẫu",
                        contentVersion = "0.1.0",
                        contentDate = null,
                        parts = (1..39).map { "Phần mẫu $it" },
                    ),
                ),
                onIntent = { intents += it },
            )
        }
    }

    onNodeWithText("Phần mẫu 39").assertIsNotDisplayed()
    onNodeWithText("Đọc").assertIsDisplayed().performClick()
    assertEquals(listOf<SutraIntent>(SutraIntent.NavigateToReader), intents)
}
