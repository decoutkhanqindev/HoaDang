package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class RowScenarioTest {
    @Test
    fun `switch row toggles on with a toggle haptic`() = runComposeUiTest {
        switchRowTogglesScenario()
    }

    @Test
    fun `disabled switch row ignores clicks`() = runComposeUiTest {
        disabledSwitchRowScenario()
    }

    @Test
    fun `option row reports selection and selects with a toggle haptic`() = runComposeUiTest {
        optionRowSelectsScenario()
    }

    @Test
    fun `checked check row reads as checked and unchecks on click`() = runComposeUiTest {
        checkRowUnchecksScenario()
    }

    @Test
    fun `stepper ignores a disabled increase and keeps 48 dp buttons`() = runComposeUiTest {
        stepperRespectsBoundsScenario()
    }

    @Test
    fun `chip, value row and fold row are at least 48 dp tall`() = runComposeUiTest {
        rowTouchTargetsScenario()
    }

    @Test
    fun `segmented tabs mark the selected tab and report clicks`() = runComposeUiTest {
        segmentedTabsSelectScenario()
    }

    @Test
    fun `step indicator reads the step in words`() = runComposeUiTest {
        stepIndicatorDescribesStepScenario()
    }

    @Test
    fun `slider exposes its value and accepts set progress`() = runComposeUiTest {
        sliderSetsProgressScenario()
    }
}
