package com.decoutkhanqindev.hoadang.shared

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.assertIsDisplayed

@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.appShowsScenario() {
    setContent { App() }
    onRoot().assertIsDisplayed()
}
