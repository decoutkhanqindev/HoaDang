package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.GetReminderOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SaveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ToggleOccasionReminderUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.model.reminder.toToggleUiModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.state.FestivalRemindersEffect
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.state.FestivalRemindersIntent
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.state.FestivalRemindersState
import kotlinx.coroutines.launch

class FestivalRemindersViewModel(
    observeReminderSettingsUseCase: ObserveReminderSettingsUseCase,
    private val saveReminderSettingsUseCase: SaveReminderSettingsUseCase,
    private val toggleOccasionReminderUseCase: ToggleOccasionReminderUseCase,
    private val getReminderOccasionsUseCase: GetReminderOccasionsUseCase,
) : BaseViewModel<FestivalRemindersState, FestivalRemindersIntent, FestivalRemindersEffect>(FestivalRemindersState()) {

    private var reminder: ReminderSettings? = null
    private var occasions: List<Occasion> = emptyList()

    init {
        viewModelScope.launch {
            observeReminderSettingsUseCase().collectCatching(
                block = { settings ->
                    reminder = settings
                    showSettings()
                },
                catch = { e -> log(tag).w(e) { "Observe reminder settings failed" } },
            )
        }
        viewModelScope.launch {
            getReminderOccasionsUseCase()
                .onSuccess { list ->
                    occasions = list
                    showSettings()
                }
                .onFailure { e -> log(tag).w(e) { "Load reminder occasions failed" } }
        }
    }

    override fun onIntent(intent: FestivalRemindersIntent) = when (intent) {
        is FestivalRemindersIntent.ToggleAll -> toggleAll(intent.isEnabled)
        is FestivalRemindersIntent.ToggleOccasion -> toggleOccasion(intent.occasionId, intent.isEnabled)
        FestivalRemindersIntent.NavigateBack -> sendEffect(FestivalRemindersEffect.NavigateBack)
    }

    private fun showSettings() {
        val settings = reminder ?: return
        val items = occasions.map { it.toToggleUiModel(isEnabled = settings.occasionEnabled[it.id] ?: it.isReminderDefault) }
        updateState {
            copy(
                isAllEnabled = settings.isOccasionsEnabled,
                enabledCount = items.count { it.isEnabled },
                totalCount = items.size,
                items = items,
                daysBefore = settings.occasionDaysBefore.sortedDescending(),
                time = settings.occasionTime,
            )
        }
    }

    private fun toggleAll(isEnabled: Boolean) {
        val updated = reminder?.copy(isOccasionsEnabled = isEnabled) ?: return
        reminder = updated
        showSettings()
        viewModelScope.launch {
            saveReminderSettingsUseCase(updated).onFailure { e -> log(tag).e(e) { "Save occasion reminders failed" } }
        }
    }

    private fun toggleOccasion(occasionId: String, isEnabled: Boolean) {
        val current = reminder ?: return
        if (!current.isOccasionsEnabled) return
        reminder = current.copy(occasionEnabled = current.occasionEnabled + (occasionId to isEnabled))
        showSettings()
        viewModelScope.launch {
            toggleOccasionReminderUseCase(occasionId, isEnabled).onFailure { e -> log(tag).e(e) { "Toggle occasion reminder failed" } }
        }
    }
}
