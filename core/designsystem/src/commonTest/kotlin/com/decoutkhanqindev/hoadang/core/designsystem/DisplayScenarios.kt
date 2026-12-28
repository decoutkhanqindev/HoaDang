package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDateStub
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppEmptyState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppHourDial
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppLottie
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppMiniLeaf
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPortraitFrame
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_lantern
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.hourDialDescribesHoursScenario() {
    setContent {
        Theme {
            AppHourDial(
                labels = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"),
                goodHourIndexes = setOf(9, 0, 6, 1, 8, 3),
                currentHourIndex = 3,
            )
        }
    }

    onNodeWithContentDescription("Giờ hoàng đạo: Tý, Sửu, Mão, Ngọ, Thân, Dậu; giờ đang tới: Mão").assertIsDisplayed()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.dateStubIsOneButtonScenario() {
    var clicks = 0
    setContent {
        Theme {
            AppDateStub(
                weekday = "THỨ TƯ",
                day = "23",
                month = "Tháng 12",
                title = "Giỗ ông nội",
                subtitle = "Còn 12 ngày",
                onClick = { clicks++ },
                modifier = Modifier.testTag("stub"),
            )
        }
    }

    onNodeWithTag("stub")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("thứ tư 23 tháng 12, Giỗ ông nội, Còn 12 ngày")))
        .assert(hasClickAction())
        .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
        .assertHeightIsAtLeast(48.dp)
        .performClick()
    assertEquals(1, clicks)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.portraitFrameClickScenario() {
    var clicks = 0
    setContent {
        Theme {
            Column {
                AppPortraitFrame(size = 56.dp, photo = null, onClick = { clicks++ }, contentDescription = "Chọn ảnh")
                AppPortraitFrame(size = 56.dp, photo = null, modifier = Modifier.testTag("decorative"))
            }
        }
    }

    onNodeWithContentDescription("Chọn ảnh")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        .performClick()
    assertEquals(1, clicks)
    onNodeWithTag("decorative").assert(hasClickAction().not())
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.emptyStateHeadingScenario() {
    setContent {
        Theme {
            AppEmptyState(title = "Chưa có ngày giỗ", text = "Thêm người thân để app nhắc trước ngày giỗ.")
        }
    }

    onNode(hasText("Chưa có ngày giỗ") and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).assertIsDisplayed()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.lottieFallbackScenario() {
    setContent {
        Theme {
            AppLottie(composition = null, progress = { 1f }, fallback = Res.drawable.hd_lantern, contentDescription = "Hoa sen")
        }
    }

    onNodeWithContentDescription("Hoa sen").assertIsDisplayed()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.miniLeafKeepsItsStripLowInATallBoxScenario() {
    setContent {
        Theme {
            Box(modifier = Modifier.height(276.dp)) {
                AppMiniLeaf(
                    weekday = "THỨ BA",
                    monthYear = "12 · 2026",
                    solarDay = "8",
                    lunarDate = "30 tháng 10",
                    lunarYear = "năm Bính Ngọ",
                )
            }
        }
    }

    val strip = onNodeWithText("THỨ BA").getUnclippedBoundsInRoot()
    assertTrue(strip.bottom < 40.dp, "strip text ends at ${strip.bottom}")
    onNodeWithText("năm Bính Ngọ").assertIsDisplayed()
}
