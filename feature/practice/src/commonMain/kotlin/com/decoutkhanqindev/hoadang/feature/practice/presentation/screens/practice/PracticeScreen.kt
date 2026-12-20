package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice.state.PracticeEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PracticeScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<PracticeViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                backStack.navigateTo(
                    when (effect) {
                        PracticeEffect.NavigateToInstrument -> AppDestination.InstrumentDestination
                        PracticeEffect.NavigateToMala -> AppDestination.MalaDestination
                        PracticeEffect.NavigateToSutras -> AppDestination.SutrasDestination
                        PracticeEffect.NavigateToMeditation -> AppDestination.MeditationSetupDestination
                        PracticeEffect.NavigateToMindfulnessBell -> AppDestination.MindfulnessBellDestination
                        is PracticeEffect.NavigateToReader -> AppDestination.ReaderDestination(contentType = "sutra", contentId = effect.contentId)
                    },
                )
            },
            catch = { e -> log(tag).e(e) { "Practice effect failed" } },
        )
    }

    PracticeContent(state = state, onIntent = viewModel::onIntent)
}
