package com.decoutkhanqindev.hoadang.feature.onboarding.di

import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.SplashViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val featureOnboardingModule = module {
    viewModelOf(::SplashViewModel)
}
