package com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.ObserveOccasionsUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.state.FestivalsEffect
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.state.FestivalsIntent
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.state.FestivalsState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration

class FestivalsViewModel(
    private val observeOccasionsUseCase: ObserveOccasionsUseCase,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<FestivalsState, FestivalsIntent, FestivalsEffect>(FestivalsState()) {

    private var occasionsJob: Job? = null
    private var clockJob: Job? = null

    init {
        val today = now().date
        loadOccasions(today, isRetry = false)
        runClock()
    }

    override fun onIntent(intent: FestivalsIntent) {
        when (intent) {
            is FestivalsIntent.NavigateToFestival -> sendEffect(FestivalsEffect.NavigateToFestival(intent.occasionId))
            is FestivalsIntent.NavigateToPrayer -> sendEffect(
                FestivalsEffect.NavigateToPrayer(intent.prayerId, intent.date.toString())
            )
            is FestivalsIntent.NavigateToPrayerSearch -> sendEffect(FestivalsEffect.NavigateToPrayerSearch)
            is FestivalsIntent.NavigateToPrayers -> sendEffect(FestivalsEffect.NavigateToPrayers)
            is FestivalsIntent.Retry -> retry()
        }
    }

    private fun loadOccasions(today: LocalDate, isRetry: Boolean) {
        occasionsJob?.cancel()
        if (isRetry) updateState { copy(isLoading = true, hasError = false) }
        occasionsJob = viewModelScope.launch {
            observeOccasionsUseCase(today).collectCatching(
                block = { instances ->
                    val sections = buildFestivalSections(instances)
                    updateState {
                        copy(
                            isLoading = false,
                            hasError = false,
                            upcoming = sections.upcoming,
                            yearRows = sections.yearRows,
                        )
                    }
                },
                catch = { e ->
                    log(tag).w(e) { "Observe occasions failed" }
                    updateState { copy(isLoading = false, hasError = true) }
                },
            )
        }
    }

    private fun retry() {
        loadOccasions(now().date, isRetry = true)
    }

    private fun runClock() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (true) {
                delay(untilMidnight())
                loadOccasions(now().date, isRetry = false)
            }
        }
    }

    private fun untilMidnight(): Duration {
        val instant = clock.now()
        val zone = timeZone()
        val local = instant.toLocalDateTime(zone)
        val midnight = local.date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(zone)
        return midnight - instant
    }

    private fun now(): LocalDateTime = clock.now().toLocalDateTime(timeZone())

}
