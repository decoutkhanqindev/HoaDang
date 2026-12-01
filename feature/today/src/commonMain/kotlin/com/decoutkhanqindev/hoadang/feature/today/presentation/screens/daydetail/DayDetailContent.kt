package com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.calendar.Chi
import com.decoutkhanqindev.hoadang.core.calendar.chiName
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppBadge
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDayLeaf
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppHourDial
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIllustration
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSecondaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppShareCard
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppShareSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_plus
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_check
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_info
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_share_network
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_x
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_lotus_blue
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_lotus_red
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.ui.LocalScreenAnimatedScope
import com.decoutkhanqindev.hoadang.core.ui.LocalSharedTransitionScope
import com.decoutkhanqindev.hoadang.core.ui.appSharedBounds
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.CurrentHourUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.DayDetailHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.DayPeriodValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.HourUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.daydetail.PrayerShortcutUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.DayLeafUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.dayLeafSharedKey
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailIntent
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.state.DayDetailState
import com.decoutkhanqindev.hoadang.feature.today.resources.Res
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_avoid_for
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_bad_stars
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_clashing_ages
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_current_hour
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_date
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_day
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_good_for
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_good_hours
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_good_stars
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_month
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_period_afternoon
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_period_evening
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_period_morning
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_period_night
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_period_noon
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_prayer_mung1
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_prayer_ram
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_reference
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_solar_term
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_stars
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_title
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_today_line
import com.decoutkhanqindev.hoadang.feature.today.resources.day_detail_year
import com.decoutkhanqindev.hoadang.feature.today.resources.today_create_event
import com.decoutkhanqindev.hoadang.feature.today.resources.today_error
import com.decoutkhanqindev.hoadang.feature.today.resources.today_leaf_description
import com.decoutkhanqindev.hoadang.feature.today.resources.today_lunar_year
import com.decoutkhanqindev.hoadang.feature.today.resources.today_retry
import com.decoutkhanqindev.hoadang.feature.today.resources.today_share_day
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun DayDetailContent(
    state: DayDetailState,
    onIntent: (DayDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    shareLayer: GraphicsLayer = rememberGraphicsLayer(),
    toastState: AppToastState = rememberAppToastState(),
) {
    val c = LocalAppColors.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val date = state.date
    val header = state.header
    val leaf = state.leaf

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource()
                .background(c.ground),
        ) {
            AppIllustration(
                image = DesignRes.drawable.ill_lotus_red,
                modifier = Modifier
                    .offset(x = 292.dp, y = 690.dp)
                    .graphicsLayer { translationY = -scrollState.value.toFloat() },
                size = 200.dp,
                alpha = c.lotusAlpha,
            )
            AppIllustration(
                image = DesignRes.drawable.ill_lotus_blue,
                modifier = Modifier
                    .offset(x = (-140).dp, y = 1010.dp)
                    .graphicsLayer { translationY = -scrollState.value.toFloat() },
                size = 250.dp,
                alpha = c.lotusAlpha,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 16.dp, top = 62.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when {
                state.hasError -> ErrorCard(onRetry = { onIntent(DayDetailIntent.ReloadDay) })
                date != null -> DayDetailCards(state = state, date = date, header = header, onIntent = onIntent)
            }
        }

        AppTopBar(
            title = stringResource(Res.string.day_detail_title),
            onNavigateBack = { onIntent(DayDetailIntent.NavigateBack) },
            isScrolled = isScrolled,
        ) {
            if (leaf != null) {
                AppIconButton(
                    icon = DesignRes.drawable.ic_share_network,
                    contentDescription = stringResource(Res.string.today_share_day),
                    onClick = { onIntent(DayDetailIntent.ShowShareDay) },
                )
            }
        }

        AppShareSheet(
            isVisible = state.showShareDay && leaf != null,
            title = stringResource(Res.string.today_share_day),
            onShare = { onIntent(DayDetailIntent.ShareImage) },
            onSave = { onIntent(DayDetailIntent.SaveImage) },
            onDismiss = { onIntent(DayDetailIntent.DismissShareDay) },
            isBusy = state.isPreparingImage,
        ) {
            if (leaf != null) {
                AppShareCard(exportLayer = shareLayer) { ShareLeaf(leaf = leaf) }
            }
        }
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
        )
    }
}

@Composable
private fun ShareLeaf(leaf: DayLeafUiModel) {
    val labels = remember { Chi.entries.map(::chiName) }

    AppDayLeaf(
        weekday = leaf.weekday,
        monthYear = leaf.monthYear,
        solarDay = leaf.solarDay,
        sealLabel = stringResource(leaf.sealLabel),
        lunarDay = leaf.lunarDay,
        lunarMonth = leaf.lunarMonth,
        lunarYear = stringResource(Res.string.today_lunar_year, leaf.lunarYear),
        dayCanChi = leaf.dayCanChi,
        monthCanChi = leaf.monthCanChi,
        solarTerm = leaf.solarTerm,
        hourLabels = labels,
        goodHourIndexes = leaf.goodHourIndexes,
        currentHourIndex = leaf.currentHourIndex,
        contentDescription = stringResource(
            Res.string.today_leaf_description,
            leaf.weekday,
            leaf.dayMonth,
            leaf.date.year,
            leaf.lunarFull,
            leaf.dayCanChi,
            leaf.monthCanChi,
            leaf.solarTerm,
        ),
    )
}

@Composable
private fun DayDetailCards(
    state: DayDetailState,
    date: LocalDate,
    header: DayDetailHeaderUiModel?,
    onIntent: (DayDetailIntent) -> Unit,
) {
    val motionLevel = LocalMotionLevel.current
    val isAnimated = motionLevel != MotionLevel.MINIMAL && !LocalInspectionMode.current
    val elapsed = remember { Animatable(if (isAnimated) 0f else 800f) }
    val isStaggered = motionLevel == MotionLevel.FULL
    val isHeaderShared = isStaggered && LocalSharedTransitionScope.current != null && LocalScreenAnimatedScope.current != null
    val isLoaded = header != null

    LaunchedEffect(isLoaded) {
        if (isLoaded) elapsed.animateTo(800f, tween(800, easing = LinearEasing))
    }

    var index = 0
    HeaderCard(
        header = header,
        modifier = if (isHeaderShared) {
            Modifier.appSharedBounds(key = dayLeafSharedKey(date), shape = RoundedCornerShape20dp)
        } else {
            Modifier.entrance(index, isStaggered) { elapsed.value }
        },
    )
    index++
    if (header == null) return
    if (state.goodHours.isNotEmpty()) {
        HoursCard(
            hours = state.goodHours,
            currentHour = state.currentHour,
            modifier = Modifier.entrance(index++, isStaggered) { elapsed.value },
        )
    }
    if (state.goodFor.isNotEmpty() || state.avoidFor.isNotEmpty()) {
        AdviceCard(
            goodFor = state.goodFor,
            avoidFor = state.avoidFor,
            modifier = Modifier.entrance(index++, isStaggered) { elapsed.value },
        )
    }
    if (state.goodStars.isNotEmpty() || state.badStars.isNotEmpty()) {
        StarsCard(
            goodStars = state.goodStars,
            badStars = state.badStars,
            modifier = Modifier.entrance(index++, isStaggered) { elapsed.value },
        )
    }
    if (state.clashingAges.isNotEmpty()) {
        ClashingCard(
            ages = state.clashingAges,
            modifier = Modifier.entrance(index++, isStaggered) { elapsed.value },
        )
    }
    Column(
        modifier = Modifier.entrance(index, isStaggered) { elapsed.value },
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (state.hasAlmanac) ReferenceLine()
        state.prayerShortcut?.let { PrayerButton(prayer = it, onIntent = onIntent) }
        AppSecondaryButton(
            text = stringResource(Res.string.today_create_event),
            onClick = { onIntent(DayDetailIntent.NavigateToEventForm) },
            modifier = Modifier.fillMaxWidth(),
            icon = DesignRes.drawable.ic_calendar_plus,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeaderCard(
    header: DayDetailHeaderUiModel?,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    DetailCard(modifier = modifier) {
        if (header == null) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
            )
            return@DetailCard
        }
        val weekday = header.weekday.uppercase()
        BasicText(
            text = if (header.isToday) stringResource(Res.string.day_detail_today_line, weekday) else weekday,
            color = { c.textMuted },
            style = LabelMediumSemiBold,
        )
        BasicText(
            text = stringResource(Res.string.day_detail_date, header.day, header.month, header.year),
            modifier = Modifier.semantics { heading() },
            color = { c.textPrimary },
            style = HeadlineLarge,
        )
        BasicText(text = header.lunarFull, color = { c.accentRedDeep }, style = TitleLarge)
        if (header.badges.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                header.badges.forEachIndexed { badgeIndex, badge ->
                    AppBadge(text = badge, tint = if (badgeIndex == 0) AppGlassTint.PRIMARY else null)
                }
            }
        }
        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Fact(label = stringResource(Res.string.day_detail_day), value = header.dayCanChi)
                Fact(label = stringResource(Res.string.day_detail_year), value = header.yearCanChi)
            }
            Column(modifier = Modifier.weight(1f)) {
                Fact(label = stringResource(Res.string.day_detail_month), value = header.monthCanChi)
                Fact(label = stringResource(Res.string.day_detail_solar_term), value = header.solarTerm)
            }
        }
    }
}

@Composable
private fun Fact(
    label: String,
    value: String,
) {
    val c = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bottomDivider()
            .padding(vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        BasicText(text = label, color = { c.textMuted }, style = LabelMediumSemiBold)
        BasicText(text = value, color = { c.textPrimary }, style = BodyLargeBold)
    }
}

@Composable
private fun HoursCard(
    hours: List<HourUiModel>,
    currentHour: CurrentHourUiModel?,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val labels = remember { Chi.entries.map(::chiName) }

    DetailCard(modifier = modifier) {
        CardTitle(text = stringResource(Res.string.day_detail_good_hours))
        Row(
            modifier = Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppHourDial(
                labels = labels,
                goodHourIndexes = hours.mapTo(mutableSetOf()) { it.index },
                currentHourIndex = currentHour?.index,
                size = 140.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                hours.forEach { hour ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bottomDivider()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicText(text = hour.name, color = { c.primaryDeep }, style = BodyLargeBold)
                        BasicText(text = hour.range, color = { c.textBody }, style = BodySmall)
                    }
                }
            }
        }
        if (currentHour != null) {
            BasicText(
                text = stringResource(
                    Res.string.day_detail_current_hour,
                    currentHour.name,
                    currentHour.range,
                    periodText(currentHour.period),
                ),
                modifier = Modifier.padding(top = 10.dp),
                color = { c.textMuted },
                style = BodySmall,
            )
        }
    }
}

@Composable
private fun periodText(period: DayPeriodValue): String = stringResource(
    when (period) {
        DayPeriodValue.MORNING -> Res.string.day_detail_period_morning
        DayPeriodValue.NOON -> Res.string.day_detail_period_noon
        DayPeriodValue.AFTERNOON -> Res.string.day_detail_period_afternoon
        DayPeriodValue.EVENING -> Res.string.day_detail_period_evening
        DayPeriodValue.NIGHT -> Res.string.day_detail_period_night
    },
)

@Composable
private fun AdviceCard(
    goodFor: List<String>,
    avoidFor: List<String>,
    modifier: Modifier = Modifier,
) {
    DetailCard(modifier = modifier) {
        if (goodFor.isNotEmpty()) {
            CardTitle(text = stringResource(Res.string.day_detail_good_for))
            goodFor.forEach { AdviceRow(text = it, isGood = true) }
        }
        if (avoidFor.isNotEmpty()) {
            CardTitle(
                text = stringResource(Res.string.day_detail_avoid_for),
                modifier = Modifier.padding(top = if (goodFor.isEmpty()) 0.dp else 14.dp),
            )
            avoidFor.forEach { AdviceRow(text = it, isGood = false) }
        }
    }
}

@Composable
private fun AdviceRow(
    text: String,
    isGood: Boolean,
) {
    val c = LocalAppColors.current

    Row(
        modifier = Modifier.padding(top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(if (isGood) DesignRes.drawable.ic_check else DesignRes.drawable.ic_x),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            colorFilter = ColorFilter.tint(if (isGood) c.primaryMain else c.accentRed),
        )
        BasicText(text = text, color = { c.textPrimary }, style = BodyLarge)
    }
}

@Composable
private fun StarsCard(
    goodStars: List<String>,
    badStars: List<String>,
    modifier: Modifier = Modifier,
) {
    DetailCard(modifier = modifier) {
        CardTitle(text = stringResource(Res.string.day_detail_stars))
        StarGroup(label = stringResource(Res.string.day_detail_good_stars), stars = goodStars, tint = AppGlassTint.PRIMARY)
        StarGroup(label = stringResource(Res.string.day_detail_bad_stars), stars = badStars, tint = AppGlassTint.RED)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StarGroup(
    label: String,
    stars: List<String>,
    tint: AppGlassTint,
) {
    if (stars.isEmpty()) return
    val c = LocalAppColors.current

    BasicText(
        text = label,
        modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
        color = { c.textMuted },
        style = LabelMediumSemiBold,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        stars.forEach { AppBadge(text = it, tint = tint) }
    }
}

@Composable
private fun ClashingCard(
    ages: List<String>,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    DetailCard(modifier = modifier) {
        CardTitle(text = stringResource(Res.string.day_detail_clashing_ages))
        BasicText(
            text = ages.joinToString(", "),
            modifier = Modifier.padding(top = 8.dp),
            color = { c.textPrimary },
            style = BodyLargeSemiBold,
        )
    }
}

@Composable
private fun ReferenceLine() {
    val c = LocalAppColors.current

    Row(
        modifier = Modifier.padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Image(
            painter = painterResource(DesignRes.drawable.ic_info),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            colorFilter = ColorFilter.tint(c.textMuted),
        )
        BasicText(text = stringResource(Res.string.day_detail_reference), color = { c.textMuted }, style = BodySmall)
    }
}

@Composable
private fun PrayerButton(
    prayer: PrayerShortcutUiModel,
    onIntent: (DayDetailIntent) -> Unit,
) {
    AppPrimaryButton(
        text = stringResource(if (prayer.isFullMoon) Res.string.day_detail_prayer_ram else Res.string.day_detail_prayer_mung1),
        onClick = { onIntent(DayDetailIntent.OpenPrayer) },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ErrorCard(onRetry: () -> Unit) {
    val c = LocalAppColors.current

    DetailCard {
        BasicText(text = stringResource(Res.string.today_error), color = { c.textPrimary }, style = BodyMediumBold)
        AppTextButton(text = stringResource(Res.string.today_retry), onClick = onRetry)
    }
}

@Composable
private fun CardTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    BasicText(
        text = text,
        modifier = modifier.semantics { heading() },
        color = { c.textPrimary },
        style = TitleLarge,
    )
}

@Composable
private fun DetailCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AppGlass(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(17.dp)) { content() }
    }
}

private fun Modifier.entrance(index: Int, isStaggered: Boolean, elapsedMillis: () -> Float): Modifier =
    graphicsLayer {
        val start = if (isStaggered) index * 60f else 0f
        val duration = if (isStaggered) AppMotion.DurationMillis.Enter.toFloat() else AppMotion.DurationMillis.Quick.toFloat()
        val progress = AppMotion.Easing.Enter.transform(((elapsedMillis() - start) / duration).coerceIn(0f, 1f))
        alpha = progress
        if (isStaggered) translationY = (1f - progress) * 16.dp.toPx()
    }

private fun previewState(isToday: Boolean = true, isFull: Boolean = true): DayDetailState = DayDetailState(
    isLoading = false,
    date = LocalDate(2026, 12, 8),
    header = DayDetailHeaderUiModel(
        weekday = "Thứ Ba",
        isToday = isToday,
        day = 8,
        month = 12,
        year = 2026,
        lunarFull = "30 tháng 10 năm Bính Ngọ",
        dayCanChi = "Bính Thìn",
        monthCanChi = "Kỷ Hợi",
        yearCanChi = "Bính Ngọ",
        solarTerm = "Đại tuyết",
        badges = if (isFull) listOf("Ngày hoàng đạo · Tư Mệnh", "Trực Định") else emptyList(),
    ),
    goodHours = listOf(
        HourUiModel(2, "Dần", "3–5 giờ"),
        HourUiModel(4, "Thìn", "7–9 giờ"),
        HourUiModel(5, "Tỵ", "9–11 giờ"),
        HourUiModel(8, "Thân", "15–17 giờ"),
        HourUiModel(9, "Dậu", "17–19 giờ"),
        HourUiModel(11, "Hợi", "21–23 giờ"),
    ),
    currentHour = if (isToday) CurrentHourUiModel(3, "Mão", "5–7 giờ", DayPeriodValue.MORNING) else null,
    goodFor = if (isFull) listOf("Cầu an, lễ chùa", "Ký kết, giao dịch", "Nhập học, khai bút") else emptyList(),
    avoidFor = if (isFull) listOf("Kiện tụng", "Đi xa") else emptyList(),
    goodStars = if (isFull) listOf("Thiên hỷ", "Sinh khí", "Phúc sinh") else emptyList(),
    badStars = if (isFull) listOf("Thiên cương", "Hoang vu") else emptyList(),
    clashingAges = if (isFull) listOf("Nhâm Tuất", "Canh Tuất") else emptyList(),
    prayerShortcut = if (isFull) null else PrayerShortcutUiModel("van_khan_ram", isFullMoon = true),
)

@Preview(widthDp = 360, heightDp = 1540)
@Composable
private fun DayDetailContentPreview() {
    Theme { DayDetailContent(state = previewState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 1540)
@Composable
private fun DayDetailContentDarkPreview() {
    Theme(isDark = true) { DayDetailContent(state = previewState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 2600, fontScale = 2f)
@Composable
private fun DayDetailContentLargeFontPreview() {
    Theme { DayDetailContent(state = previewState(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 900)
@Composable
private fun DayDetailContentMissingRulesPreview() {
    Theme { DayDetailContent(state = previewState(isToday = false, isFull = false), onIntent = {}) }
}
