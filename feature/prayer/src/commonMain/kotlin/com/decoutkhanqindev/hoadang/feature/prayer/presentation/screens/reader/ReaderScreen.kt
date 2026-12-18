package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.platform.screen.ScreenAwakeManager
import com.decoutkhanqindev.hoadang.core.platform.screen.SystemBarsManager
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderIntent
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_item_missing
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_share_text
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_email_body
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_email_subject
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_form_unavailable
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_no_email_app
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_source_line
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ReaderScreen(
    backStack: NavBackStack<NavKey>,
    contentType: String,
    contentId: String,
    onMessage: (String) -> Unit,
) {
    val viewModel = koinViewModel<ReaderViewModel> { parametersOf(contentType, contentId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val tag = LocalTag.current
    val toastState = rememberAppToastState()
    val screenAwakeManager = koinInject<ScreenAwakeManager>()
    val systemBarsManager = koinInject<SystemBarsManager>()
    val shareManager = koinInject<ShareManager>()
    val systemSettingsManager = koinInject<SystemSettingsManager>()
    val appInfoManager = koinInject<AppInfoManager>()
    val isKeepScreenOn = state.reader.isKeepScreenOn
    val isDark = state.reader.background == AppReaderBackground.DARK

    LifecycleResumeEffect(screenAwakeManager, isKeepScreenOn) {
        screenAwakeManager.setKeepAwake(ReaderViewModel.AWAKE_OWNER, isKeepScreenOn)
        onPauseOrDispose { screenAwakeManager.setKeepAwake(ReaderViewModel.AWAKE_OWNER, isEnabled = false) }
    }

    LifecycleResumeEffect(systemBarsManager, isDark) {
        systemBarsManager.setDarkBackground(tag, isDark)
        onPauseOrDispose { systemBarsManager.setDarkBackground(tag, isDark = false) }
    }

    LifecycleResumeEffect(viewModel) {
        onPauseOrDispose { viewModel.onIntent(ReaderIntent.Reader.PauseForBackground) }
    }

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    is ReaderEffect.More -> onMore(
                        effect = effect,
                        shareManager = shareManager,
                        systemSettingsManager = systemSettingsManager,
                        feedbackEmail = appInfoManager.feedbackEmail.orEmpty(),
                        toastState = toastState,
                        onIntent = viewModel::onIntent,
                    )
                    is ReaderEffect.NavigateBack -> {
                        if (effect.isMissing) onMessage(getString(Res.string.reader_item_missing))
                        backStack.navigateBack()
                    }
                }
            },
            catch = { e -> log(tag).e(e) { "Reader effect failed" } },
        )
    }

    ReaderContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}

private suspend fun CoroutineScope.onMore(
    effect: ReaderEffect.More,
    shareManager: ShareManager,
    systemSettingsManager: SystemSettingsManager,
    feedbackEmail: String,
    toastState: AppToastState,
    onIntent: (ReaderIntent) -> Unit,
) {
    when (effect) {
        is ReaderEffect.More.ShareCurrentParagraph ->
            shareManager.shareText(getString(Res.string.reader_share_text, effect.paragraph, effect.title))
        is ReaderEffect.More.OpenReportEmail -> {
            val report = effect.report
            val isOpened = systemSettingsManager.openEmail(
                to = feedbackEmail,
                subject = getString(Res.string.report_email_subject, report.code),
                body = getString(
                    Res.string.report_email_body,
                    report.code,
                    report.contentVersion,
                    report.excerpt?.let { getString(Res.string.report_source_line, it.partTitle, it.paragraphNumber) }.orEmpty(),
                    report.excerpt?.excerpt.orEmpty(),
                    report.note,
                ),
            )
            onIntent(ReaderIntent.More.ReportEmailResult(isOpened))
        }
        is ReaderEffect.More.OpenReportForm ->
            onIntent(ReaderIntent.More.ReportFormResult(systemSettingsManager.openUrl(effect.url)))
        is ReaderEffect.More.ShowMessage -> {
            val message = when (effect.message) {
                ReaderEffect.More.Message.NO_EMAIL_APP -> Res.string.report_no_email_app
                ReaderEffect.More.Message.FORM_UNAVAILABLE -> Res.string.report_form_unavailable
            }
            launch { toastState.show(getString(message)) }
        }
    }
}
