package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWidgetCountdown
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWidgetDaySmall
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWidgetDayWide
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.appWallpaper
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_calendar
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_festival
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_moon_full
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_moon_new
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_portrait
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Ground0E1522
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PeachFFD6BAAlpha00
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PeachFFD6BAAlpha16
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape24dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape26dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape30dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.White
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha00
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha10
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.WidgetSampleUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.Res
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_countdown_date
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_lunar_short
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_month_and_year
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_month_year
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_status_time
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_year_and_day
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun PhoneMock(
    sample: WidgetSampleUiModel?,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Box(
        modifier = modifier
            .size(width = 178.dp, height = 328.dp)
            .dropShadow(
                shape = RoundedCornerShape30dp,
                shadow = Shadow(radius = 34.dp, color = c.glassShadow, offset = DpOffset(0.dp, 16.dp)),
            )
            .background(Ground0E1522, RoundedCornerShape30dp)
            .padding(5.dp)
            .clip(RoundedCornerShape26dp)
            .clearAndSetSemantics {},
    ) {
        Box(
            modifier = Modifier
                .wrapContentSize(Alignment.TopStart, unbounded = true)
                .requiredSize(width = 360.dp, height = 800.dp)
                .graphicsLayer {
                    scaleX = 168f / 360f
                    scaleY = 168f / 360f
                    transformOrigin = TransformOrigin(0f, 0f)
                }
                .appWallpaper()
                .drawWithCache {
                    val glow = Brush.radialGradient(
                        0f to WhiteAlpha10,
                        1f to WhiteAlpha00,
                        center = Offset(70.dp.toPx(), 520.dp.toPx()),
                        radius = 174.dp.toPx(),
                    )
                    val peach = Brush.radialGradient(
                        0f to PeachFFD6BAAlpha16,
                        1f to PeachFFD6BAAlpha00,
                        center = Offset(320.dp.toPx(), 200.dp.toPx()),
                        radius = 150.dp.toPx(),
                    )
                    onDrawBehind {
                        drawRect(glow)
                        drawRect(peach)
                    }
                },
        ) {
            BasicText(
                text = stringResource(Res.string.widget_intro_status_time),
                color = { White },
                style = LabelLargeSemiBold,
                modifier = Modifier.offset(x = 36.dp, y = 18.dp),
            )
            if (sample != null) {
                HomeWidgets(sample = sample)
            }
        }
    }
}

@Composable
private fun HomeWidgets(sample: WidgetSampleUiModel) {
    val c = LocalAppColors.current
    val motionLevel = LocalMotionLevel.current
    val appear = remember { List(3) { Animatable(0f) } }

    LaunchedEffect(Unit) {
        appear.forEachIndexed { index, progress ->
            launch {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = motionSpec(
                        level = motionLevel,
                        full = tween(AppMotion.DurationMillis.Base, delayMillis = index * 120, easing = AppMotion.Easing.Enter),
                        reduced = tween(AppMotion.DurationMillis.Quick),
                    ),
                )
            }
        }
    }

    AppGlass(
        modifier = Modifier
            .offset(x = 16.dp, y = 64.dp)
            .graphicsLayer { alpha = appear[0].value }
            .size(width = 328.dp, height = 150.dp),
        shape = RoundedCornerShape24dp,
        fill = c.glass86,
        isBlurred = false,
    ) {
        AppWidgetDayWide(
            weekday = sample.weekday,
            solarDay = sample.solarDay,
            monthAndYear = stringResource(Res.string.widget_intro_month_and_year, sample.month, sample.year),
            lunarDate = sample.lunarDate,
            yearAndDay = stringResource(Res.string.widget_intro_year_and_day, sample.yearCanChi, sample.dayCanChi),
            goodHours = sample.goodHours,
            modifier = Modifier.fillMaxSize(),
        )
    }
    AppGlass(
        modifier = Modifier
            .offset(x = 16.dp, y = 232.dp)
            .graphicsLayer { alpha = appear[1].value }
            .size(156.dp),
        shape = RoundedCornerShape24dp,
        fill = c.glass86,
        isBlurred = false,
    ) {
        AppWidgetDaySmall(
            weekday = sample.weekday,
            monthYear = stringResource(Res.string.widget_intro_month_year, sample.month, sample.year),
            solarDay = sample.solarDay,
            lunarShort = stringResource(Res.string.widget_intro_lunar_short, sample.lunarDayMonth),
            yearCanChi = sample.yearCanChi,
            modifier = Modifier.fillMaxSize(),
        )
    }
    val countdown = sample.countdown
    if (countdown != null) {
        val lunarDate = countdown.lunarDate
        AppGlass(
            modifier = Modifier
                .offset(x = 188.dp, y = 232.dp)
                .graphicsLayer { alpha = appear[2].value }
                .size(156.dp),
            shape = RoundedCornerShape24dp,
            fill = c.glass86,
            isBlurred = false,
        ) {
            AppWidgetCountdown(
                icon = countdownIcon(countdown.kind),
                title = countdown.title,
                daysLeft = countdown.daysLeft.toString(),
                dateLine = if (lunarDate != null) {
                    stringResource(Res.string.widget_intro_countdown_date, lunarDate, countdown.solarDate)
                } else {
                    countdown.solarDate
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private fun countdownIcon(kind: String): DrawableResource = when (kind) {
    WidgetRender.COUNTDOWN_MEMORIAL -> DesignRes.drawable.ic_hd_portrait
    WidgetRender.COUNTDOWN_FESTIVAL -> DesignRes.drawable.ic_hd_festival
    WidgetRender.COUNTDOWN_MOON_NEW -> DesignRes.drawable.ic_hd_moon_new
    WidgetRender.COUNTDOWN_MOON_FULL -> DesignRes.drawable.ic_hd_moon_full
    else -> DesignRes.drawable.ic_hd_calendar
}
