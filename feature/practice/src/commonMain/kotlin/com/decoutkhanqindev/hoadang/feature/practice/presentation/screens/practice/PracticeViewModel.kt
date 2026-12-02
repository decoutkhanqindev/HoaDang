package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObserveInProgressUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObservePracticeSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObserveTodayPracticeUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.sutra.GetSutraCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.practice.MalaProgressUiModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.practice.toMindfulnessSummaryUiModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.practice.toReadingProgressUiModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice.state.PracticeEffect
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice.state.PracticeIntent
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice.state.PracticeState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration

@OptIn(ExperimentalCoroutinesApi::class)
class PracticeViewModel(
    private val observePracticeSettingsUseCase: ObservePracticeSettingsUseCase,
    private val observeTodayPracticeUseCase: ObserveTodayPracticeUseCase,
    private val observeInProgressUseCase: ObserveInProgressUseCase,
    private val observeMindfulnessSettingsUseCase: ObserveMindfulnessSettingsUseCase,
    private val getSutraCategoriesUseCase: GetSutraCategoriesUseCase,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<PracticeState, PracticeIntent, PracticeEffect>(PracticeState()) {
    private val today = MutableStateFlow(currentDate())

    init {
        observePractice()
        observeExtras()
        loadSutraCount()
        runClock()
    }

    override fun onIntent(intent: PracticeIntent) = when (intent) {
        PracticeIntent.NavigateToInstrument -> sendEffect(PracticeEffect.NavigateToInstrument)
        PracticeIntent.NavigateToMala -> sendEffect(PracticeEffect.NavigateToMala)
        PracticeIntent.NavigateToSutras -> sendEffect(PracticeEffect.NavigateToSutras)
        PracticeIntent.NavigateToMeditation -> sendEffect(PracticeEffect.NavigateToMeditation)
        PracticeIntent.NavigateToMindfulnessBell -> sendEffect(PracticeEffect.NavigateToMindfulnessBell)
        is PracticeIntent.NavigateToReader -> sendEffect(PracticeEffect.NavigateToReader(intent.contentId))
    }

    private fun observePractice() {
        viewModelScope.launch {
            today.flatMapLatest { day ->
                combine(observePracticeSettingsUseCase(), observeTodayPracticeUseCase(day)) { settings, stats ->
                    Triple(day, settings, stats)
                }
            }.collectCatching(
                block = { (day, settings, stats) ->
                    val progress = settings.malaProgress
                    updateState {
                        copy(
                            isLoading = false,
                            malaInProgress = MalaProgressUiModel(progress.bead, settings.mala.beadsPerRound, progress.round)
                                .takeIf { progress.isInProgress },
                            todayStrikes = settings.strikes.today.takeIf { settings.strikes.date == day } ?: 0,
                            todayBeads = stats.beadCount,
                        )
                    }
                },
                catch = { e ->
                    log(tag).w(e) { "Observe practice failed" }
                    updateState { copy(isLoading = false) }
                },
            )
        }
    }

    private fun observeExtras() {
        viewModelScope.launch {
            observeInProgressUseCase().collectCatching(
                block = { inProgress -> updateState { copy(readingInProgress = inProgress?.toReadingProgressUiModel()) } },
                catch = { e -> log(tag).w(e) { "Observe reading in progress failed" } },
            )
        }
        viewModelScope.launch {
            observeMindfulnessSettingsUseCase().collectCatching(
                block = { settings -> updateState { copy(mindfulness = settings.toMindfulnessSummaryUiModel()) } },
                catch = { e -> log(tag).w(e) { "Observe mindfulness settings failed" } },
            )
        }
    }

    private fun loadSutraCount() {
        viewModelScope.launch {
            getSutraCategoriesUseCase()
                .onSuccess { categories -> updateState { copy(sutraCount = categories.sumOf { it.count }) } }
                .onFailure { e -> log(tag).w(e) { "Read sutra categories failed" } }
        }
    }

    private fun runClock() {
        viewModelScope.launch {
            while (true) {
                delay(untilMidnight())
                today.value = currentDate()
            }
        }
    }

    private fun untilMidnight(): Duration {
        val instant = clock.now()
        val zone = timeZone()
        return instant.toLocalDateTime(zone).date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone) - instant
    }

    private fun currentDate(): LocalDate = clock.now().toLocalDateTime(timeZone()).date
}
