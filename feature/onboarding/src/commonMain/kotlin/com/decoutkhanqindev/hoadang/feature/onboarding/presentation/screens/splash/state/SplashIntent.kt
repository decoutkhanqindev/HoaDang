package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.state

sealed interface SplashIntent {
    data object EntranceShown : SplashIntent
}
