package com.decoutkhanqindev.hoadang.feature.practice

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class InstrumentScenarioTest {
    @Test
    fun `F09 a keyboard can strike the instrument`() = runComposeUiTest {
        keyboardStrikesTheInstrumentScenario()
    }
}
