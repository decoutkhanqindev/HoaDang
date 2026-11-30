package com.decoutkhanqindev.hoadang.shared.di

import com.decoutkhanqindev.hoadang.core.content.di.contentModule
import com.decoutkhanqindev.hoadang.core.data.di.dataModule
import com.decoutkhanqindev.hoadang.core.database.di.databaseModule
import com.decoutkhanqindev.hoadang.core.datastore.di.datastoreModule
import com.decoutkhanqindev.hoadang.feature.calendar.di.featureCalendarModule
import com.decoutkhanqindev.hoadang.feature.meditation.di.featureMeditationModule
import com.decoutkhanqindev.hoadang.feature.occasion.di.featureOccasionModule
import com.decoutkhanqindev.hoadang.feature.onboarding.di.featureOnboardingModule
import com.decoutkhanqindev.hoadang.feature.practice.di.featurePracticeModule
import com.decoutkhanqindev.hoadang.feature.prayer.di.featurePrayerModule
import com.decoutkhanqindev.hoadang.feature.settings.di.featureSettingsModule
import com.decoutkhanqindev.hoadang.feature.sutra.di.featureSutraModule
import com.decoutkhanqindev.hoadang.feature.today.di.featureTodayModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module

internal fun appModules(platformModule: Module): List<Module> = listOf(
    platformModule,
    commonModule,
    databaseModule,
    datastoreModule,
    contentModule,
    dataModule,
    domainModule,
    featureOnboardingModule,
    featureTodayModule,
    featureCalendarModule,
    featureOccasionModule,
    featurePrayerModule,
    featurePracticeModule,
    featureSutraModule,
    featureMeditationModule,
    featureSettingsModule,
)

internal fun initKoin(platformModule: Module): KoinApplication = startKoin {
    modules(appModules(platformModule))
}
