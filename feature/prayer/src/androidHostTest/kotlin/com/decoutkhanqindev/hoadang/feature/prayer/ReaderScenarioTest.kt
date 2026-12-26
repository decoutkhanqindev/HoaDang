package com.decoutkhanqindev.hoadang.feature.prayer

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ReaderScenarioTest {
    @Test
    fun `jumping to a part shows the number of that part`() = runComposeUiTest {
        jumpToPartScenario()
    }

    @Test
    fun `the table of contents opens at the part being read`() = runComposeUiTest {
        tocOpensAtCurrentPartScenario()
    }
}
