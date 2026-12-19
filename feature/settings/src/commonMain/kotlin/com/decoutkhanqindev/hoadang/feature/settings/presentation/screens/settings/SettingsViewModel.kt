package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveAppShellSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDevoteeInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDisplaySettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ToggleAnalyticsUseCase
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.ThemeModeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.settings.WidgetTypeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.state.SettingsEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.state.SettingsIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.state.SettingsState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_chua_luu_duoc
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class SettingsViewModel(
    observeDisplaySettingsUseCase: ObserveDisplaySettingsUseCase,
    observeAppShellSettingsUseCase: ObserveAppShellSettingsUseCase,
    observeReminderSettingsUseCase: ObserveReminderSettingsUseCase,
    observeMindfulnessSettingsUseCase: ObserveMindfulnessSettingsUseCase,
    observeDevoteeInfoUseCase: ObserveDevoteeInfoUseCase,
    private val getContentInfoUseCase: GetContentInfoUseCase,
    private val toggleAnalyticsUseCase: ToggleAnalyticsUseCase,
    permissionManager: PermissionManager,
    private val widgetManager: WidgetManager?,
    appInfoManager: AppInfoManager,
) : BaseViewModel<SettingsState, SettingsIntent, SettingsEffect>(SettingsState(appVersion = appInfoManager.versionName)) {

    init {
        observe(observeDisplaySettingsUseCase()) { settings ->
            updateState {
                copy(fontLevel = FontLevelValue.of(settings.fontLevel), themeMode = ThemeModeValue.of(settings.themeMode))
            }
        }
        observe(observeAppShellSettingsUseCase()) { settings ->
            updateState { copy(lastExportedAt = settings.lastExportedAt, isAnalyticsEnabled = settings.isAnalyticsEnabled) }
        }
        observe(observeReminderSettingsUseCase()) { settings ->
            updateState {
                copy(
                    isMoonDaysEnabled = settings.isMoonDaysEnabled,
                    isOccasionsEnabled = settings.isOccasionsEnabled,
                    isAnniversariesEnabled = settings.isAnniversariesEnabled,
                )
            }
        }
        observe(observeMindfulnessSettingsUseCase()) { settings -> updateState { copy(isBellEnabled = settings.isEnabled) } }
        observe(observeDevoteeInfoUseCase()) { info -> updateState { copy(devoteeName = info.fullName.ifBlank { null }) } }
        observe(permissionManager.notification) { status ->
            updateState { copy(isNotificationBlocked = status != PermissionStatus.GRANTED) }
        }
        loadContentInfo()
    }

    override fun onIntent(intent: SettingsIntent) = when (intent) {
        SettingsIntent.NavigateToDisplaySettings -> sendEffect(SettingsEffect.NavigateToDisplaySettings)
        SettingsIntent.NavigateToNotificationSettings -> sendEffect(SettingsEffect.NavigateToNotificationSettings)
        SettingsIntent.NavigateToWidgetSettings -> sendEffect(SettingsEffect.NavigateToWidgetSettings)
        SettingsIntent.NavigateToDevoteeInfo -> sendEffect(SettingsEffect.NavigateToDevoteeInfo)
        SettingsIntent.NavigateToBackup -> sendEffect(SettingsEffect.NavigateToBackup)
        SettingsIntent.NavigateToContentInfo -> sendEffect(SettingsEffect.NavigateToContentInfo)
        SettingsIntent.NavigateToAbout -> sendEffect(SettingsEffect.NavigateToAbout)
        SettingsIntent.NavigateBack -> sendEffect(SettingsEffect.NavigateBack)
        is SettingsIntent.ToggleAnalytics -> toggleAnalytics(intent.isEnabled)
        SettingsIntent.SettingsShown -> loadWidgets()
    }

    private fun <T> observe(flow: Flow<T>, onEach: (T) -> Unit) {
        viewModelScope.launch {
            flow.collectCatching(
                block = { onEach(it) },
                catch = { e -> log(tag).w(e) { "Observe settings failed" } },
            )
        }
    }

    private fun loadContentInfo() {
        viewModelScope.launch {
            getContentInfoUseCase()
                .onSuccess { info -> updateState { copy(contentVersion = info.contentVersion, contentDate = info.updatedAt) } }
                .onFailure { e -> log(tag).w(e) { "Load content info failed" } }
        }
    }

    private fun loadWidgets() {
        val widgetManager = widgetManager ?: return
        viewModelScope.launch {
            val types = WidgetTypeValue.of(widgetManager.installedTypes())
            updateState { copy(widgetTypes = types) }
        }
    }

    private fun toggleAnalytics(isEnabled: Boolean) {
        val previous = state.value.isAnalyticsEnabled
        updateState { copy(isAnalyticsEnabled = isEnabled) }
        viewModelScope.launch {
            toggleAnalyticsUseCase(isEnabled).onFailure { e ->
                log(tag).e(e) { "Toggle analytics failed" }
                updateState { copy(isAnalyticsEnabled = previous) }
                sendEffect(SettingsEffect.ShowMessage(Res.string.settings_chua_luu_duoc))
            }
        }
    }
}
