package com.decoutkhanqindev.hoadang.shared

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AppScenarioTest {
    @Test
    fun `tab bar switches between the main tabs`() = runComposeUiTest {
        mainTabsScenario()
    }
}
