package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ComponentScenarioTest {
    @Test
    fun `enabled primary button calls onClick once`() = runComposeUiTest {
        enabledPrimaryButtonScenario()
    }

    @Test
    fun `disabled primary button ignores clicks`() = runComposeUiTest {
        disabledPrimaryButtonScenario()
    }

    @Test
    fun `loading primary button ignores clicks`() = runComposeUiTest {
        loadingPrimaryButtonScenario()
    }

    @Test
    fun `icon button is at least 48 dp wide and tall`() = runComposeUiTest {
        iconButtonTouchTargetScenario()
    }

    @Test
    fun `text button is at least 48 dp tall`() = runComposeUiTest {
        textButtonTouchTargetScenario()
    }

    @Test
    fun `bottom bar shows every tab label`() = runComposeUiTest {
        bottomBarShowsEveryTabLabelScenario()
    }

    @Test
    fun `bottom bar marks the selected tab`() = runComposeUiTest {
        bottomBarSelectionScenario()
    }

    @Test
    fun `bottom bar exposes four tabs`() = runComposeUiTest {
        bottomBarTabCountScenario()
    }

    @Test
    fun `bottom bar reports the tapped tab`() = runComposeUiTest {
        bottomBarTapScenario()
    }

    @Test
    fun `top bar back button calls onNavigateBack`() = runComposeUiTest {
        topBarBackScenario()
    }

    @Test
    fun `top bar title stays visible when scrolled`() = runComposeUiTest {
        topBarTitleVisibleScenario()
    }

    @Test
    fun `toast action calls onAction`() = runComposeUiTest {
        toastActionScenario()
    }
}
