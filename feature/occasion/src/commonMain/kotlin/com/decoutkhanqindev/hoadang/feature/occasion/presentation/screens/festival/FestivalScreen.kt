package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalEffect
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.state.FestivalIntent
import com.decoutkhanqindev.hoadang.feature.occasion.resources.Res
import com.decoutkhanqindev.hoadang.feature.occasion.resources.occasion_share_text
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun FestivalScreen(
    backStack: NavBackStack<NavKey>,
    occasionId: String,
) {
    val viewModel = koinViewModel<FestivalViewModel> { parametersOf(occasionId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val shareManager = koinInject<ShareManager>()
    val permissionManager = koinInject<PermissionManager>()
    val systemSettingsManager = koinInject<SystemSettingsManager>()
    val toastState = rememberAppToastState()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is FestivalEffect.Page -> when (effect) {
                        is FestivalEffect.Page.NavigateToPrayer -> backStack.navigateTo(
                            AppDestination.PrayerDestination(prayerId = effect.prayerId, dateIso = effect.dateIso, source = "festival"),
                        )
                        is FestivalEffect.Page.ShareFestival -> shareManager.shareText(
                            getString(
                                Res.string.occasion_share_text,
                                effect.name,
                                effect.weekdayName,
                                effect.lunarDateText,
                                effect.items.joinToString("\n") { "- $it" },
                            ),
                        )
                        FestivalEffect.Page.NavigateBack -> backStack.navigateBack()
                        is FestivalEffect.Page.ShowMessage -> launch {
                            val label = effect.actionLabel?.let { getString(it) }
                            if (toastState.show(getString(effect.message), label) && label != null) {
                                viewModel.onIntent(FestivalIntent.Reminder.EnableNotifications)
                            }
                        }
                    }
                    is FestivalEffect.Reminder -> when (effect) {
                        FestivalEffect.Reminder.RequestNotificationPermission -> launch {
                            val status = permissionManager.requestNotification()
                            viewModel.onIntent(
                                FestivalIntent.Reminder.NotificationPermissionResult(isGranted = status == PermissionStatus.GRANTED),
                            )
                        }
                        FestivalEffect.Reminder.OpenNotificationSettings -> systemSettingsManager.openNotificationSettings()
                    }
                }
            },
            catch = { e -> log(tag).e(e) { "Festival effect failed" } },
        )
    }

    FestivalContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}
