package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.usecase.practice.ObserveTodayPracticeUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.state.MeditationDoneEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.state.MeditationDoneIntent
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.state.MeditationDoneState
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class MeditationDoneViewModel(
    actualMinutes: Int,
    private val observeTodayPracticeUseCase: ObserveTodayPracticeUseCase,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<MeditationDoneState, MeditationDoneIntent, MeditationDoneEffect>(MeditationDoneState(actualMinutes = actualMinutes)) {

    init {
        viewModelScope.launch {
            observeTodayPracticeUseCase(clock.now().toLocalDateTime(timeZone()).date).collectCatching(
                block = { stats -> updateState { copy(todayMinutes = stats.meditationMinutes) } },
                catch = { e -> log(tag).w(e) { "Observe today practice failed" } },
            )
        }
    }

    override fun onIntent(intent: MeditationDoneIntent) = when (intent) {
        MeditationDoneIntent.NavigateToPractice -> sendEffect(MeditationDoneEffect.NavigateToPractice)
    }
}
