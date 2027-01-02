package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.solarDate
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.CheckContentUpdateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.state.ContentInfoEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.state.ContentInfoIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.state.ContentInfoState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_chua_cap_nhat_duoc
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_dang_la_ban_moi_nhat
import kotlinx.coroutines.launch

class ContentInfoViewModel(
    private val getContentInfoUseCase: GetContentInfoUseCase,
    private val checkContentUpdateUseCase: CheckContentUpdateUseCase,
) : BaseViewModel<ContentInfoState, ContentInfoIntent, ContentInfoEffect>(ContentInfoState()) {

    init {
        viewModelScope.launch { loadInfo() }
    }

    override fun onIntent(intent: ContentInfoIntent) = when (intent) {
        ContentInfoIntent.CheckContentUpdate -> checkContentUpdate()
        ContentInfoIntent.NavigateBack -> sendEffect(ContentInfoEffect.NavigateBack)
    }

    private suspend fun loadInfo(): ContentInfo? =
        getContentInfoUseCase()
            .onSuccess { info ->
                updateState {
                    copy(
                        contentVersion = info.contentVersion,
                        updatedDate = solarDate(info.updatedAt),
                        hasUpdateSource = info.hasUpdateSource,
                    )
                }
            }
            .onFailure { e -> log(tag).w(e) { "Load content info failed" } }
            .getOrNull()

    private fun checkContentUpdate() {
        if (state.value.isChecking) return
        updateState { copy(isChecking = true) }
        viewModelScope.launch {
            checkContentUpdateUseCase()
                .onSuccess { isUpdated ->
                    if (isUpdated) {
                        val info = loadInfo()
                        sendEffect(ContentInfoEffect.ShowUpdatedMessage(info?.contentVersion ?: state.value.contentVersion))
                    } else {
                        sendEffect(ContentInfoEffect.ShowMessage(Res.string.content_info_dang_la_ban_moi_nhat))
                    }
                }
                .onFailure { e ->
                    log(tag).w(e) { "Check content update failed" }
                    sendEffect(ContentInfoEffect.ShowMessage(Res.string.content_info_chua_cap_nhat_duoc))
                }
            updateState { copy(isChecking = false) }
        }
    }
}
