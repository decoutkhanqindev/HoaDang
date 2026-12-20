package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.result.ResultEffect
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.navigation.NavResult
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.calendar.relationLabelText
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.memorials.DeletedItemUiModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state.MemorialsEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.state.MemorialsIntent
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_deceased_deleted
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_event_deleted
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_undo
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MemorialsScreen(
    backStack: NavBackStack<NavKey>,
    onSelectTab: (MainTabValue) -> Unit,
) {
    val viewModel = koinViewModel<MemorialsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val toastState = rememberAppToastState()

    ResultEffect<NavResult.DeceasedDeleteRequested> { viewModel.onIntent(MemorialsIntent.DeleteMemorial(it.deceasedId)) }
    ResultEffect<NavResult.EventDeleteRequested> { viewModel.onIntent(MemorialsIntent.DeleteEvent(it.eventId)) }

    LifecycleResumeEffect(viewModel) {
        viewModel.onIntent(MemorialsIntent.TickClock)
        onPauseOrDispose {}
    }

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    MemorialsEffect.NavigateToDeceasedForm -> backStack.navigateTo(AppDestination.DeceasedFormDestination())
                    is MemorialsEffect.NavigateToEventForm -> backStack.navigateTo(AppDestination.EventFormDestination(eventId = effect.eventId))
                    is MemorialsEffect.NavigateToMemorial -> backStack.navigateTo(AppDestination.MemorialDestination(effect.deceasedId))
                    MemorialsEffect.NavigateToCalendar -> onSelectTab(MainTabValue.CALENDAR)
                    is MemorialsEffect.ShowMessage -> launch {
                        var isUndone = false
                        try {
                            val message = when (val deleted = effect.deleted) {
                                is DeletedItemUiModel.Deceased -> getString(
                                    Res.string.memorials_deceased_deleted,
                                    relationLabelText(deleted.relation, deleted.customRelation, deleted.fullName),
                                )
                                DeletedItemUiModel.Event -> getString(Res.string.memorials_event_deleted)
                            }
                            isUndone = toastState.show(message, getString(Res.string.memorials_undo))
                        } finally {
                            viewModel.onIntent(MemorialsIntent.UndoToastResult(effect.undoToken, isUndone))
                        }
                    }
                }
            },
            catch = { e -> log(tag).e(e) { "Memorials effect failed" } },
        )
    }

    MemorialsContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}
