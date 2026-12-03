package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.eventform.EventFormArgs
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFormEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.state.EventFormIntent
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_save_failed
import com.decoutkhanqindev.hoadang.feature.calendar.resources.event_form_saved
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_item_missing
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun EventFormScreen(
    backStack: NavBackStack<NavKey>,
    eventId: Long?,
    dateIso: String?,
    onDeleteRequested: (Long) -> Unit,
    onMessage: (String) -> Unit,
) {
    val viewModel = koinViewModel<EventFormViewModel> {
        parametersOf(EventFormArgs(eventId, dateIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() }))
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.hasChanges && !state.isOverlayOpen,
        onBackCompleted = { viewModel.onIntent(EventFormIntent.Form.NavigateBack) },
    )

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is EventFormEffect.Form.NavigateBack -> {
                        effect.message?.let { onMessage(getString(messageText(it))) }
                        backStack.navigateBack()
                    }
                    is EventFormEffect.Form.RequestDelete -> onDeleteRequested(effect.eventId)
                    is EventFormEffect.Form.ShowMessage -> onMessage(getString(messageText(effect.message)))
                }
            },
            catch = { e -> log(tag).e(e) { "Event form effect failed" } },
        )
    }

    EventFormContent(state = state, onIntent = viewModel::onIntent)
}

private fun messageText(message: EventFormEffect.Form.Message) = when (message) {
    EventFormEffect.Form.Message.SAVED -> Res.string.event_form_saved
    EventFormEffect.Form.Message.ITEM_MISSING -> Res.string.memorial_item_missing
    EventFormEffect.Form.Message.SAVE_FAILED -> Res.string.deceased_form_save_failed
}
