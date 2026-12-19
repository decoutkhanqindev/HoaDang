package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetStyle
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.BuildWidgetSnapshotUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.GetCountdownTargetsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.ObserveWidgetSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.SaveWidgetSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetManager
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.core.platform.widget.toWidgetRender
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.settings.WidgetTypeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetTextColorValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetTextSizeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetWideModeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.toUiModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.state.WidgetSettingsEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.state.WidgetSettingsIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.state.WidgetSettingsState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_chua_luu_duoc
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.math.roundToInt
import kotlin.time.Clock

class WidgetSettingsViewModel(
    private val observeWidgetSettingsUseCase: ObserveWidgetSettingsUseCase,
    private val saveWidgetSettingsUseCase: SaveWidgetSettingsUseCase,
    private val buildWidgetSnapshotUseCase: BuildWidgetSnapshotUseCase,
    private val getCountdownTargetsUseCase: GetCountdownTargetsUseCase,
    private val widgetManager: WidgetManager?,
    appInfoManager: AppInfoManager,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<WidgetSettingsState, WidgetSettingsIntent, WidgetSettingsEffect>(
    WidgetSettingsState(isIos = appInfoManager.isIos),
) {

    private var settings: WidgetSettings? = null
    private var snapshot: WidgetSnapshot? = null
    private var saveJob: Job? = null

    init {
        load()
    }

    override fun onIntent(intent: WidgetSettingsIntent) = when (intent) {
        is WidgetSettingsIntent.SelectWidgetType -> selectType(intent.type)
        is WidgetSettingsIntent.SelectBackground -> changeStyle { copy(background = intent.background.key) }
        is WidgetSettingsIntent.ChangeOpacity -> changeStyle(isDebounced = true) { copy(opacity = intent.percent / PERCENT) }
        is WidgetSettingsIntent.SelectTextColor -> changeStyle { copy(textColor = intent.textColor.key) }
        is WidgetSettingsIntent.SelectTextSize -> changeStyle { copy(textSize = intent.textSize.key) }
        is WidgetSettingsIntent.ToggleEventLine -> changeStyle { copy(isEventLineVisible = intent.isEnabled) }
        is WidgetSettingsIntent.SelectWideMode -> changeSettings { copy(wideMode = intent.wideMode.key) }
        is WidgetSettingsIntent.SelectCountdownTarget -> changeSettings(isSnapshotRebuilt = true) { copy(countdownTarget = intent.id) }
        WidgetSettingsIntent.ShowHowTo -> updateState { copy(showHowTo = true) }
        WidgetSettingsIntent.DismissHowTo -> updateState { copy(showHowTo = false) }
        WidgetSettingsIntent.NavigateBack -> sendEffect(WidgetSettingsEffect.NavigateBack)
    }

    private fun load() {
        viewModelScope.launch {
            val installed = widgetManager?.installedTypes().orEmpty()
            val type = WidgetTypeValue.of(installed).firstOrNull() ?: WidgetTypeValue.DAY_WIDE
            updateState { copy(type = type) }
            suspendRunCatching { observeWidgetSettingsUseCase().first() }
                .onSuccess { loaded ->
                    settings = loaded
                    showSettings()
                }
                .onFailure { e -> log(tag).w(e) { "Load widget settings failed" } }
            rebuildSnapshot()
        }
        viewModelScope.launch {
            getCountdownTargetsUseCase()
                .onSuccess { targets -> updateState { copy(countdownTargets = targets.map { it.toUiModel() }) } }
                .onFailure { e -> log(tag).w(e) { "Load countdown targets failed" } }
        }
    }

    private fun selectType(type: WidgetTypeValue) {
        updateState { copy(type = type) }
        showSettings()
    }

    private fun showSettings() {
        val current = settings ?: return
        val style = current.styles[state.value.type.key] ?: WidgetRender.DEFAULT_STYLE
        updateState {
            copy(
                background = WidgetBackgroundValue.of(style.background),
                opacityPercent = (style.opacity * PERCENT).roundToInt(),
                textColor = WidgetTextColorValue.of(style.textColor),
                textSize = WidgetTextSizeValue.of(style.textSize),
                isEventLineVisible = style.isEventLineVisible,
                wideMode = WidgetWideModeValue.of(current.wideMode),
                countdownTargetId = current.countdownTarget,
                preview = snapshot?.copy(settings = current)?.toWidgetRender(type.key),
            )
        }
    }

    private fun changeStyle(isDebounced: Boolean = false, change: WidgetStyle.() -> WidgetStyle) {
        val key = state.value.type.key
        changeSettings(isDebounced = isDebounced) {
            val style = styles[key] ?: WidgetRender.DEFAULT_STYLE
            copy(styles = styles + (key to style.change()))
        }
    }

    private fun changeSettings(
        isDebounced: Boolean = false,
        isSnapshotRebuilt: Boolean = false,
        change: WidgetSettings.() -> WidgetSettings,
    ) {
        val previous = settings ?: return
        val updated = previous.change()
        settings = updated
        showSettings()
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            if (isDebounced) delay(SAVE_DELAY_MILLIS)
            saveWidgetSettingsUseCase(updated).onFailure { e ->
                log(tag).e(e) { "Save widget settings failed" }
                if (!isActive) return@launch
                settings = previous
                showSettings()
                sendEffect(WidgetSettingsEffect.ShowMessage(Res.string.settings_chua_luu_duoc))
            }
            if (isSnapshotRebuilt) rebuildSnapshot()
        }
    }

    private suspend fun rebuildSnapshot() {
        buildWidgetSnapshotUseCase(clock.todayIn(timeZone()))
            .onSuccess { built ->
                snapshot = built
                showSettings()
            }
            .onFailure { e -> log(tag).w(e) { "Build widget preview failed" } }
    }

    companion object {
        const val SAVE_DELAY_MILLIS = 300L
        const val PERCENT = 100f
    }
}
