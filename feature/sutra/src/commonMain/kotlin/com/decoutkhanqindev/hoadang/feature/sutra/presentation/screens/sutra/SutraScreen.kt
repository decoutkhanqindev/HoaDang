package com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.state.SutraEffect
import com.decoutkhanqindev.hoadang.feature.sutra.resources.Res
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_missing
import com.decoutkhanqindev.hoadang.feature.sutra.resources.sutra_share_translator
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SutraScreen(
    backStack: NavBackStack<NavKey>,
    sutraId: String,
    onMessage: (String) -> Unit,
) {
    val viewModel = koinViewModel<SutraViewModel> { parametersOf(sutraId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val toastState = rememberAppToastState()
    val shareManager = koinInject<ShareManager>()

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is SutraEffect.NavigateToReader ->
                        backStack.navigateTo(AppDestination.ReaderDestination(contentType = "sutra", contentId = effect.sutraId))
                    is SutraEffect.ShareSutra -> {
                        val translator = effect.translator.takeIf { it.isNotBlank() }?.let { getString(Res.string.sutra_share_translator, it) }
                        shareManager.shareText(listOfNotNull(effect.title, effect.intro.ifBlank { null }, translator).joinToString("\n\n"))
                    }
                    is SutraEffect.ShowMessage -> launch { toastState.show(getString(effect.message)) }
                    is SutraEffect.NavigateBack -> {
                        if (effect.isMissing) onMessage(getString(Res.string.sutra_missing))
                        backStack.navigateBack()
                    }
                }
            },
            catch = { e -> log(tag).e(e) { "Sutra effect failed" } },
        )
    }

    SutraContent(
        state = state,
        onIntent = viewModel::onIntent,
        toastState = toastState,
    )
}
