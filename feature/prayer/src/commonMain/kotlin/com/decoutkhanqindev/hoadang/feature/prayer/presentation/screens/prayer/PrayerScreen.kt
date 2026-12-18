package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.platform.screen.ScreenAwakeManager
import com.decoutkhanqindev.hoadang.core.platform.screen.SystemBarsManager
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.settings.SystemSettingsManager
import com.decoutkhanqindev.hoadang.core.platform.share.ShareManager
import com.decoutkhanqindev.hoadang.core.ui.LaunchedWithLifecycleEffect
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerArgs
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerIntent
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_share_text
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_item_missing
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_email_body
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_email_subject
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_source_line
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun PrayerScreen(
    backStack: NavBackStack<NavKey>,
    prayerId: String,
    dateIso: String?,
    deceasedId: Long?,
    source: String,
    onMessage: (String) -> Unit,
) {
    val viewModel = koinViewModel<PrayerViewModel> {
        parametersOf(PrayerArgs(prayerId = prayerId, dateIso = dateIso, deceasedId = deceasedId, source = source))
    }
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
        screenAwakeManager.setKeepAwake(PrayerViewModel.AWAKE_OWNER, isKeepScreenOn)
        onPauseOrDispose { screenAwakeManager.setKeepAwake(PrayerViewModel.AWAKE_OWNER, isEnabled = false) }
    }

    LifecycleResumeEffect(systemBarsManager, isDark) {
        systemBarsManager.setDarkBackground(tag, isDark)
        onPauseOrDispose { systemBarsManager.setDarkBackground(tag, isDark = false) }
    }

    LifecycleResumeEffect(viewModel) {
        onPauseOrDispose { viewModel.onIntent(PrayerIntent.Reader.PauseForBackground) }
    }

    LaunchedWithLifecycleEffect {
        viewModel.effect.collectCatching(
            block = { effect ->
                when (effect) {
                    PrayerEffect.Fill.NavigateToDevoteeInfo -> backStack.add(AppDestination.DevoteeInfoDestination)
                    is PrayerEffect.More -> onMore(effect, shareManager, systemSettingsManager, appInfoManager.feedbackEmail.orEmpty(), viewModel::onIntent)
                    is PrayerEffect.ShowMessage -> launch { toastState.show(getString(effect.message)) }
                    is PrayerEffect.NavigateBack -> {
                        if (effect.isMissing) onMessage(getString(Res.string.reader_item_missing))
                        backStack.navigateBack()
                    }
                }
            },
            catch = { e -> log(tag).e(e) { "Prayer effect failed" } },
        )
    }

    PrayerContent(state = state, onIntent = viewModel::onIntent, toastState = toastState)
}

private suspend fun onMore(
    effect: PrayerEffect.More,
    shareManager: ShareManager,
    systemSettingsManager: SystemSettingsManager,
    feedbackEmail: String,
    onIntent: (PrayerIntent) -> Unit,
) {
    when (effect) {
        is PrayerEffect.More.SharePrayerText -> {
            val relation = effect.relationLabel?.let { getString(it) }.orEmpty()
            val body = effect.paragraphs.joinToString("\n\n") { it.plainText(relation) }
            shareManager.shareText(getString(Res.string.prayer_share_text, effect.title, body))
        }
        is PrayerEffect.More.OpenReportEmail -> {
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
            onIntent(PrayerIntent.More.ReportEmailResult(isOpened))
        }
        is PrayerEffect.More.OpenReportForm ->
            onIntent(PrayerIntent.More.ReportFormResult(systemSettingsManager.openUrl(effect.url)))
    }
}
