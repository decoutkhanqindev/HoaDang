package com.decoutkhanqindev.hoadang.feature.practice

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components.InstrumentMotion
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components.InstrumentRing
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentState
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.keyboardStrikesTheInstrumentScenario() {
    var strikes = 0
    setContent {
        Theme {
            InstrumentRing(state = InstrumentState(), label = "Gõ mõ", motion = InstrumentMotion(), onStrike = { strikes++ })
        }
    }

    val ring = onNodeWithContentDescription("Gõ mõ")
    ring.requestFocus()
    ring.assertIsFocused()
    ring.performKeyInput {
        pressKey(Key.Enter)
        pressKey(Key.Spacebar)
    }

    runOnIdle { assertEquals(2, strikes) }
}
