package com.decoutkhanqindev.hoadang.shared.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.result.ResultEffect
import androidx.navigation3.runtime.result.ResultEventBus
import androidx.navigation3.runtime.result.rememberResultEventBusNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppBottomBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppBottomBarItem
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_calendar
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_practice
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_rites
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_today
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.CalendarDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.FestivalsDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.MemorialsDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.PracticeDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.PrayersDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.TodayDestination
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.navigation.NavResult
import com.decoutkhanqindev.hoadang.core.navigation.appSavedStateConfiguration
import com.decoutkhanqindev.hoadang.core.ui.LocalBottomBarInset
import com.decoutkhanqindev.hoadang.core.ui.LocalSharedTransitionScope
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.core.ui.navigateTo
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.CalendarScreen
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.MemorialsScreen
import com.decoutkhanqindev.hoadang.feature.occasion.presentation.screens.festivals.FestivalsScreen
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice.PracticeScreen
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayers.PrayersScreen
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.TodayScreen
import com.decoutkhanqindev.hoadang.shared.resources.Res
import com.decoutkhanqindev.hoadang.shared.resources.main_tab_hom_nay
import com.decoutkhanqindev.hoadang.shared.resources.main_tab_le_viet
import com.decoutkhanqindev.hoadang.shared.resources.main_tab_lich
import com.decoutkhanqindev.hoadang.shared.resources.main_tab_tu_tap
import kotlinx.coroutines.flow.MutableSharedFlow
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainNavDisplay(
    backStack: NavBackStack<NavKey>,
    initialTab: MainTabValue,
    resultEventBus: ResultEventBus,
) {
    val tabBackStack = rememberNavBackStack(appSavedStateConfiguration, *tabStackOf(initialTab).toTypedArray())
    val selectedTab = MainTabValue.entries.find { it.destination == tabBackStack.lastOrNull() } ?: MainTabValue.TODAY
    val isAnimated = LocalMotionLevel.current != MotionLevel.MINIMAL
    val screenMotion = remember { ScreenMotion(predictiveDurationMillis = 220) }
    val selectTab: (MainTabValue) -> Unit = { tabBackStack.selectTab(it) }
    val todayReselections = remember { MutableSharedFlow<Unit>(extraBufferCapacity = 1) }
    val bottomBarInset = 68.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    ResultEffect<NavResult.MainTabRequested>(resultEventBus) { tabBackStack.selectTab(it.tab) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalAppColors.current.ground),
    ) {
        CompositionLocalProvider(LocalBottomBarInset provides bottomBarInset) {
            NavDisplay(
                entries = rememberDecoratedNavEntries(
                    backStack = tabBackStack,
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                        rememberResultEventBusNavEntryDecorator(resultEventBus),
                        rememberScreenVisibilityNavEntryDecorator(screenMotion),
                    ),
                    entryProvider = entryProvider {
                        screen<TodayDestination> { TodayScreen(backStack, todayReselections) }
                        screen<CalendarDestination> { CalendarScreen(backStack, selectTab) }
                        screen<MemorialsDestination> { MemorialsScreen(backStack, selectTab) }
                        screen<FestivalsDestination> { FestivalsScreen(backStack, selectTab) }
                        screen<PrayersDestination> { PrayersScreen(backStack, selectTab) }
                        screen<PracticeDestination> { PracticeScreen(backStack) }
                    },
                ),
                modifier = Modifier.fillMaxSize(),
                sharedTransitionScope = LocalSharedTransitionScope.current,
                transitionSpec = {
                    screenMotion.onPush(isDimmed = false)
                    tabTransition(isAnimated)
                },
                popTransitionSpec = {
                    screenMotion.onPop(isPredictive = false, isDimmed = false)
                    tabTransition(isAnimated)
                },
                predictivePopTransitionSpec = {
                    screenMotion.onPop(isPredictive = true, isDimmed = false)
                    tabTransition(isAnimated)
                },
                onBack = { tabBackStack.navigateBack() },
            )
        }
        AppBottomBar(
            items = listOf(
                AppBottomBarItem(label = stringResource(Res.string.main_tab_hom_nay), icon = DesignRes.drawable.ic_hd_today),
                AppBottomBarItem(label = stringResource(Res.string.main_tab_lich), icon = DesignRes.drawable.ic_hd_calendar),
                AppBottomBarItem(label = stringResource(Res.string.main_tab_le_viet), icon = DesignRes.drawable.ic_hd_rites),
                AppBottomBarItem(label = stringResource(Res.string.main_tab_tu_tap), icon = DesignRes.drawable.ic_hd_practice),
            ),
            selectedIndex = selectedTab.barIndex(),
            onSelect = { index ->
                val tab = barTabs()[index]
                if (tab == MainTabValue.TODAY && selectedTab == MainTabValue.TODAY) {
                    todayReselections.tryEmit(Unit)
                } else {
                    selectTab(tab)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
        )
    }
}

internal fun tabStackOf(tab: MainTabValue): List<NavKey> =
    if (tab == MainTabValue.TODAY) listOf(TodayDestination) else listOf(TodayDestination, tab.destination)

internal fun NavBackStack<NavKey>.selectTab(tab: MainTabValue) {
    if (lastOrNull() == tab.destination) return
    navigateTo(MainTabValue.TODAY.destination)
    if (tab != MainTabValue.TODAY) add(tab.destination)
}

private fun barTabs(): List<MainTabValue> =
    listOf(MainTabValue.TODAY, MainTabValue.CALENDAR, MainTabValue.FESTIVALS, MainTabValue.PRACTICE)

private fun MainTabValue.barIndex(): Int = when (this) {
    MainTabValue.TODAY -> 0
    MainTabValue.CALENDAR, MainTabValue.MEMORIALS -> 1
    MainTabValue.FESTIVALS, MainTabValue.PRAYERS -> 2
    MainTabValue.PRACTICE -> 3
}

private fun tabTransition(isAnimated: Boolean): ContentTransform =
    if (isAnimated) {
        fadeIn(animationSpec = tween(durationMillis = 220)) togetherWith fadeOut(animationSpec = tween(durationMillis = 90))
    } else {
        EnterTransition.None togetherWith ExitTransition.None
    }
