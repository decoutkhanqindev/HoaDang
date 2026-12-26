package com.decoutkhanqindev.hoadang.feature.sutra

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class SutraScenarioTest {
    @Test
    fun `the read button stays on screen for a sutra with many parts`() = runComposeUiTest {
        readButtonStaysOnScreenScenario()
    }
}
