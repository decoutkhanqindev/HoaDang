package com.decoutkhanqindev.hoadang.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.lora_bold
import com.decoutkhanqindev.hoadang.core.designsystem.resources.lora_medium
import com.decoutkhanqindev.hoadang.core.designsystem.resources.lora_regular
import com.decoutkhanqindev.hoadang.core.designsystem.resources.lora_semibold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperFAF4E6Alpha95
import org.jetbrains.compose.resources.Font

data class AppFonts(
    val lora: FontFamily,
)

@Composable
fun rememberAppFonts(): AppFonts {
    val lora = FontFamily(
        Font(Res.font.lora_regular, FontWeight.Normal),
        Font(Res.font.lora_medium, FontWeight.Medium),
        Font(Res.font.lora_semibold, FontWeight.SemiBold),
        Font(Res.font.lora_bold, FontWeight.Bold),
    )
    return remember(lora) { AppFonts(lora) }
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

private val TextLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private val NumberLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both,
    mode = LineHeightStyle.Mode.Tight,
)

fun appTypography(fonts: AppFonts): AppTypography = AppTypography(
    displayLarge = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 48.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    displayMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 39.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    headlineLarge = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    headlineMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 29.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    headlineSmall = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    titleLarge = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    titleMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    titleMediumSemiBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    readingLarge = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 34.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    readingMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Medium,
        fontSize = 19.sp,
        lineHeight = 32.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    readingSmall = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 26.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodyXLarge = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodyXLargeBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodyXLargeMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodyLarge = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodyLargeBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodyLargeMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodyLargeSemiBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodyMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodyMediumBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodyMediumMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodyMediumSemiBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodySmall = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodySmallBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodySmallMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    bodySmallSemiBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    labelLarge = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    labelLargeBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    labelLargeMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    labelLargeSemiBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    labelMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    labelMediumBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    labelMediumMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    labelMediumSemiBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    labelSmall = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    labelSmallBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    labelSmallMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    labelSmallSemiBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    captionBold = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    captionMedium = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        lineHeightStyle = TextLineHeightStyle,
    ),
    number150 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 150.sp,
        lineHeight = 132.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number100 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 100.sp,
        lineHeight = 95.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number92 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 92.sp,
        lineHeight = 90.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number80 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 80.sp,
        lineHeight = 76.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number72 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 72.sp,
        lineHeight = 72.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number60 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 60.sp,
        lineHeight = 58.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number44 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 42.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number30 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 30.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number26 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 28.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number23 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 24.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number20 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 22.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number16 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 18.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number14 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 16.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    number12 = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        lineHeightStyle = NumberLineHeightStyle,
    ),
    eyebrow = TextStyle(
        fontFamily = fonts.lora,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        lineHeightStyle = TextLineHeightStyle,
        letterSpacing = 0.08.em,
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

@Composable
@ReadOnlyComposable
fun isLargeText(): Boolean = LocalDensity.current.fontScale > 1.3f

@Composable
@ReadOnlyComposable
fun TextStyle.withHalo(): TextStyle = copy(
    shadow = Shadow(
        color = PaperFAF4E6Alpha95,
        offset = Offset.Zero,
        blurRadius = with(LocalDensity.current) { 8.dp.toPx() },
    ),
)
