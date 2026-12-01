package com.decoutkhanqindev.hoadang.core.ui

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.staticCompositionLocalOf

val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

val LocalScreenAnimatedScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

val LocalScreenVisibility = staticCompositionLocalOf<() -> Float> { { 1f } }
