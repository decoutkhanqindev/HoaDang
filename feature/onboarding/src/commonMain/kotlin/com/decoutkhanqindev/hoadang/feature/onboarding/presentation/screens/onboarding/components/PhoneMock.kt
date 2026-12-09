package com.decoutkhanqindev.hoadang.feature.onboarding.presentation.screens.onboarding.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_calendar
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_festival
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_hours
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_moon_full
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_moon_new
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_portrait
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineSmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelSmallSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number14
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number60
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number72
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number80
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PeachFFD6BAAlpha00
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PeachFFD6BAAlpha16
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape24dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape26dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape30dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Wall22375F
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Wall34508A
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Wall5E5378
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Wall7A5A55
import com.decoutkhanqindev.hoadang.core.designsystem.theme.White
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha00
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha10
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetRender
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.CountdownSampleUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.presentation.model.onboarding.WidgetSampleUiModel
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.Res
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_countdown_date
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_gio_hoang_dao
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_lunar_short
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_month_and_year
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_month_year
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_ngay_nua
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_status_time
import com.decoutkhanqindev.hoadang.feature.onboarding.resources.widget_intro_year_and_day
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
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
            .background(c.nightGround, RoundedCornerShape30dp)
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
                .drawWithCache {
                    val wall = Brush.linearGradient(
                        0f to Wall22375F,
                        0.34f to Wall34508A,
                        0.66f to Wall5E5378,
                        1f to Wall7A5A55,
                        start = Offset(size.width * 0.19f, -size.height * 0.02f),
                        end = Offset(size.width * 0.81f, size.height * 1.02f),
                    )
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
                        drawRect(wall)
                        drawRect(glow)
                        drawRect(peach)
                    }
                },
        ) {
            SampleText(
                text = stringResource(Res.string.widget_intro_status_time),
                color = White,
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

    WideWidget(
        sample = sample,
        modifier = Modifier
            .offset(x = 16.dp, y = 64.dp)
            .graphicsLayer { alpha = appear[0].value },
    )
    DayWidget(
        sample = sample,
        modifier = Modifier
            .offset(x = 16.dp, y = 232.dp)
            .graphicsLayer { alpha = appear[1].value },
    )
    val countdown = sample.countdown
    if (countdown != null) {
        CountdownWidget(
            countdown = countdown,
            modifier = Modifier
                .offset(x = 188.dp, y = 232.dp)
                .graphicsLayer { alpha = appear[2].value },
        )
    }
}

@Composable
private fun WideWidget(
    sample: WidgetSampleUiModel,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier.size(width = 328.dp, height = 150.dp),
        shape = RoundedCornerShape24dp,
        fill = c.glass86,
        isBlurred = false,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .width(104.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SampleText(text = sample.weekday, color = c.primaryMain, style = Number14)
                SampleText(text = sample.solarDay, color = c.primaryDeep, style = Number80)
                SampleText(
                    text = stringResource(Res.string.widget_intro_month_and_year, sample.month, sample.year),
                    color = c.textMuted,
                    style = LabelLargeSemiBold,
                )
            }
            Spacer(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .padding(vertical = 14.dp)
                    .drawBehind {
                        val dot = 2.dp.toPx()
                        drawLine(
                            color = c.tearLine,
                            start = Offset(size.width / 2, 0f),
                            end = Offset(size.width / 2, size.height),
                            strokeWidth = size.width,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dot, dot)),
                        )
                    },
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                SampleText(text = sample.lunarDate, color = c.accentRedDeep, style = HeadlineSmall)
                SampleText(
                    text = stringResource(Res.string.widget_intro_year_and_day, sample.yearCanChi, sample.dayCanChi),
                    color = c.textMuted,
                    style = LabelLargeMedium,
                )
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(13.dp)
                            .drawIcon(painterResource(DesignRes.drawable.ic_hd_hours)) { c.textMuted },
                    )
                    SampleText(
                        text = stringResource(Res.string.widget_intro_gio_hoang_dao),
                        color = c.textMuted,
                        style = LabelSmallSemiBold,
                    )
                }
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    sample.goodHours.forEach { hour ->
                        SampleText(text = hour, color = c.primaryDeep, style = LabelMediumBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DayWidget(
    sample: WidgetSampleUiModel,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier.size(156.dp),
        shape = RoundedCornerShape24dp,
        fill = c.glass86,
        isBlurred = false,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(31.dp)
                    .drawWithCache {
                        val strip = Brush.verticalGradient(listOf(c.primaryLight, c.primaryMain))
                        onDrawBehind { drawRect(strip) }
                    }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SampleText(
                    text = sample.weekday,
                    color = c.inkOnPrimary,
                    style = Number14,
                    modifier = Modifier.weight(1f),
                )
                SampleText(
                    text = stringResource(Res.string.widget_intro_month_year, sample.month, sample.year),
                    color = c.inkOnPrimary,
                    style = Number14,
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SampleText(text = sample.solarDay, color = c.primaryDeep, style = Number72)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SampleText(
                        text = stringResource(Res.string.widget_intro_lunar_short, sample.lunarDayMonth),
                        color = c.accentRedDeep,
                        style = BodySmallBold,
                    )
                    SampleText(text = sample.yearCanChi, color = c.textMuted, style = LabelLargeMedium)
                }
            }
        }
    }
}

@Composable
private fun CountdownWidget(
    countdown: CountdownSampleUiModel,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val lunarDate = countdown.lunarDate

    AppGlass(
        modifier = modifier.size(156.dp),
        shape = RoundedCornerShape24dp,
        fill = c.glass86,
        isBlurred = false,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Spacer(
                    modifier = Modifier
                        .size(14.dp)
                        .drawIcon(painterResource(countdownIcon(countdown.kind))) { c.textMuted },
                )
                SampleText(text = countdown.title, color = c.textMuted, style = LabelMediumBold, maxLines = 2)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                SampleText(text = countdown.daysLeft.toString(), color = c.accentRedDeep, style = Number60)
                SampleText(
                    text = stringResource(Res.string.widget_intro_ngay_nua),
                    color = c.accentRedDeep,
                    style = BodySmallBold,
                    modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
                )
            }
            SampleText(
                text = if (lunarDate != null) {
                    stringResource(Res.string.widget_intro_countdown_date, lunarDate, countdown.solarDate)
                } else {
                    countdown.solarDate
                },
                color = c.textMuted,
                style = LabelLargeMedium,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun SampleText(
    text: String,
    color: Color,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
) {
    BasicText(
        text = text,
        modifier = modifier,
        color = { color },
        style = style,
        maxLines = maxLines,
        softWrap = maxLines > 1,
    )
}

private fun countdownIcon(kind: String): DrawableResource = when (kind) {
    WidgetRender.COUNTDOWN_MEMORIAL -> DesignRes.drawable.ic_hd_portrait
    WidgetRender.COUNTDOWN_FESTIVAL -> DesignRes.drawable.ic_hd_festival
    WidgetRender.COUNTDOWN_MOON_NEW -> DesignRes.drawable.ic_hd_moon_new
    WidgetRender.COUNTDOWN_MOON_FULL -> DesignRes.drawable.ic_hd_moon_full
    else -> DesignRes.drawable.ic_hd_calendar
}
