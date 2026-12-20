package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.result.ResultEffect
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.NavResult
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.core.ui.replaceLast
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.deceasedform.DeceasedFormArgs
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedFormEffect
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.state.DeceasedFormIntent
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_saved
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_photo_removed
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_save_failed
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_saved_edit
import com.decoutkhanqindev.hoadang.feature.calendar.resources.deceased_form_saved_reminder
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorial_item_missing
import com.decoutkhanqindev.hoadang.feature.calendar.resources.memorials_undo
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DeceasedFormScreen(
    backStack: NavBackStack<NavKey>,
    deceasedId: Long?,
    lunarDay: Int?,
    lunarMonth: Int?,
    lunarYear: Int?,
    isLeapMonth: Boolean,
    onMessage: (String) -> Unit,
) {
    val viewModel = koinViewModel<DeceasedFormViewModel> {
        val prefill = if (lunarDay != null && lunarMonth != null && lunarYear != null) {
            LunarDate(lunarDay, lunarMonth, lunarYear, isLeapMonth)
        } else {
            null
        }
        parametersOf(DeceasedFormArgs(deceasedId, prefill))
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val permissionManager = koinInject<PermissionManager>()
    val portraitManager = koinInject<PortraitManager>()
    val toastState = rememberAppToastState()
    val pickerScope = rememberCoroutineScope()

    ResultEffect<NavResult.PortraitCropped> { viewModel.onIntent(DeceasedFormIntent.Photo.PortraitCropResult(it.tmpPath)) }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.hasChanges && !state.isOverlayOpen,
        onBackCompleted = { viewModel.onIntent(DeceasedFormIntent.Form.NavigateBack) },
    )

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    DeceasedFormEffect.Photo.RequestPhotoPicker -> pickerScope.launch {
                        viewModel.onIntent(DeceasedFormIntent.Photo.PhotoPickerResult(portraitManager.pickImage()))
                    }
                    is DeceasedFormEffect.Photo.NavigateToPortraitCrop ->
                        backStack.navigateTo(AppDestination.PortraitCropDestination(effect.sourcePath, deceasedId))
                    DeceasedFormEffect.Photo.ShowMessage -> launch {
                        var isUndone = false
                        try {
                            isUndone = toastState.show(
                                getString(Res.string.deceased_form_photo_removed),
                                getString(Res.string.memorials_undo),
                            )
                        } finally {
                            viewModel.onIntent(DeceasedFormIntent.Photo.UndoRemovePhotoResult(isUndone))
                        }
                    }
                    is DeceasedFormEffect.Form.NavigateToMemorial -> {
                        val isGranted = permissionManager.notification.value == PermissionStatus.GRANTED
                        onMessage(
                            if (isGranted) {
                                getString(Res.string.deceased_form_saved_reminder, effect.reminderDays)
                            } else {
                                getString(Res.string.deceased_form_saved)
                            },
                        )
                        backStack.replaceLast(AppDestination.MemorialDestination(effect.deceasedId))
                    }
                    is DeceasedFormEffect.Form.NavigateBack -> {
                        effect.message?.let { onMessage(getString(messageText(it))) }
                        backStack.navigateBack()
                    }
                    is DeceasedFormEffect.Form.ShowMessage -> onMessage(getString(messageText(effect.message)))
                }
            },
            catch = { e -> log(tag).e(e) { "Deceased form effect failed" } },
        )
    }

    DeceasedFormContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}

private fun messageText(message: DeceasedFormEffect.Form.Message) = when (message) {
    DeceasedFormEffect.Form.Message.SAVED -> Res.string.deceased_form_saved_edit
    DeceasedFormEffect.Form.Message.ITEM_MISSING -> Res.string.memorial_item_missing
    DeceasedFormEffect.Form.Message.SAVE_FAILED -> Res.string.deceased_form_save_failed
}
