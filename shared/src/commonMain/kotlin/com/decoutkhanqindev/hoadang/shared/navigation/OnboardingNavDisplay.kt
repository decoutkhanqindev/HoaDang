package com.decoutkhanqindev.hoadang.shared.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.InterestsStepDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.RemindersStepDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.TextSizeStepDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.WelcomeStepDestination
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination.WidgetStepDestination
import com.decoutkhanqindev.hoadang.core.navigation.appSavedStateConfiguration
import com.decoutkhanqindev.hoadang.core.ui.navigateBack
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.OnboardingStepValue
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.OnboardingContent
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.OnboardingScreen

@Composable
fun OnboardingNavDisplay(backStack: NavBackStack<NavKey>) {
    val stepBackStack = rememberNavBackStack(appSavedStateConfiguration, WelcomeStepDestination)
    val motionLevel = LocalMotionLevel.current

    OnboardingScreen(backStack = backStack, stepBackStack = stepBackStack) { state, onIntent ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalAppColors.current.ground),
        ) {
            NavDisplay(
                entries = rememberDecoratedNavEntries(
                    backStack = stepBackStack,
                    entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
                    entryProvider = entryProvider {
                        screen<WelcomeStepDestination> { OnboardingContent(OnboardingStepValue.WELCOME, state.value, onIntent) }
                        screen<TextSizeStepDestination> { OnboardingContent(OnboardingStepValue.TEXT_SIZE, state.value, onIntent) }
                        screen<InterestsStepDestination> { OnboardingContent(OnboardingStepValue.INTERESTS, state.value, onIntent) }
                        screen<RemindersStepDestination> { OnboardingContent(OnboardingStepValue.REMINDERS, state.value, onIntent) }
                        screen<WidgetStepDestination> { OnboardingContent(OnboardingStepValue.WIDGET, state.value, onIntent) }
                    },
                ),
                modifier = Modifier.fillMaxSize(),
                transitionSpec = { ScreenTransitions.push(motionLevel, isCrossfade = false) },
                popTransitionSpec = { ScreenTransitions.pop(motionLevel) },
                predictivePopTransitionSpec = { ScreenTransitions.predictivePop(motionLevel) },
                onBack = { stepBackStack.navigateBack() },
            )
        }
    }
}
