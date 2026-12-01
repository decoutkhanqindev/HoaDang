package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class CompositeScenarioTest {
    @Test
    fun `month grid marks the selected day and reports a new selection with a toggle haptic`() = runComposeUiTest {
        monthGridSelectsScenario()
    }

    @Test
    fun `day leaf reads as one sentence and keeps the pick date button`() = runComposeUiTest {
        dayLeafReadsOneSentenceScenario()
    }

    @Test
    fun `day leaf without almanac rules hides the hour dial`() = runComposeUiTest {
        dayLeafWithoutHoursScenario()
    }

    @Test
    fun `memorial card is one button with one sentence`() = runComposeUiTest {
        memorialCardIsOneButtonScenario()
    }

    @Test
    fun `tie tag is a button of at least 48 dp`() = runComposeUiTest {
        tieTagClickScenario()
    }

    @Test
    fun `reader page marks the part title as a heading`() = runComposeUiTest {
        readerPageHeadingScenario()
    }

    @Test
    fun `widget how to switches platform tabs`() = runComposeUiTest {
        widgetHowToTabsScenario()
    }

    @Test
    fun `lunar date sheet blocks done and rejects once on an invalid date`() = runComposeUiTest {
        lunarSheetBlocksInvalidDateScenario()
    }

    @Test
    fun `reminder sheet keeps days within 1 to 30 and opens the time wheel`() = runComposeUiTest {
        reminderSheetDaysScenario()
    }

    @Test
    fun `sheet closes only when dragged past the threshold and by the scrim`() = runComposeUiTest {
        sheetClosesOnlyPastTheDragThresholdScenario()
    }

    @Test
    fun `sheet host shows the sheet at the root and closes the top one`() = runComposeUiTest {
        sheetHostShowsTheSheetAndClosesTheTopOneScenario()
    }

    @Test
    fun `date picker swipes to the next or previous month past the threshold`() = runComposeUiTest {
        datePickerSwipesMonthsPastThresholdScenario()
    }

    @Test
    fun `stepper repeats while the button is held`() = runComposeUiTest {
        stepperRepeatsWhileHeldScenario()
    }

    @Test
    fun `sound picker previews without selecting`() = runComposeUiTest {
        soundPickerPreviewScenario()
    }

    @Test
    fun `reader settings select a background and a line spacing`() = runComposeUiTest {
        readerSettingsBackgroundScenario()
    }

    @Test
    fun `frame clock reports frame times only while running`() = runComposeUiTest {
        frameClockRunsOnlyWhileRunningScenario()
    }
}
