package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.onClickDebounceScenario() {
    val timeSource = TestTimeSource()
    var clickCount = 0
    setContent {
        Box(Modifier.size(48.dp).testTag("target").onClick(timeSource = timeSource) { clickCount++ })
    }
    val target = onNodeWithTag("target")

    target.performClick()
    timeSource += 200.milliseconds
    target.performClick()
    assertEquals(1, clickCount)

    timeSource += 101.milliseconds
    target.performClick()
    assertEquals(2, clickCount)
}
