package com.decoutkhanqindev.hoadang.feature.calendar

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class CalendarScenarioTest {
    @Test
    fun `F02-14 two swipes then today go to February 2027 and back`() = runComposeUiTest {
        swipeTwiceThenTodayScenario()
    }

    @Test
    fun `F02-18 the anniversary cell reads as one sentence`() = runComposeUiTest {
        anniversaryCellReadsOneSentenceScenario()
    }
}
