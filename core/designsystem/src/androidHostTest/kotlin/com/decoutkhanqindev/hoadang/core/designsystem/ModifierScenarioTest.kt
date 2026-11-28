package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ModifierScenarioTest {
    @Test
    fun `onClick ignores a second click within 300 ms`() = runComposeUiTest {
        onClickDebounceScenario()
    }
}
