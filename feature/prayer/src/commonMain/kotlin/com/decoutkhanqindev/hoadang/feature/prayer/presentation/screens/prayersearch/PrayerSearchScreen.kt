package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch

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
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.state.PrayerSearchEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PrayerSearchScreen(
    backStack: NavBackStack<NavKey>,
) {
    val viewModel = koinViewModel<PrayerSearchViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is PrayerSearchEffect.NavigateToPrayer ->
                        backStack.navigateTo(AppDestination.PrayerDestination(prayerId = effect.prayerId, source = effect.source))
                    is PrayerSearchEffect.NavigateToCategory ->
                        backStack.navigateTo(AppDestination.PrayerCategoryDestination(effect.categoryId))
                    PrayerSearchEffect.NavigateBack -> backStack.navigateBack()
                }
            },
            catch = { e -> log(tag).e(e) { "Prayer search effect failed" } },
        )
    }

    PrayerSearchContent(
        state = state,
        onIntent = viewModel::onIntent,
    )
}
