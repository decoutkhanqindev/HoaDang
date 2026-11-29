package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppBottomBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppBottomBarItem
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToast
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_left
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_calendar
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_practice
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_rites
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_today
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.enabledPrimaryButtonScenario() {
    var clickCount = 0
    setContent {
        Theme {
            AppPrimaryButton(
                text = "Lưu",
                onClick = { clickCount++ },
                modifier = Modifier.testTag("primaryButton"),
                isEnabled = true,
            )
        }
    }

    onNodeWithTag("primaryButton")
        .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        .performClick()
    assertEquals(1, clickCount)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.disabledPrimaryButtonScenario() {
    var clickCount = 0
    setContent {
        Theme {
            AppPrimaryButton(
                text = "Lưu",
                onClick = { clickCount++ },
                modifier = Modifier.testTag("primaryButton"),
                isEnabled = false,
            )
        }
    }

    onNodeWithTag("primaryButton")
        .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Disabled))
        .performClick()
    assertEquals(0, clickCount)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.loadingPrimaryButtonScenario() {
    var clickCount = 0
    setContent {
        Theme {
            AppPrimaryButton(
                text = "Lưu",
                onClick = { clickCount++ },
                modifier = Modifier.testTag("primaryButton"),
                isLoading = true,
            )
        }
    }

    onNodeWithTag("primaryButton").performClick()
    assertEquals(0, clickCount)
    onNodeWithContentDescription("Đang xử lý").assertIsDisplayed()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.iconButtonTouchTargetScenario() {
    setContent {
        Theme {
            AppIconButton(
                icon = Res.drawable.ic_caret_left,
                contentDescription = "Quay lại",
                onClick = {},
                modifier = Modifier.testTag("iconButton"),
            )
        }
    }

    onNodeWithTag("iconButton")
        .assertWidthIsAtLeast(48.dp)
        .assertHeightIsAtLeast(48.dp)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.textButtonTouchTargetScenario() {
    setContent {
        Theme {
            AppTextButton(
                text = "Huỷ",
                onClick = {},
                modifier = Modifier.testTag("textButton"),
            )
        }
    }

    onNodeWithTag("textButton").assertHeightIsAtLeast(48.dp)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.bottomBarShowsEveryTabLabelScenario() {
    setContent {
        Theme {
            AppBottomBar(
                items = bottomBarItems(),
                selectedIndex = 2,
                onSelect = {},
            )
        }
    }

    onNodeWithText("Hôm nay").assertIsDisplayed()
    onNodeWithText("Lịch").assertIsDisplayed()
    onNodeWithText("Lễ Việt").assertIsDisplayed()
    onNodeWithText("Tu tập").assertIsDisplayed()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.bottomBarSelectionScenario() {
    setContent {
        Theme {
            AppBottomBar(
                items = bottomBarItems(),
                selectedIndex = 2,
                onSelect = {},
            )
        }
    }

    onNodeWithText("Lễ Việt").assertIsSelected()
    onNodeWithText("Hôm nay").assertIsNotSelected()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.bottomBarTabCountScenario() {
    setContent {
        Theme {
            AppBottomBar(
                items = bottomBarItems(),
                selectedIndex = 2,
                onSelect = {},
            )
        }
    }

    onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        .assertCountEquals(4)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.bottomBarTapScenario() {
    var tapped = -1
    setContent {
        Theme {
            AppBottomBar(
                items = bottomBarItems(),
                selectedIndex = 2,
                onSelect = { tapped = it },
            )
        }
    }

    onNodeWithText("Tu tập").performClick()
    assertEquals(3, tapped)
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.topBarBackScenario() {
    var backPressed = false
    setContent {
        Theme {
            AppTopBar(
                title = "Cài đặt",
                onNavigateBack = { backPressed = true },
            )
        }
    }

    onNodeWithContentDescription("Quay lại").performClick()
    assertTrue(backPressed)
    onNodeWithText("Cài đặt").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.topBarTitleVisibleScenario() {
    setContent {
        Theme {
            Column {
                AppTopBar(
                    title = "Cài đặt",
                    isScrolled = false,
                )
                AppTopBar(
                    title = "Cài đặt",
                    isScrolled = true,
                )
            }
        }
    }

    val titles = onAllNodesWithText("Cài đặt")
    titles[0].assertIsDisplayed()
    titles[1].assertIsDisplayed()
}

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.toastActionScenario() {
    var actionInvoked = false
    setContent {
        Theme {
            AppToast(
                message = "Đã xoá",
                actionLabel = "Hoàn tác",
                onAction = { actionInvoked = true },
            )
        }
    }

    onNodeWithText("Hoàn tác").performClick()
    assertTrue(actionInvoked)
    onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)).assertIsDisplayed()
}

private fun bottomBarItems() = listOf(
    AppBottomBarItem(label = "Hôm nay", icon = Res.drawable.ic_hd_today),
    AppBottomBarItem(label = "Lịch", icon = Res.drawable.ic_hd_calendar),
    AppBottomBarItem(label = "Lễ Việt", icon = Res.drawable.ic_hd_rites),
    AppBottomBarItem(label = "Tu tập", icon = Res.drawable.ic_hd_practice),
)
