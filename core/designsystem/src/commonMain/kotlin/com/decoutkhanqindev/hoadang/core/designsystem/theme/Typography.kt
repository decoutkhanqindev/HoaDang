package com.decoutkhanqindev.hoadang.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.anton_regular
import com.decoutkhanqindev.hoadang.core.designsystem.resources.archivo_bold
import com.decoutkhanqindev.hoadang.core.designsystem.resources.archivo_medium
import com.decoutkhanqindev.hoadang.core.designsystem.resources.archivo_regular
import com.decoutkhanqindev.hoadang.core.designsystem.resources.archivo_semibold
import com.decoutkhanqindev.hoadang.core.designsystem.resources.spectral_bold
import com.decoutkhanqindev.hoadang.core.designsystem.resources.spectral_medium
import com.decoutkhanqindev.hoadang.core.designsystem.resources.spectral_semibold
import org.jetbrains.compose.resources.Font

data class AppFonts(
    val spectral: FontFamily,
    val archivo: FontFamily,
    val anton: FontFamily,
)

@Composable
fun rememberAppFonts(): AppFonts {
    val spectral = FontFamily(
        Font(Res.font.spectral_medium, FontWeight.Medium),
        Font(Res.font.spectral_semibold, FontWeight.SemiBold),
        Font(Res.font.spectral_bold, FontWeight.Bold),
    )
    val archivo = FontFamily(
        Font(Res.font.archivo_regular, FontWeight.Normal),
        Font(Res.font.archivo_medium, FontWeight.Medium),
        Font(Res.font.archivo_semibold, FontWeight.SemiBold),
        Font(Res.font.archivo_bold, FontWeight.Bold),
    )
    val anton = FontFamily(
        Font(Res.font.anton_regular, FontWeight.Normal),
    )
    return remember(spectral, archivo, anton) { AppFonts(spectral, archivo, anton) }
}

data class AppTypography(
    val displayLarge: TextStyle,
    val displayMedium: TextStyle,
    val headlineLarge: TextStyle,
    val headlineMedium: TextStyle,
    val headlineSmall: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val titleMediumSemiBold: TextStyle,
    val readingLarge: TextStyle,
    val readingMedium: TextStyle,
    val readingSmall: TextStyle,
    val bodyXLarge: TextStyle,
    val bodyXLargeBold: TextStyle,
    val bodyXLargeMedium: TextStyle,
    val bodyLarge: TextStyle,
    val bodyLargeBold: TextStyle,
    val bodyLargeMedium: TextStyle,
    val bodyLargeSemiBold: TextStyle,
    val bodyMedium: TextStyle,
    val bodyMediumBold: TextStyle,
    val bodyMediumMedium: TextStyle,
    val bodyMediumSemiBold: TextStyle,
    val bodySmall: TextStyle,
    val bodySmallBold: TextStyle,
    val bodySmallMedium: TextStyle,
    val bodySmallSemiBold: TextStyle,
    val labelLarge: TextStyle,
    val labelLargeBold: TextStyle,
    val labelLargeMedium: TextStyle,
    val labelLargeSemiBold: TextStyle,
    val labelMedium: TextStyle,
    val labelMediumBold: TextStyle,
    val labelMediumMedium: TextStyle,
    val labelMediumSemiBold: TextStyle,
    val labelSmall: TextStyle,
    val labelSmallBold: TextStyle,
    val labelSmallMedium: TextStyle,
    val labelSmallSemiBold: TextStyle,
    val captionBold: TextStyle,
    val captionMedium: TextStyle,
    val number150: TextStyle,
    val number100: TextStyle,
    val number92: TextStyle,
    val number80: TextStyle,
    val number72: TextStyle,
    val number60: TextStyle,
    val number44: TextStyle,
    val number30: TextStyle,
    val number26: TextStyle,
    val number23: TextStyle,
    val number20: TextStyle,
    val number16: TextStyle,
    val number14: TextStyle,
    val number12: TextStyle,
    val eyebrow: TextStyle,
)

fun appTypography(fonts: AppFonts): AppTypography = AppTypography(
    displayLarge = TextStyle(
        fontFamily = fonts.spectral,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 48.sp,
    ),
    displayMedium = TextStyle(
        fontFamily = fonts.spectral,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 39.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = fonts.spectral,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 34.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = fonts.spectral,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 29.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = fonts.spectral,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = fonts.spectral,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = fonts.spectral,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleMediumSemiBold = TextStyle(
        fontFamily = fonts.spectral,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    readingLarge = TextStyle(
        fontFamily = fonts.spectral,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 34.sp,
    ),
    readingMedium = TextStyle(
        fontFamily = fonts.spectral,
        fontWeight = FontWeight.Medium,
        fontSize = 19.sp,
        lineHeight = 32.sp,
    ),
    readingSmall = TextStyle(
        fontFamily = fonts.spectral,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 26.sp,
    ),
    bodyXLarge = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 26.sp,
    ),
    bodyXLargeBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
    ),
    bodyXLargeMedium = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 26.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLargeBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLargeMedium = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLargeSemiBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMediumBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMediumMedium = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMediumSemiBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmallBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmallMedium = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmallSemiBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelLargeBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelLargeMedium = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelLargeSemiBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelMediumBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelMediumMedium = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelMediumSemiBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
    labelSmallBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
    labelSmallMedium = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
    labelSmallSemiBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
    captionBold = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 13.sp,
    ),
    captionMedium = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 13.sp,
    ),
    number150 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 150.sp,
        lineHeight = 132.sp,
    ),
    number100 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 100.sp,
        lineHeight = 95.sp,
    ),
    number92 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 92.sp,
        lineHeight = 90.sp,
    ),
    number80 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 80.sp,
        lineHeight = 76.sp,
    ),
    number72 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 72.sp,
        lineHeight = 72.sp,
    ),
    number60 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 60.sp,
        lineHeight = 58.sp,
    ),
    number44 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 44.sp,
        lineHeight = 42.sp,
    ),
    number30 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp,
        lineHeight = 30.sp,
    ),
    number26 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 26.sp,
        lineHeight = 28.sp,
    ),
    number23 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 23.sp,
        lineHeight = 24.sp,
    ),
    number20 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 22.sp,
    ),
    number16 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 18.sp,
    ),
    number14 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 16.sp,
    ),
    number12 = TextStyle(
        fontFamily = fonts.anton,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 14.sp,
    ),
    eyebrow = TextStyle(
        fontFamily = fonts.archivo,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.06.em,
    ),
)

val LocalAppTypography = staticCompositionLocalOf<AppTypography> {
    error("No AppTypography provided")
}

val DisplayLarge: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.displayLarge

val DisplayMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.displayMedium

val HeadlineLarge: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.headlineLarge

val HeadlineMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.headlineMedium

val HeadlineSmall: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.headlineSmall

val TitleLarge: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.titleLarge

val TitleMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.titleMedium

val TitleMediumSemiBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.titleMediumSemiBold

val ReadingLarge: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.readingLarge

val ReadingMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.readingMedium

val ReadingSmall: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.readingSmall

val BodyXLarge: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodyXLarge

val BodyXLargeBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodyXLargeBold

val BodyXLargeMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodyXLargeMedium

val BodyLarge: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodyLarge

val BodyLargeBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodyLargeBold

val BodyLargeMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodyLargeMedium

val BodyLargeSemiBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodyLargeSemiBold

val BodyMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodyMedium

val BodyMediumBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodyMediumBold

val BodyMediumMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodyMediumMedium

val BodyMediumSemiBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodyMediumSemiBold

val BodySmall: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodySmall

val BodySmallBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodySmallBold

val BodySmallMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodySmallMedium

val BodySmallSemiBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.bodySmallSemiBold

val LabelLarge: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.labelLarge

val LabelLargeBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.labelLargeBold

val LabelLargeMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.labelLargeMedium

val LabelLargeSemiBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.labelLargeSemiBold

val LabelMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.labelMedium

val LabelMediumBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.labelMediumBold

val LabelMediumMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.labelMediumMedium

val LabelMediumSemiBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.labelMediumSemiBold

val LabelSmall: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.labelSmall

val LabelSmallBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.labelSmallBold

val LabelSmallMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.labelSmallMedium

val LabelSmallSemiBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.labelSmallSemiBold

val CaptionBold: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.captionBold

val CaptionMedium: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.captionMedium

val Number150: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number150

val Number100: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number100

val Number92: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number92

val Number80: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number80

val Number72: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number72

val Number60: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number60

val Number44: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number44

val Number30: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number30

val Number26: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number26

val Number23: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number23

val Number20: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number20

val Number16: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number16

val Number14: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number14

val Number12: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.number12

val Eyebrow: TextStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTypography.current.eyebrow
