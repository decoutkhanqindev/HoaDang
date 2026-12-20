package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.state.DateConverterEffect
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DateConverterScreen(
    backStack: NavBackStack<NavKey>,
    direction: String,
) {
    val viewModel = koinViewModel<DateConverterViewModel> { parametersOf(direction) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val haptic = LocalHaptic.current

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is DateConverterEffect.NavigateToDeceasedForm -> backStack.navigateTo(
                        AppDestination.DeceasedFormDestination(
                            lunarDay = effect.lunarDay,
                            lunarMonth = effect.lunarMonth,
                            lunarYear = effect.lunarYear,
                            isLeapMonth = effect.isLeapMonth,
                        ),
                    )
                    is DateConverterEffect.NavigateToEventForm -> backStack.navigateTo(AppDestination.EventFormDestination(dateIso = effect.dateIso))
                    DateConverterEffect.NavigateBack -> backStack.navigateBack()
                    DateConverterEffect.RejectDate -> haptic(HapticToken.REJECT)
                }
            },
            catch = { e -> log(tag).e(e) { "Date converter effect failed" } },
        )
    }

    DateConverterContent(state = state, onIntent = viewModel::onIntent)
}
