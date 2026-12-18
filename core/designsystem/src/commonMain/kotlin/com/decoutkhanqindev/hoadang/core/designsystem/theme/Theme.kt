package com.decoutkhanqindev.hoadang.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHostState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState

val LocalAppColors = staticCompositionLocalOf<AppColors> { error("No AppColors provided") }
val LocalMotionLevel = staticCompositionLocalOf { MotionLevel.FULL }
val LocalHaptic = staticCompositionLocalOf<(HapticToken) -> Unit> { {} }
val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }
val LocalAppSheetHost = staticCompositionLocalOf<AppSheetHostState?> { null }

@Composable
fun Theme(
    isDark: Boolean = isSystemInDarkTheme(),
    fontScaleFactor: Float = 1f,
    systemFontScale: Float? = null,
    motionLevel: MotionLevel = MotionLevel.FULL,
    onHaptic: (HapticToken) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val appColors = if (isDark) DarkAppColors else LightAppColors
    val hazeState = rememberHazeState()
    val fonts = rememberAppFonts()
    val typography = remember(fonts) { appTypography(fonts) }
    val density = LocalDensity.current
    val scaledDensity = remember(density, systemFontScale, fontScaleFactor) {
        Density(density.density, (systemFontScale ?: density.fontScale) * fontScaleFactor)
    }
    val colorScheme = remember(isDark) {
        (if (isDark) darkColorScheme() else lightColorScheme()).copy(
            primary = appColors.primaryMain,
            onPrimary = appColors.inkOnPrimary,
            primaryContainer = appColors.primaryLight,
            onPrimaryContainer = appColors.primaryDeep,
            secondary = appColors.primaryLight,
            onSecondary = appColors.inkOnPrimary,
            background = appColors.ground,
            onBackground = appColors.textPrimary,
            surface = appColors.surfaceGlass,
            onSurface = appColors.textPrimary,
            surfaceVariant = appColors.surfaceTint,
            onSurfaceVariant = appColors.textBody,
            outline = appColors.surfaceLine,
            outlineVariant = appColors.surfaceLine,
            error = appColors.statusDanger,
            onError = appColors.inkOnPrimary,
        )
    }
    val materialTypography = remember(typography) {
        Typography(
            displayLarge = typography.displayLarge,
            displayMedium = typography.displayMedium,
            displaySmall = typography.headlineLarge,
            headlineLarge = typography.headlineLarge,
            headlineMedium = typography.headlineMedium,
            headlineSmall = typography.headlineSmall,
            titleLarge = typography.titleLarge,
            titleMedium = typography.titleMedium,
            titleSmall = typography.bodyMediumSemiBold,
            bodyLarge = typography.bodyLarge,
            bodyMedium = typography.bodyMedium,
            bodySmall = typography.bodySmall,
            labelLarge = typography.labelLargeMedium,
            labelMedium = typography.labelMediumMedium,
            labelSmall = typography.labelSmallMedium,
        )
    }

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalAppColors provides appColors,
        LocalAppTypography provides typography,
        LocalMotionLevel provides motionLevel,
        LocalHaptic provides onHaptic,
        LocalHazeState provides hazeState,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = materialTypography,
            content = content,
        )
    }
}
