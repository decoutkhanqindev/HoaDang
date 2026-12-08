package com.decoutkhanqindev.hoadang.shared.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.ResultEffect
import androidx.navigation3.runtime.result.rememberResultEventBus
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.navigation.NavResult
import com.decoutkhanqindev.hoadang.core.ui.LocalSharedTransitionScope
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.AboutDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.BackupDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.ContentInfoDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.DateConverterDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.DayDetailDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.DeceasedFormDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.DevoteeInfoDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.DisplaySettingsDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.EventFormDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.ExactAlarmDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.FestivalDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.FestivalRemindersDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.HolidaysDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.InstrumentDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.MainDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.MalaDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.MeditationDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.MeditationDoneDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.MeditationPrepareDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.MeditationSetupDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.MemorialDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.MindfulnessBellDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.NotificationSettingsDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.OnboardingDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.PortraitCropDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.PrayerCategoryDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.PrayerDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.PrayerSearchDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.ReaderDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.SettingsDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.SplashDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.SutraDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.SutraListDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.SutraSearchDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.SutrasDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.WidgetSettingsDestination
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.navigation.appSavedStateConfiguration
import com.decoutkhanqindev.hoadang.core.ui.AppTagProvider
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.core.ui.navigateToStack
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.DateConverterScreen
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.DeceasedFormScreen
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.EventFormScreen
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.HolidaysScreen
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.MemorialScreen
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.PortraitCropScreen
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.exactalarm.ExactAlarmScreen
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.MeditationScreen
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.MeditationDoneScreen
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationprepare.MeditationPrepareScreen
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.MeditationSetupScreen
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.MindfulnessBellScreen
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festival.FestivalScreen
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivalreminders.FestivalRemindersScreen
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.OnboardingScreen
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.splash.SplashScreen
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.InstrumentScreen
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.MalaScreen
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.PrayerScreen
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.PrayerCategoryScreen
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayersearch.PrayerSearchScreen
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.ReaderScreen
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.AboutScreen
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.backup.BackupScreen
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.ContentInfoScreen
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.DevoteeInfoScreen
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.DisplaySettingsScreen
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.NotificationSettingsScreen
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.SettingsScreen
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.WidgetSettingsScreen
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.SutraScreen
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.SutraListScreen
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutras.SutrasScreen
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutrasearch.SutraSearchScreen
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.DayDetailScreen

@Composable
fun AppNavDisplay(
    launchRequest: LaunchRequest?,
    onLaunchRequestHandled: () -> Unit,
) {
    val backStack = rememberNavBackStack(appSavedStateConfiguration, SplashDestination)
    val resultEventBus = rememberResultEventBus()
    val motionLevel = LocalMotionLevel.current
    val screenMotion = remember { ScreenMotion(predictiveDurationMillis = AppMotion.DurationMillis.Base) }
    val toastState = rememberAppToastState()

    ResultEffect<NavResult.ShowMessage>(resultEventBus) { toastState.show(it.text) }

    SideEffect(launchRequest) {
        if (launchRequest == null) return@SideEffect
        when (backStack.firstOrNull()) {
            is SplashDestination -> Unit
            is MainDestination -> {
                backStack.navigateToStack(launchBackStack(launchRequest.target))
                onLaunchRequestHandled()
            }
            else -> onLaunchRequestHandled()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavDisplay(
            entries = rememberDecoratedNavEntries(
                backStack = backStack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                    rememberResultEventBusNavEntryDecorator(resultEventBus),
                    rememberScreenAnimatedScopeNavEntryDecorator(screenMotion),
                ),
                entryProvider = entryProvider {
                    screen<SplashDestination>(metadata = ScreenTransitions.crossfadeMetadata) { SplashScreen(backStack, mainStack = launchBackStack(launchRequest?.target)) }
                    screen<OnboardingDestination>(metadata = ScreenTransitions.crossfadeMetadata) { OnboardingScreen(backStack) }
                    screen<MainDestination> { dest ->
                        MainNavDisplay(
                            backStack = backStack,
                            initialTab = MainTabValue.entries.firstOrNull { it.name == dest.initialTab } ?: MainTabValue.TODAY,
                            resultEventBus = resultEventBus,
                        )
                    }
                    screen<DayDetailDestination> { dest -> DayDetailScreen(backStack, dest.dateIso) }
                    screen<DateConverterDestination> { dest -> DateConverterScreen(backStack, dest.direction) }
                    screen<HolidaysDestination> { HolidaysScreen(backStack) }
                    screen<DeceasedFormDestination> { dest ->
                        DeceasedFormScreen(
                            backStack = backStack,
                            deceasedId = dest.deceasedId,
                            lunarDay = dest.lunarDay,
                            lunarMonth = dest.lunarMonth,
                            lunarYear = dest.lunarYear,
                            isLeapMonth = dest.isLeapMonth,
                            onMessage = { resultEventBus.sendResult(NavResult.ShowMessage(it)) },
                        )
                    }
                    screen<MemorialDestination> { dest ->
                        MemorialScreen(
                            backStack = backStack,
                            deceasedId = dest.deceasedId,
                            onDeleteRequested = { deceasedId ->
                                resultEventBus.sendResult(NavResult.DeceasedDeleteRequested(deceasedId))
                                resultEventBus.sendResult(NavResult.MainTabRequested(MainTabValue.MEMORIALS))
                                backStack.navigateTo(backStack.first())
                            },
                            onMessage = { resultEventBus.sendResult(NavResult.ShowMessage(it)) },
                        )
                    }
                    screen<EventFormDestination> { dest ->
                        EventFormScreen(
                            backStack = backStack,
                            eventId = dest.eventId,
                            dateIso = dest.dateIso,
                            onDeleteRequested = { eventId ->
                                resultEventBus.sendResult(NavResult.EventDeleteRequested(eventId))
                                resultEventBus.sendResult(NavResult.MainTabRequested(MainTabValue.MEMORIALS))
                                backStack.navigateTo(backStack.first())
                            },
                            onMessage = { resultEventBus.sendResult(NavResult.ShowMessage(it)) },
                        )
                    }
                    screen<PortraitCropDestination> { dest ->
                        PortraitCropScreen(
                            backStack = backStack,
                            sourcePath = dest.sourcePath,
                            onCropped = { resultEventBus.sendResult(NavResult.PortraitCropped(it)) },
                            onMessage = { resultEventBus.sendResult(NavResult.ShowMessage(it)) },
                        )
                    }
                    screen<FestivalDestination> { dest -> FestivalScreen(backStack, dest.occasionId) }
                    screen<PrayerSearchDestination> { PrayerSearchScreen(backStack) }
                    screen<PrayerCategoryDestination> { dest -> PrayerCategoryScreen(backStack, dest.categoryId) }
                    screen<PrayerDestination> { dest ->
                        PrayerScreen(
                            backStack = backStack,
                            prayerId = dest.prayerId,
                            dateIso = dest.dateIso,
                            deceasedId = dest.deceasedId,
                            source = dest.source,
                            onMessage = { resultEventBus.sendResult(NavResult.ShowMessage(it)) },
                        )
                    }
                    screen<ReaderDestination> { dest ->
                        ReaderScreen(
                            backStack = backStack,
                            contentType = dest.contentType,
                            contentId = dest.contentId,
                            onMessage = { resultEventBus.sendResult(NavResult.ShowMessage(it)) },
                        )
                    }
                    screen<InstrumentDestination> { InstrumentScreen(backStack) }
                    screen<MalaDestination> { MalaScreen(backStack) }
                    screen<SutrasDestination> { SutrasScreen(backStack) }
                    screen<SutraListDestination> { dest -> SutraListScreen(backStack, dest.categoryId) }
                    screen<SutraDestination> { dest ->
                        SutraScreen(
                            backStack = backStack,
                            sutraId = dest.sutraId,
                            onMessage = { resultEventBus.sendResult(NavResult.ShowMessage(it)) },
                        )
                    }
                    screen<SutraSearchDestination> { SutraSearchScreen(backStack) }
                    screen<MeditationSetupDestination> { MeditationSetupScreen(backStack) }
                    screen<MeditationPrepareDestination>(metadata = ScreenTransitions.nightMetadata()) { MeditationPrepareScreen(backStack) }
                    screen<MeditationDestination>(metadata = ScreenTransitions.nightMetadata()) { MeditationScreen(backStack) }
                    screen<MeditationDoneDestination>(metadata = ScreenTransitions.nightMetadata(fadeMillis = 800)) { dest ->
                        MeditationDoneScreen(
                            actualMinutes = dest.actualMinutes,
                            onNavigateToPractice = {
                                resultEventBus.sendResult(NavResult.MainTabRequested(MainTabValue.PRACTICE))
                                backStack.navigateTo(backStack.first())
                            },
                        )
                    }
                    screen<MindfulnessBellDestination> { MindfulnessBellScreen(backStack) }
                    screen<ExactAlarmDestination> {
                        ExactAlarmScreen(
                            backStack = backStack,
                            onMessage = { resultEventBus.sendResult(NavResult.ShowMessage(it)) },
                        )
                    }
                    screen<SettingsDestination> { SettingsScreen(backStack) }
                    screen<DisplaySettingsDestination> { DisplaySettingsScreen(backStack) }
                    screen<NotificationSettingsDestination> { NotificationSettingsScreen(backStack) }
                    screen<FestivalRemindersDestination> { FestivalRemindersScreen(backStack) }
                    screen<DevoteeInfoDestination> {
                        DevoteeInfoScreen(
                            backStack = backStack,
                            onMessage = { resultEventBus.sendResult(NavResult.ShowMessage(it)) },
                        )
                    }
                    screen<BackupDestination> {
                        BackupScreen(
                            backStack = backStack,
                            onMessage = { resultEventBus.sendResult(NavResult.ShowMessage(it)) },
                        )
                    }
                    screen<ContentInfoDestination> { ContentInfoScreen(backStack) }
                    screen<AboutDestination> { AboutScreen(backStack) }
                    screen<WidgetSettingsDestination> { WidgetSettingsScreen(backStack) }
                },
            ),
            modifier = Modifier.fillMaxSize(),
            sharedTransitionScope = LocalSharedTransitionScope.current,
            transitionSpec = {
                val from = initialState.entries.lastOrNull()
                val isCrossfade = ScreenTransitions.isCrossfade(from)
                val nightFade = ScreenTransitions.nightFadeMillis(from, targetState.entries.lastOrNull())
                screenMotion.onPush(
                    isDimmed = motionLevel == MotionLevel.FULL && !isCrossfade && nightFade == null,
                    fadeMillis = nightFade ?: AppMotion.DurationMillis.Calm,
                )
                ScreenTransitions.push(motionLevel, isCrossfade, nightFade)
            },
            popTransitionSpec = {
                val nightFade = ScreenTransitions.nightFadeMillis(initialState.entries.lastOrNull(), targetState.entries.lastOrNull())
                screenMotion.onPop(
                    isPredictive = false,
                    isDimmed = motionLevel == MotionLevel.FULL && nightFade == null,
                    fadeMillis = nightFade ?: AppMotion.DurationMillis.Calm,
                )
                ScreenTransitions.pop(motionLevel, nightFade)
            },
            predictivePopTransitionSpec = {
                val nightFade = ScreenTransitions.nightFadeMillis(initialState.entries.lastOrNull(), targetState.entries.lastOrNull())
                screenMotion.onPop(
                    isPredictive = true,
                    isDimmed = motionLevel == MotionLevel.FULL && nightFade == null,
                    fadeMillis = nightFade ?: AppMotion.DurationMillis.Calm,
                )
                ScreenTransitions.predictivePop(motionLevel, nightFade)
            },
            onBack = { backStack.navigateBack() },
        )
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 84.dp),
        )
    }
}

internal inline fun <reified K : NavKey> EntryProviderScope<NavKey>.screen(
    metadata: Map<String, Any> = emptyMap(),
    crossinline content: @Composable (K) -> Unit,
) {
    entry<K>(metadata = metadata) { dest ->
        AppTagProvider(tag = K::class.simpleName.orEmpty()) { content(dest) }
    }
}
