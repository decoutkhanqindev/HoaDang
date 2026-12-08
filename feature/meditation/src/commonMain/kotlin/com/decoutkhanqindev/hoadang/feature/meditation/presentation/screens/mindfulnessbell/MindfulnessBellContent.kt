package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.common.timeShort
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppChipFace
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSelectField
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSoundPickerSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitch
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTimeSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppValueRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.AppPressIndication
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_bell
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_info
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_moon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_sun_horizon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_friday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_monday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_saturday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_sunday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_thursday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_tuesday
import com.decoutkhanqindev.hoadang.core.designsystem.resources.weekday_short_wednesday
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyXLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.BellSoundValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.MindfulnessSheetValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.bellSoundOptions
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.MindfulnessBellViewModel.Companion.INTERVAL_OPTIONS
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.MindfulnessBellViewModel.Companion.TIME_STEP_MINUTES
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.state.MindfulnessBellIntent
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.state.MindfulnessBellState
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_bell_sound
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_done_action
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_duration_value
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_bell_sheet
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_days_label
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_enable
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_enable_a11y
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_footer
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_from
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_interval_label
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_late_body
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_late_title
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_next_at
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_off
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_title
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_to
import com.decoutkhanqindev.hoadang.feature.meditation.resources.mindfulness_window_label
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun MindfulnessBellContent(
    state: MindfulnessBellState,
    onIntent: (MindfulnessBellIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    scrollState: ScrollState = rememberScrollState(),
) {
    val c = LocalAppColors.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val settingsAlpha = animateFloatAsState(
        targetValue = if (state.isEnabled) 1f else 0.6f,
        animationSpec = motionSpec(
            level = LocalMotionLevel.current,
            full = tween(AppMotion.DurationMillis.Quick),
            reduced = tween(AppMotion.DurationMillis.Quick),
        ),
        label = "MindfulnessSettingsAlpha",
    )

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 250.dp,
                redY = 90.dp,
                redSize = 160.dp,
                blueX = (-120).dp,
                blueY = 640.dp,
                blueSize = 230.dp,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .windowInsetsPadding(WindowInsets.systemBars)
                .verticalScroll(scrollState)
                .padding(start = 16.dp, top = 64.dp, end = 16.dp, bottom = 24.dp),
        ) {
            EnableCard(
                isEnabled = state.isEnabled,
                nextAt = state.nextAt,
                onToggle = { onIntent(MindfulnessBellIntent.ToggleBell(it)) },
            )
            ExactAlarmWarning(
                isVisible = state.isEnabled && !state.canScheduleExact,
                onClick = { onIntent(MindfulnessBellIntent.NavigateToExactAlarm) },
            )
            Column(
                modifier = Modifier
                    .padding(top = 18.dp)
                    .graphicsLayer {
                        alpha = settingsAlpha.value
                        compositingStrategy = CompositingStrategy.ModulateAlpha
                    },
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column {
                    AppSectionLabel(text = stringResource(Res.string.mindfulness_interval_label))
                    IntervalChips(
                        intervalMinutes = state.intervalMinutes,
                        onSelect = { onIntent(MindfulnessBellIntent.SelectInterval(it)) },
                    )
                }
                Column {
                    AppSectionLabel(text = stringResource(Res.string.mindfulness_window_label))
                    WindowFields(
                        windowStart = state.windowStart,
                        windowEnd = state.windowEnd,
                        onOpen = { onIntent(MindfulnessBellIntent.ShowSheet(it)) },
                    )
                }
                Column {
                    AppSectionLabel(text = stringResource(Res.string.mindfulness_days_label))
                    DayChips(
                        days = state.days,
                        onToggle = { onIntent(MindfulnessBellIntent.ToggleDay(it)) },
                    )
                }
                AppGlass(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape20dp,
                ) {
                    AppValueRow(
                        title = stringResource(Res.string.meditation_bell_sound),
                        onClick = { onIntent(MindfulnessBellIntent.ShowSheet(MindfulnessSheetValue.BELL)) },
                        modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp),
                        icon = DesignRes.drawable.ic_hd_bell,
                        value = stringResource(state.bell.title),
                        hasDivider = false,
                    )
                }
                BasicText(
                    text = stringResource(Res.string.mindfulness_footer),
                    modifier = Modifier.padding(horizontal = 2.dp),
                    color = { c.textMuted },
                    style = BodySmall,
                )
            }
        }
        AppTopBar(
            title = stringResource(Res.string.mindfulness_title),
            onNavigateBack = { onIntent(MindfulnessBellIntent.NavigateBack) },
            isScrolled = isScrolled,
        )
        MindfulnessSheets(state = state, onIntent = onIntent)
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(16.dp),
        )
    }
}

@Composable
private fun EnableCard(
    isEnabled: Boolean,
    nextAt: LocalTime?,
    onToggle: (Boolean) -> Unit,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current
    val switchLabel = stringResource(Res.string.mindfulness_enable_a11y)
    val status = when {
        !isEnabled -> stringResource(Res.string.mindfulness_off)
        nextAt != null -> stringResource(Res.string.mindfulness_next_at, timeShort(nextAt))
        else -> null
    }

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 12.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(
                modifier = Modifier
                    .size(26.dp)
                    .drawIcon(painterResource(DesignRes.drawable.ic_hd_bell)) { c.primaryMain },
            )
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = stringResource(Res.string.mindfulness_enable),
                    color = { c.textPrimary },
                    style = BodyXLargeBold,
                )
                if (status != null) {
                    BasicText(
                        text = status,
                        color = { if (isEnabled) c.primaryDeep else c.textMuted },
                        style = BodySmallSemiBold,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(56.dp, 48.dp)
                    .toggleable(
                        value = isEnabled,
                        interactionSource = null,
                        indication = null,
                        role = Role.Switch,
                    ) { isOn ->
                        haptic(HapticToken.TOGGLE)
                        onToggle(isOn)
                    }
                    .semantics { contentDescription = switchLabel },
                contentAlignment = Alignment.CenterEnd,
            ) {
                AppSwitch(isChecked = isEnabled)
            }
        }
    }
}

@Composable
private fun ExactAlarmWarning(
    isVisible: Boolean,
    onClick: () -> Unit,
) {
    val level = LocalMotionLevel.current

    AnimatedVisibility(
        visible = isVisible,
        enter = when (level) {
            MotionLevel.FULL -> expandVertically(tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Standard)) +
                fadeIn(tween(AppMotion.DurationMillis.Base))
            MotionLevel.REDUCED -> fadeIn(tween(AppMotion.DurationMillis.Quick))
            MotionLevel.MINIMAL -> EnterTransition.None
        },
        exit = when (level) {
            MotionLevel.FULL -> shrinkVertically(tween(AppMotion.DurationMillis.Base, easing = AppMotion.Easing.Standard)) +
                fadeOut(tween(AppMotion.DurationMillis.Base))
            MotionLevel.REDUCED -> fadeOut(tween(AppMotion.DurationMillis.Quick))
            MotionLevel.MINIMAL -> ExitTransition.None
        },
        label = "ExactAlarmWarning",
    ) {
        ExactAlarmWarningCard(onClick = onClick, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun ExactAlarmWarningCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier
            .fillMaxWidth()
            .onClick(shape = RoundedCornerShape18dp, action = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button },
        shape = RoundedCornerShape18dp,
        tint = AppGlassTint.RED,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(
                modifier = Modifier
                    .size(24.dp)
                    .drawIcon(painterResource(DesignRes.drawable.ic_info)) { c.accentRed },
            )
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = stringResource(Res.string.mindfulness_late_title),
                    color = { c.textPrimary },
                    style = BodyMediumBold,
                )
                BasicText(
                    text = stringResource(Res.string.mindfulness_late_body),
                    color = { c.textBody },
                    style = BodySmall,
                )
            }
            Spacer(
                modifier = Modifier
                    .size(20.dp)
                    .drawIcon(painterResource(DesignRes.drawable.ic_caret_right)) { c.textMuted },
            )
        }
    }
}

@Composable
private fun IntervalChips(
    intervalMinutes: Int,
    onSelect: (Int) -> Unit,
) {
    val haptic = LocalHaptic.current

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        INTERVAL_OPTIONS.forEach { minutes ->
            val isSelected = minutes == intervalMinutes
            AppChipFace(
                text = stringResource(Res.string.meditation_duration_value, minutes),
                isSelected = isSelected,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = isSelected,
                        interactionSource = null,
                        indication = AppPressIndication,
                        role = Role.RadioButton,
                    ) {
                        if (!isSelected) haptic(HapticToken.TOGGLE)
                        onSelect(minutes)
                    }
                    .padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun WindowFields(
    windowStart: LocalTime,
    windowEnd: LocalTime,
    onOpen: (MindfulnessSheetValue) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AppSelectField(
            label = stringResource(Res.string.mindfulness_from),
            value = timeShort(windowStart),
            onClick = { onOpen(MindfulnessSheetValue.WINDOW_START) },
            modifier = Modifier.weight(1f),
            leadingIcon = DesignRes.drawable.ic_sun_horizon,
        )
        AppSelectField(
            label = stringResource(Res.string.mindfulness_to),
            value = timeShort(windowEnd),
            onClick = { onOpen(MindfulnessSheetValue.WINDOW_END) },
            modifier = Modifier.weight(1f),
            leadingIcon = DesignRes.drawable.ic_moon,
        )
    }
}

@Composable
private fun DayChips(
    days: Set<DayOfWeek>,
    onToggle: (DayOfWeek) -> Unit,
) {
    val haptic = LocalHaptic.current

    Row {
        DayOfWeek.entries.forEach { day ->
            val isSelected = day in days
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .toggleable(
                        value = isSelected,
                        interactionSource = null,
                        indication = AppPressIndication,
                        role = Role.Checkbox,
                    ) {
                        haptic(HapticToken.TOGGLE)
                        onToggle(day)
                    },
                contentAlignment = Alignment.Center,
            ) {
                AppChipFace(
                    text = stringResource(day.shortName()),
                    isSelected = isSelected,
                    modifier = Modifier.sizeIn(minWidth = 40.dp),
                    isCompact = true,
                )
            }
        }
    }
}

@Composable
private fun MindfulnessSheets(
    state: MindfulnessBellState,
    onIntent: (MindfulnessBellIntent) -> Unit,
) {
    AppTimeSheet(
        isVisible = state.sheet == MindfulnessSheetValue.WINDOW_START,
        title = stringResource(Res.string.mindfulness_from),
        minuteOfDay = state.draftMinuteOfDay,
        onChange = { onIntent(MindfulnessBellIntent.ChangeDraftTime(it)) },
        onConfirm = { onIntent(MindfulnessBellIntent.ConfirmTime) },
        onDismiss = { onIntent(MindfulnessBellIntent.DismissSheet) },
        actionLabel = stringResource(Res.string.meditation_done_action),
        minuteStep = TIME_STEP_MINUTES,
    )
    AppTimeSheet(
        isVisible = state.sheet == MindfulnessSheetValue.WINDOW_END,
        title = stringResource(Res.string.mindfulness_to),
        minuteOfDay = state.draftMinuteOfDay,
        onChange = { onIntent(MindfulnessBellIntent.ChangeDraftTime(it)) },
        onConfirm = { onIntent(MindfulnessBellIntent.ConfirmTime) },
        onDismiss = { onIntent(MindfulnessBellIntent.DismissSheet) },
        actionLabel = stringResource(Res.string.meditation_done_action),
        minuteStep = TIME_STEP_MINUTES,
    )
    AppSoundPickerSheet(
        isVisible = state.sheet == MindfulnessSheetValue.BELL,
        title = stringResource(Res.string.mindfulness_bell_sheet),
        options = bellSoundOptions(),
        selectedId = state.bell.id,
        onSelect = { onIntent(MindfulnessBellIntent.SelectBell(it)) },
        onPreview = { onIntent(MindfulnessBellIntent.PreviewBell(it)) },
        onDismiss = { onIntent(MindfulnessBellIntent.DismissSheet) },
    )
}

private fun DayOfWeek.shortName(): StringResource = when (this) {
    DayOfWeek.MONDAY -> DesignRes.string.weekday_short_monday
    DayOfWeek.TUESDAY -> DesignRes.string.weekday_short_tuesday
    DayOfWeek.WEDNESDAY -> DesignRes.string.weekday_short_wednesday
    DayOfWeek.THURSDAY -> DesignRes.string.weekday_short_thursday
    DayOfWeek.FRIDAY -> DesignRes.string.weekday_short_friday
    DayOfWeek.SATURDAY -> DesignRes.string.weekday_short_saturday
    DayOfWeek.SUNDAY -> DesignRes.string.weekday_short_sunday
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MindfulnessBellContentPreview() {
    Theme(isDark = false) {
        MindfulnessBellContent(state = previewMindfulnessState(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MindfulnessBellContentDarkPreview() {
    Theme(isDark = true) {
        MindfulnessBellContent(state = previewMindfulnessState(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun MindfulnessBellContentLargeFontPreview() {
    Theme(isDark = false) {
        MindfulnessBellContent(state = previewMindfulnessState(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MindfulnessBellContentOffPreview() {
    Theme(isDark = false) {
        MindfulnessBellContent(state = previewMindfulnessState(isEnabled = false), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MindfulnessBellTimeSheetPreview() {
    Theme(isDark = false) {
        MindfulnessBellContent(state = previewMindfulnessState(sheet = MindfulnessSheetValue.WINDOW_START), onIntent = {})
    }
}

private fun previewMindfulnessState(
    isEnabled: Boolean = true,
    sheet: MindfulnessSheetValue? = null,
) = MindfulnessBellState(
    isLoading = false,
    isEnabled = isEnabled,
    days = DayOfWeek.entries.toSet() - DayOfWeek.SUNDAY,
    bell = BellSoundValue.SMALL,
    nextAt = LocalTime(10, 30),
    canScheduleExact = false,
    sheet = sheet,
    draftMinuteOfDay = 7 * 60,
)
