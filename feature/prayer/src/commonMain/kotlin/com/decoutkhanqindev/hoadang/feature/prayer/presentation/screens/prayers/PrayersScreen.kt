package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers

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
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.state.PrayersEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PrayersScreen(
    backStack: NavBackStack<NavKey>,
    onSelectTab: (MainTabValue) -> Unit,
) {
    val viewModel = koinViewModel<PrayersViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val scrollState = rememberScrollState()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    PrayersEffect.NavigateToSearch -> backStack.navigateTo(AppDestination.PrayerSearchDestination)
                    is PrayersEffect.NavigateToPrayer ->
                        backStack.navigateTo(AppDestination.PrayerDestination(prayerId = effect.prayerId, source = effect.source))
                    is PrayersEffect.NavigateToCategory ->
                        backStack.navigateTo(AppDestination.PrayerCategoryDestination(effect.categoryId))
                    PrayersEffect.NavigateToFestivals -> onSelectTab(MainTabValue.FESTIVALS)
                }
            },
            catch = { e -> log(tag).e(e) { "Prayers effect failed" } },
        )
    }

    PrayersContent(
        state = state,
        onIntent = viewModel::onIntent,
        scrollState = scrollState,
    )
}
