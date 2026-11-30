package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashEffect
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashIntent
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashState
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state.SplashTarget
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class SplashViewModel(
    private val dataStoreManager: DataStoreManager,
) : BaseViewModel<SplashState, SplashIntent, SplashEffect>(SplashState()) {
    init {
        chooseTarget()
    }

    override fun onIntent(intent: SplashIntent) = Unit

    private fun chooseTarget() {
        viewModelScope.launch {
            val prefsReady = async {
                withTimeoutOrNull(MAX_WAIT_MILLIS) {
                    dataStoreManager.appShell.filterNotNull().first()
                    dataStoreManager.meditation.filterNotNull().first()
                }
            }
            delay(MIN_SHOW_MILLIS)
            prefsReady.await()
            val isOnboardingDone = dataStoreManager.appShell.value?.isOnboardingDone ?: false
            val hasActiveSession = dataStoreManager.meditation.value?.activeSession != null
            val target = when {
                !isOnboardingDone -> SplashTarget.ONBOARDING
                hasActiveSession -> SplashTarget.MEDITATION
                else -> SplashTarget.MAIN
            }
            updateState { copy(target = target) }
        }
    }

    companion object {
        const val MIN_SHOW_MILLIS = 960L
        const val MAX_WAIT_MILLIS = 1_600L
    }
}
