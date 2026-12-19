package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.GetDevoteeLineUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDevoteeInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.SaveDevoteeInfoUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.state.DevoteeInfoEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.state.DevoteeInfoIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.state.DevoteeInfoState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_chua_luu_duoc
import com.decoutkhanqindev.hoadang.feature.settings.resources.devotee_info_da_luu
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DevoteeInfoViewModel(
    private val observeDevoteeInfoUseCase: ObserveDevoteeInfoUseCase,
    private val getDevoteeLineUseCase: GetDevoteeLineUseCase,
    private val saveDevoteeInfoUseCase: SaveDevoteeInfoUseCase,
) : BaseViewModel<DevoteeInfoState, DevoteeInfoIntent, DevoteeInfoEffect>(DevoteeInfoState()) {

    private var saved = DevoteeInfo(fullName = "", address = "")

    init {
        load()
    }

    override fun onIntent(intent: DevoteeInfoIntent) = when (intent) {
        is DevoteeInfoIntent.ChangeFullName -> edit(fullName = intent.value.take(MAX_NAME_LENGTH))
        is DevoteeInfoIntent.ChangeAddress -> edit(address = intent.value.take(MAX_ADDRESS_LENGTH))
        DevoteeInfoIntent.SaveDevoteeInfo -> saveDevoteeInfo()
        DevoteeInfoIntent.ConfirmDiscard -> confirmDiscard()
        DevoteeInfoIntent.DismissDiscard -> updateState { copy(showDiscardConfirm = false) }
        DevoteeInfoIntent.NavigateBack -> navigateBack()
    }

    private fun load() {
        viewModelScope.launch {
            getDevoteeLineUseCase()
                .onSuccess { line ->
                    if (line != null) {
                        updateState {
                            copy(
                                previewBeforeName = line.beforeName,
                                previewBetween = line.betweenNameAndAddress,
                                previewAfterAddress = line.afterAddress,
                            )
                        }
                    }
                }
                .onFailure { e -> log(tag).w(e) { "Load devotee line failed" } }
        }
        viewModelScope.launch {
            suspendRunCatching { observeDevoteeInfoUseCase().first() }
                .onSuccess { info ->
                    saved = info
                    updateState {
                        if (hasChanges) {
                            copy(hasChanges = fullName != info.fullName || address != info.address)
                        } else {
                            copy(fullName = info.fullName, address = info.address)
                        }
                    }
                }
                .onFailure { e -> log(tag).w(e) { "Load devotee info failed" } }
        }
    }

    private fun edit(fullName: String = state.value.fullName, address: String = state.value.address) {
        updateState {
            copy(
                fullName = fullName,
                address = address,
                hasChanges = fullName != saved.fullName || address != saved.address,
            )
        }
    }

    private fun saveDevoteeInfo() {
        if (state.value.isSaving) return
        updateState { copy(isSaving = true) }
        viewModelScope.launch {
            saveDevoteeInfoUseCase(DevoteeInfo(fullName = state.value.fullName, address = state.value.address))
                .onSuccess {
                    updateState { copy(isSaving = false, hasChanges = false) }
                    sendEffect(DevoteeInfoEffect.NavigateBack(Res.string.devotee_info_da_luu))
                }
                .onFailure { e ->
                    log(tag).e(e) { "Save devotee info failed" }
                    updateState { copy(isSaving = false) }
                    sendEffect(DevoteeInfoEffect.ShowMessage(Res.string.devotee_info_chua_luu_duoc))
                }
        }
    }

    private fun confirmDiscard() {
        updateState { copy(showDiscardConfirm = false, hasChanges = false) }
        sendEffect(DevoteeInfoEffect.NavigateBack())
    }

    private fun navigateBack() {
        if (state.value.hasChanges) {
            updateState { copy(showDiscardConfirm = true) }
        } else {
            sendEffect(DevoteeInfoEffect.NavigateBack())
        }
    }

    companion object {
        const val MAX_NAME_LENGTH = 80
        const val MAX_ADDRESS_LENGTH = 150
    }
}
