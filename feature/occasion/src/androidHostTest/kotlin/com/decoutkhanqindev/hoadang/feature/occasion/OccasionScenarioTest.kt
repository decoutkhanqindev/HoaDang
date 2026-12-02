package com.decoutkhanqindev.hoadang.feature.occasion

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class OccasionScenarioTest {
    @Test
    fun `F06-10 marking 2 offerings shows 2-5 count`() = runComposeUiTest {
        markTwoOfferingsShowsCountScenario()
    }

    @Test
    fun `F06 reminder toggle shows correct state`() = runComposeUiTest {
        reminderToggleShowsCorrectStateScenario()
    }
}
