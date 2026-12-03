package com.decoutkhanqindev.hoadang.feature.calendar

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.PortraitCropViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.state.PortraitCropEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PortraitCropViewModelTest {
    private fun cropTest(
        portraits: FakePortraitManager,
        block: suspend TestScope.(PortraitCropViewModel, List<PortraitCropEffect>) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val viewModel = PortraitCropViewModel(sourcePath = "portraits/tmp/source-1", portraitManager = portraits)
            val effects = mutableListOf<PortraitCropEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            try {
                runCurrent()
                block(viewModel, effects)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `an image that cannot be opened goes back with a message`() = cropTest(FakePortraitManager()) { viewModel, effects ->
        assertTrue(viewModel.state.value.hasError)
        assertEquals(listOf(PortraitCropEffect.NavigateBack(hasFailed = true)), effects)
    }
}
