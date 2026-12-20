package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.image.toPngBytes
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailEffect
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailIntent
import com.decoutkhanqindev.hoadang.feature.today.resources.Res
import com.decoutkhanqindev.hoadang.feature.today.resources.today_share_day_text
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DayDetailScreen(
    backStack: NavBackStack<NavKey>,
    dateIso: String,
) {
    val viewModel = koinViewModel<DayDetailViewModel> { parametersOf(dateIso) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val shareManager = koinInject<ShareManager>()
    val shareLayer = rememberGraphicsLayer()
    val toastState = rememberAppToastState()
    val shareText = state.leaf
        ?.let { stringResource(Res.string.today_share_day_text, it.shareDate, it.lunarShort, it.dayCanChi) }
        .orEmpty()
    val latestShareText by rememberUpdatedState(shareText)

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                suspendRunCatching {
                    when (effect) {
                        DayDetailEffect.NavigateBack -> backStack.navigateBack()
                        is DayDetailEffect.NavigateToPrayer -> backStack.navigateTo(
                            AppDestination.PrayerDestination(prayerId = effect.prayerId, dateIso = effect.dateIso, source = "detail"),
                        )
                        is DayDetailEffect.NavigateToEventForm ->
                            backStack.navigateTo(AppDestination.EventFormDestination(dateIso = effect.dateIso))
                        DayDetailEffect.ShareImage -> {
                            val png = shareLayer.toPngBytes()
                                .onFailure { e -> log(tag).w(e) { "Capture share image failed" } }
                                .getOrNull()
                            if (png != null) shareManager.shareImage(png, latestShareText)
                            viewModel.onIntent(DayDetailIntent.ShareImageResult(isSuccess = png != null))
                        }
                        DayDetailEffect.SaveImage -> {
                            val png = shareLayer.toPngBytes()
                                .onFailure { e -> log(tag).w(e) { "Capture share image failed" } }
                                .getOrNull()
                            viewModel.onIntent(DayDetailIntent.SaveImageResult(isSuccess = png != null && shareManager.saveImage(png)))
                        }
                        is DayDetailEffect.ShowMessage -> launch { toastState.show(getString(effect.message)) }
                    }
                }.onFailure { e -> log(tag).e(e) { "Day detail effect failed: $effect" } }
            },
            catch = { e -> log(tag).e(e) { "Day detail effect collection failed" } },
        )
    }

    DayDetailContent(
        state = state,
        onIntent = viewModel::onIntent,
        shareLayer = shareLayer,
        toastState = toastState,
    )
}
