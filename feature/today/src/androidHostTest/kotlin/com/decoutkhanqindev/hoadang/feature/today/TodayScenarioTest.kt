package com.decoutkhanqindev.hoadang.feature.today

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class TodayScenarioTest {
    @Test
    fun `F01-11 two swipes then the today chip go two days ahead and back`() = runComposeUiTest {
        swipeTwiceThenTodayScenario()
    }

    @Test
    fun `F01-12 picking 23 12 in the sheet shows that day`() = runComposeUiTest {
        pickDayFromSheetScenario()
    }

    @Test
    fun `F01-10 day detail hides the blocks without rules`() = runComposeUiTest {
        detailShowsOnlyKnownBlocksScenario()
    }

    @Test
    fun `F01-14 the leaf reads as one sentence`() = runComposeUiTest {
        leafReadsAsOneSentenceScenario()
    }

    @Test
    fun `F01-6 hiding the reminder card removes it from today`() = runComposeUiTest {
        hideReminderCardScenario()
    }
}
