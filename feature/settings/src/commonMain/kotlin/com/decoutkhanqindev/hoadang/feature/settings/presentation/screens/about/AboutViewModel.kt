package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.state.AboutEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.state.AboutIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.state.AboutState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.about_chua_co
import kotlinx.coroutines.launch

class AboutViewModel(
    private val appInfoManager: AppInfoManager,
    getContentInfoUseCase: GetContentInfoUseCase,
) : BaseViewModel<AboutState, AboutIntent, AboutEffect>(
    AboutState(versionName = appInfoManager.versionName, versionCode = appInfoManager.versionCode.toString()),
) {

    private var contentVersion = ""

    init {
        viewModelScope.launch {
            getContentInfoUseCase()
                .onSuccess { contentVersion = it.contentVersion }
                .onFailure { e -> log(tag).w(e) { "Load content info failed" } }
        }
    }

    override fun onIntent(intent: AboutIntent) = when (intent) {
        AboutIntent.OpenPrivacyPolicy -> openUrl(appInfoManager.privacyPolicyUrl)
        AboutIntent.OpenFeedbackEmail -> openFeedbackEmail()
        AboutIntent.OpenStorePage -> openUrl(appInfoManager.storeUrl)
        AboutIntent.ShowLicenses -> updateState { copy(showLicenses = true) }
        AboutIntent.DismissLicenses -> updateState { copy(showLicenses = false) }
        AboutIntent.NavigateBack -> sendEffect(AboutEffect.NavigateBack)
    }

    private fun openUrl(url: String?) {
        sendEffect(if (url == null) AboutEffect.ShowMessage(Res.string.about_chua_co) else AboutEffect.OpenUrl(url))
    }

    private fun openFeedbackEmail() {
        val to = appInfoManager.feedbackEmail ?: return sendEffect(AboutEffect.ShowMessage(Res.string.about_chua_co))
        sendEffect(
            AboutEffect.OpenFeedbackEmail(
                to = to,
                versionName = state.value.versionName,
                versionCode = state.value.versionCode,
                contentVersion = contentVersion,
                osVersion = appInfoManager.osVersion,
            ),
        )
    }
}
