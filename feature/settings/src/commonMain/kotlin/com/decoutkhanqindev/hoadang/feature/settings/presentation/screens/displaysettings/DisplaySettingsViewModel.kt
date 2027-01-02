package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.collectLatestCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.common.lunarDateText
import com.decoutkhanqindev.hoadang.core.common.weekdayName
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import com.decoutkhanqindev.hoadang.core.domain.model.DayInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DisplaySettings
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.SaveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDisplaySettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.SaveDisplaySettingsUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.core.ui.trackReadingSettingsChange
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.InterestValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.MiniLeafUiModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.ReaderBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state.DisplaySettingsEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state.DisplaySettingsIntent
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state.DisplaySettingsState
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.settings_chua_luu_duoc
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class DisplaySettingsViewModel(
    private val observeDisplaySettingsUseCase: ObserveDisplaySettingsUseCase,
    private val saveDisplaySettingsUseCase: SaveDisplaySettingsUseCase,
    private val observeReaderSettingsUseCase: ObserveReaderSettingsUseCase,
    private val saveReaderSettingsUseCase: SaveReaderSettingsUseCase,
    private val getCalendarDayUseCase: GetCalendarDayUseCase,
    private val analytics: Analytics,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<DisplaySettingsState, DisplaySettingsIntent, DisplaySettingsEffect>(DisplaySettingsState()) {

    private var displaySettings: DisplaySettings? = null
    private var readerSettings: ReaderSettings? = null

    init {
        viewModelScope.launch {
            observeDisplaySettingsUseCase().collectLatestCatching(
                block = { settings -> showSettings(settings) },
                catch = { e -> log(tag).e(e) { "Observe display settings failed" } },
            )
        }
        viewModelScope.launch {
            observeReaderSettingsUseCase().collectLatestCatching(
                block = { settings -> showReaderSettings(settings) },
                catch = { e -> log(tag).w(e) { "Observe reader settings failed" } },
            )
        }
        loadPreview()
    }

    override fun onIntent(intent: DisplaySettingsIntent) = when (intent) {
        is DisplaySettingsIntent.SelectFontLevel -> saveSettings { copy(fontLevel = intent.level.key) }
        is DisplaySettingsIntent.SelectInterest -> saveSettings { copy(interest = intent.interest.key) }
        is DisplaySettingsIntent.ToggleHaptic -> saveSettings { copy(isHapticEnabled = intent.isEnabled) }
        is DisplaySettingsIntent.SelectReaderBackground -> selectReaderBackground(intent.background)
        DisplaySettingsIntent.NavigateBack -> sendEffect(DisplaySettingsEffect.NavigateBack)
    }

    private fun showSettings(settings: DisplaySettings) {
        displaySettings = settings
        updateState {
            copy(
                fontLevel = FontLevelValue.of(settings.fontLevel),
                interest = InterestValue.of(settings.interest),
                isHapticEnabled = settings.isHapticEnabled,
            )
        }
    }

    private fun showReaderSettings(settings: ReaderSettings) {
        readerSettings = settings
        updateState { copy(readerBackground = ReaderBackgroundValue.fromDomain(settings.background)) }
    }

    private fun loadPreview() {
        viewModelScope.launch {
            getCalendarDayUseCase(clock.todayIn(timeZone()))
                .onSuccess { dayInfo -> updateState { copy(preview = dayInfo.toMiniLeafUiModel()) } }
                .onFailure { e -> log(tag).w(e) { "Load preview day failed" } }
        }
    }

    private fun saveSettings(change: DisplaySettings.() -> DisplaySettings) {
        viewModelScope.launch {
            val previous = displaySettings ?: suspendRunCatching { observeDisplaySettingsUseCase().first() }
                .onFailure { e -> log(tag).e(e) { "Read display settings before saving failed" } }
                .getOrNull() ?: return@launch
            val updated = previous.change()
            showSettings(updated)
            saveDisplaySettingsUseCase(updated).onFailure { e ->
                log(tag).e(e) { "Save display settings failed" }
                showSettings(previous)
                sendEffect(DisplaySettingsEffect.ShowMessage(Res.string.settings_chua_luu_duoc))
            }
        }
    }

    private fun selectReaderBackground(background: ReaderBackgroundValue) {
        viewModelScope.launch {
            val previous = readerSettings ?: suspendRunCatching { observeReaderSettingsUseCase().first() }
                .onFailure { e -> log(tag).e(e) { "Read reader settings before saving failed" } }
                .getOrNull() ?: return@launch
            val updated = previous.copy(background = background.toDomain())
            updateState { copy(readerBackground = background) }
            saveReaderSettingsUseCase(updated)
                .onSuccess { analytics.trackReadingSettingsChange(previous, updated) }
                .onFailure { e ->
                    log(tag).e(e) { "Save reader background failed" }
                    showReaderSettings(previous)
                    sendEffect(DisplaySettingsEffect.ShowMessage(Res.string.settings_chua_luu_duoc))
                }
        }
    }
}

private fun DayInfo.toMiniLeafUiModel(): MiniLeafUiModel = MiniLeafUiModel(
    weekday = weekdayName(day.date).uppercase(),
    monthYear = "${day.date.month.number} · ${day.date.year}",
    solarDay = day.date.day.toString(),
    lunarDate = lunarDateText(day.lunar.day, day.lunar.month, day.lunar.isLeapMonth),
    lunarYear = canChiName(day.yearCanChi),
)
