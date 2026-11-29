package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class InputScenarioTest {
    @Test
    fun `text field reports typed text`() = runComposeUiTest {
        textFieldReportsTypingScenario()
    }

    @Test
    fun `text field exposes its error and rejects once when the error appears`() = runComposeUiTest {
        textFieldErrorScenario()
    }

    @Test
    fun `search field shows a 48 dp clear button only with text and clears on click`() = runComposeUiTest {
        searchFieldClearsScenario()
    }

    @Test
    fun `select field calls onClick when tapped`() = runComposeUiTest {
        selectFieldClickScenario()
    }

    @Test
    fun `date wheel reads each column value and accepts set progress`() = runComposeUiTest {
        dateWheelSemanticsScenario()
    }

    @Test
    fun `time wheel reads hour and minute with two digits`() = runComposeUiTest {
        timeWheelStateScenario()
    }
}
