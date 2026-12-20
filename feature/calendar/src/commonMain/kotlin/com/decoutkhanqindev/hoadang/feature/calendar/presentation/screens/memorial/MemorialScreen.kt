package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.state.MemorialIntent
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_item_missing
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_offerings_add_failed
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_reminder_changed
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun MemorialScreen(
    backStack: NavBackStack<NavKey>,
    deceasedId: Long,
    onDeleteRequested: (Long) -> Unit,
    onMessage: (String) -> Unit,
) {
    val viewModel = koinViewModel<MemorialViewModel> { parametersOf(deceasedId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val toastState = rememberAppToastState()

    LifecycleResumeEffect(viewModel) {
        viewModel.onIntent(MemorialIntent.Page.TickClock)
        onPauseOrDispose {}
    }

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is MemorialEffect.Page -> onPage(effect, backStack, onMessage)
                    is MemorialEffect.Offering -> onOffering(effect, toastState)
                    is MemorialEffect.Reminder -> onReminder(effect, toastState)
                    is MemorialEffect.Delete -> onDelete(effect, onDeleteRequested)
                }
            },
            catch = { e -> log(tag).e(e) { "Memorial effect failed" } },
        )
    }

    MemorialContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}

private suspend fun onPage(effect: MemorialEffect.Page, backStack: NavBackStack<NavKey>, onMessage: (String) -> Unit) {
    when (effect) {
        is MemorialEffect.Page.NavigateToPrayer -> backStack.navigateTo(
            AppDestination.PrayerDestination(
                prayerId = effect.prayerId,
                dateIso = effect.dateIso,
                deceasedId = effect.deceasedId,
                source = "memorial",
            ),
        )
        is MemorialEffect.Page.NavigateToEdit -> backStack.navigateTo(AppDestination.DeceasedFormDestination(effect.deceasedId))
        is MemorialEffect.Page.NavigateBack -> {
            if (effect.isMissing) onMessage(getString(Res.string.memorial_item_missing))
            backStack.navigateBack()
        }
    }
}

private fun CoroutineScope.onOffering(effect: MemorialEffect.Offering, toastState: AppToastState) {
    when (effect) {
        MemorialEffect.Offering.ShowMessage -> launch { toastState.show(getString(Res.string.memorial_offerings_add_failed)) }
    }
}

private fun CoroutineScope.onReminder(effect: MemorialEffect.Reminder, toastState: AppToastState) {
    when (effect) {
        MemorialEffect.Reminder.ShowMessage -> launch { toastState.show(getString(Res.string.memorial_reminder_changed)) }
    }
}

private fun onDelete(effect: MemorialEffect.Delete, onDeleteRequested: (Long) -> Unit) {
    when (effect) {
        is MemorialEffect.Delete.RequestDelete -> onDeleteRequested(effect.deceasedId)
    }
}
