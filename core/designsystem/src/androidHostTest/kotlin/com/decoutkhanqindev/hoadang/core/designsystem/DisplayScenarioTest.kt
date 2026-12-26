package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class DisplayScenarioTest {
    @Test
    fun `hour dial reads good hours in order and the current hour`() = runComposeUiTest {
        hourDialDescribesHoursScenario()
    }

    @Test
    fun `date stub is one 48 dp button with a combined label`() = runComposeUiTest {
        dateStubIsOneButtonScenario()
    }

    @Test
    fun `portrait frame is a button only when it has onClick`() = runComposeUiTest {
        portraitFrameClickScenario()
    }

    @Test
    fun `empty state title is a heading`() = runComposeUiTest {
        emptyStateHeadingScenario()
    }

    @Test
    fun `lottie without a composition shows the fallback image`() = runComposeUiTest {
        lottieFallbackScenario()
    }

    @Test
    fun `mini leaf keeps its strip low in a tall box`() = runComposeUiTest {
        miniLeafKeepsItsStripLowInATallBoxScenario()
    }
}
