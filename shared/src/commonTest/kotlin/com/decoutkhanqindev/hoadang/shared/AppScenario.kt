package com.decoutkhanqindev.hoadang.shared

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.result.LocalResultEventBus
import androidx.navigation3.runtime.result.rememberResultEventBus
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.navigation.appSavedStateConfiguration
import com.decoutkhanqindev.hoadang.shared.navigation.MainNavDisplay

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.mainTabsScenario() = withTestKoin {
    setContent {
        Theme {
            CompositionLocalProvider(LocalResultEventBus provides rememberResultEventBus()) {
                MainNavDisplay(
                    backStack = rememberNavBackStack(appSavedStateConfiguration, AppDestination.MainDestination()),
                    initialTab = MainTabValue.TODAY,
                )
            }
        }
    }

    onNodeWithContentDescription("Cài đặt").assertExists()
    onNodeWithText("Lịch").performClick()
    onNodeWithText("Lịch tháng").assertExists()
    onNodeWithText("Ngày giỗ & sự kiện").performClick()
    onNodeWithContentDescription("Thêm ngày giỗ hoặc sự kiện").assertExists()
    onNodeWithText("Tu tập").performClick()
    onNodeWithText("Chuông chánh niệm").assertExists()
    onAllNodesWithText("Hôm nay").onFirst().performClick()
    onNodeWithContentDescription("Cài đặt").assertExists()
}
