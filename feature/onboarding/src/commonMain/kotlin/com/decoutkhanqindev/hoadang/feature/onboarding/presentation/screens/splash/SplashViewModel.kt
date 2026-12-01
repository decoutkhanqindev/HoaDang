package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.domain.model.LaunchState
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveLaunchStateUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashEffect
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashIntent
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashState
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashTarget
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class SplashViewModel(
    private val observeLaunchStateUseCase: ObserveLaunchStateUseCase,
) : BaseViewModel<SplashState, SplashIntent, SplashEffect>(SplashState()) {
    private val entranceShown = CompletableDeferred<Unit>()

    init {
        chooseTarget()
    }

    override fun onIntent(intent: SplashIntent) {
        when (intent) {
            SplashIntent.EntranceShown -> entranceShown.complete(Unit)
        }
    }

    private fun chooseTarget() {
        viewModelScope.launch {
            var latest: LaunchState? = null
            val firstRead = CompletableDeferred<Unit>()
            val reading = launch {
                observeLaunchStateUseCase().collectCatching(
                    block = { state ->
                        latest = state
                        firstRead.complete(Unit)
                    },
                    catch = { e -> log(tag).w(e) { "Read launch state failed" } },
                )
            }
            val prefsReady = async { withTimeoutOrNull(MAX_WAIT_MILLIS) { firstRead.await() } }
            entranceShown.await()
            delay(HOLD_AFTER_ENTRANCE_MILLIS)
            prefsReady.await()
            reading.cancel()
            val launch = latest
            val isOnboardingDone = launch?.isOnboardingDone ?: false
            val hasActiveSession = launch?.hasActiveMeditation ?: false
            val target = when {
                !isOnboardingDone -> SplashTarget.ONBOARDING
                hasActiveSession -> SplashTarget.MEDITATION
                else -> SplashTarget.MAIN
            }
            updateState { copy(target = target) }
        }
    }

    companion object {
        const val HOLD_AFTER_ENTRANCE_MILLIS = 500L
        const val MAX_WAIT_MILLIS = 1_600L
    }
}
