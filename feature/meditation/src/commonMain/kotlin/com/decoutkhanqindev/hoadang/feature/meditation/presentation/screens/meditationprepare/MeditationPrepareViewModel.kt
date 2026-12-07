package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.state.MeditationPrepareEffect
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.state.MeditationPrepareIntent
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.state.MeditationPrepareState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Clock

class MeditationPrepareViewModel(
    private val clock: Clock,
) : BaseViewModel<MeditationPrepareState, MeditationPrepareIntent, MeditationPrepareEffect>(MeditationPrepareState()) {
    private val startedAt = clock.now()
    private var countdownJob: Job? = null
    private var isLeaving = false

    init {
        countdownJob = viewModelScope.launch {
            while (true) {
                val elapsedMillis = (clock.now() - startedAt).inWholeMilliseconds
                val secondsLeft = MeditationSettings.PREPARE_SECONDS - (elapsedMillis / MILLIS_PER_SECOND).toInt()
                if (secondsLeft <= 0) break
                updateState { copy(secondsLeft = secondsLeft) }
                delay(MILLIS_PER_SECOND - elapsedMillis % MILLIS_PER_SECOND)
            }
            leave(MeditationPrepareEffect.NavigateToMeditation)
        }
    }

    override fun onIntent(intent: MeditationPrepareIntent) = when (intent) {
        MeditationPrepareIntent.NavigateToMeditation -> leave(MeditationPrepareEffect.NavigateToMeditation)
        MeditationPrepareIntent.NavigateBack -> leave(MeditationPrepareEffect.NavigateBack)
    }

    private fun leave(effect: MeditationPrepareEffect) {
        if (isLeaving) return
        isLeaving = true
        countdownJob?.cancel()
        sendEffect(effect)
    }

    companion object {
        const val MILLIS_PER_SECOND = 1_000L
    }
}
