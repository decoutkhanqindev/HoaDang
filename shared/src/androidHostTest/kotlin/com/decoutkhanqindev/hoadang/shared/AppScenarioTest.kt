package com.decoutkhanqindev.hoadang.shared

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AppScenarioTest {
    @Test
    fun `app shows`() = runComposeUiTest {
        appShowsScenario()
    }
}
