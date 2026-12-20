package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals

import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.state.FestivalsEffect
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.state.FestivalsIntent
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FestivalsScreen(
    backStack: NavBackStack<NavKey>,
    onSelectTab: (MainTabValue) -> Unit,
) {
    val viewModel = koinViewModel<FestivalsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val scrollState = rememberScrollState()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is FestivalsEffect.NavigateToFestival ->
                        backStack.navigateTo(AppDestination.FestivalDestination(effect.occasionId))
                    is FestivalsEffect.NavigateToPrayer ->
                        backStack.navigateTo(
                            AppDestination.PrayerDestination(
                                prayerId = effect.prayerId,
                                dateIso = effect.dateIso,
                                source = "festival",
                            ),
                        )
                    is FestivalsEffect.NavigateToPrayerSearch ->
                        backStack.navigateTo(AppDestination.PrayerSearchDestination)
                    is FestivalsEffect.NavigateToPrayers ->
                        onSelectTab(MainTabValue.PRAYERS)
                }
            },
            catch = { e -> log(tag).e(e) { "Festivals effect failed" } },
        )
    }

    FestivalsContent(
        state = state,
        onIntent = viewModel::onIntent,
        scrollState = scrollState,
    )
}
