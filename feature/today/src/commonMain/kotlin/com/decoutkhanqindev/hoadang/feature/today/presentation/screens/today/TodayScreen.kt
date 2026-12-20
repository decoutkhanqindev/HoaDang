package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today

import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.image.toPngBytes
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.ShareKindValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayEffect
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayIntent
import com.decoutkhanqindev.hoadang.feature.today.resources.Res
import com.decoutkhanqindev.hoadang.feature.today.resources.today_share_day_text
import com.decoutkhanqindev.hoadang.feature.today.resources.today_share_quote_text
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TodayScreen(
    backStack: NavBackStack<NavKey>,
    reselections: Flow<Unit>,
) {
    val viewModel = koinViewModel<TodayViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val scrollState = rememberScrollState()
    val isScrollAnimated = LocalMotionLevel.current != MotionLevel.MINIMAL
    val shareManager = koinInject<ShareManager>()
    val permissionManager = koinInject<PermissionManager>()
    val systemSettingsManager = koinInject<SystemSettingsManager>()
    val shareLayer = rememberGraphicsLayer()
    val toastState = rememberAppToastState()
    val scope = rememberCoroutineScope()
    val dayShareText = state.day.leaf
        ?.let { stringResource(Res.string.today_share_day_text, it.shareDate, it.lunarShort, it.dayCanChi) }
        .orEmpty()
    val quoteShareText = state.quote?.let { stringResource(Res.string.today_share_quote_text, it.text, it.source) }.orEmpty()
    val latestDayShareText by rememberUpdatedState(dayShareText)
    val latestQuoteShareText by rememberUpdatedState(quoteShareText)

    LaunchedWithLifecycleEffect {
        suspend fun onShare(effect: TodayEffect.Share) {
            val png = shareLayer.toPngBytes()
                .onFailure { e -> log(tag).w(e) { "Capture share image failed" } }
                .getOrNull()
            when (effect) {
                is TodayEffect.Share.ShareImage -> {
                    val text = if (effect.kind == ShareKindValue.QUOTE) latestQuoteShareText else latestDayShareText
                    if (png != null) shareManager.shareImage(png, text)
                    viewModel.onIntent(TodayIntent.Share.ShareImageResult(isSuccess = png != null))
                }
                is TodayEffect.Share.SaveImage ->
                    viewModel.onIntent(TodayIntent.Share.SaveImageResult(isSuccess = png != null && shareManager.saveImage(png)))
            }
        }

        fun onReminder(effect: TodayEffect.Reminder) {
            when (effect) {
                TodayEffect.Reminder.RequestNotificationPermission -> scope.launch {
                    val status = permissionManager.requestNotification()
                    viewModel.onIntent(
                        TodayIntent.Reminder.NotificationPermissionResult(isGranted = status == PermissionStatus.GRANTED),
                    )
                }
                TodayEffect.Reminder.OpenNotificationSettings -> systemSettingsManager.openNotificationSettings()
            }
        }

        launch {
            viewModel.effect.collectCatching(
                block = { effect ->
                    suspendRunCatching {
                        when (effect) {
                            is TodayEffect.Share -> onShare(effect)
                            is TodayEffect.ShowMessage -> launch { toastState.show(getString(effect.message)) }
                            is TodayEffect.Reminder -> onReminder(effect)
                            is TodayEffect.Day.NavigateToDayDetail ->
                                backStack.navigateTo(AppDestination.DayDetailDestination(effect.dateIso))
                            is TodayEffect.Upcoming -> backStack.navigateTo(effect.destination())
                        }
                    }.onFailure { e -> log(tag).e(e) { "Today effect failed: $effect" } }
                },
                catch = { e -> log(tag).e(e) { "Today effect collection failed" } },
            )
        }
        launch {
            reselections.collectCatching(
                block = {
                    if (isScrollAnimated) scrollState.animateScrollTo(0) else scrollState.scrollTo(0)
                    viewModel.onIntent(TodayIntent.Day.SelectToday)
                },
                catch = { e -> log(tag).e(e) { "Tab reselection failed" } },
            )
        }
    }

    LifecycleResumeEffect(viewModel) {
        viewModel.onIntent(TodayIntent.Day.TickClock)
        onPauseOrDispose {}
    }

    TodayContent(
        state = state,
        onIntent = viewModel::onIntent,
        scrollState = scrollState,
        shareLayer = shareLayer,
        toastState = toastState,
    )
}

private fun TodayEffect.Upcoming.destination(): AppDestination = when (this) {
    is TodayEffect.Upcoming.NavigateToPrayer ->
        AppDestination.PrayerDestination(prayerId = prayerId, dateIso = dateIso, source = "today")
    is TodayEffect.Upcoming.NavigateToFestival -> AppDestination.FestivalDestination(occasionId)
    is TodayEffect.Upcoming.NavigateToMemorial -> AppDestination.MemorialDestination(deceasedId)
    is TodayEffect.Upcoming.NavigateToEventForm -> AppDestination.EventFormDestination(eventId = eventId, dateIso = dateIso)
    TodayEffect.Upcoming.NavigateToInstrument -> AppDestination.InstrumentDestination
    TodayEffect.Upcoming.NavigateToSutras -> AppDestination.SutrasDestination
    TodayEffect.Upcoming.NavigateToMeditationSetup -> AppDestination.MeditationSetupDestination
    TodayEffect.Upcoming.NavigateToSettings -> AppDestination.SettingsDestination
}
