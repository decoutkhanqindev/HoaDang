package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppChip
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIncense
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSoundOption
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSoundPickerSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitch
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppValueRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell_ringing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_down
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hourglass_medium
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_play
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_repeat
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyXLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number92
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape22dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.BellSoundValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.SetupSheetValue
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation.bellSoundOptions
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings.Companion.PREPARE_SECONDS
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.MeditationSetupViewModel.Companion.QUICK_DURATIONS
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.components.DurationSheet
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.components.IntervalBellSheet
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.state.MeditationSetupIntent
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.state.MeditationSetupState
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_duration_label
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_duration_value
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_end_bell
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_end_bell_sheet
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_interval_bell
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_interval_bell_sheet
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_interval_every
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_interval_too_long
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_minutes_unit
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_prepare_note
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_prepare_toggle
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_start
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_start_bell
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_start_bell_sheet
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun MeditationSetupContent(
    state: MeditationSetupState,
    onIntent: (MeditationSetupIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val bellOptions = bellSoundOptions()

    Box(modifier = modifier.fillMaxSize()) {
        LotusBackdrop(
            spot = LotusSpot(
                redX = 250.dp,
                redY = 120.dp,
                redSize = 160.dp,
                blueX = (-120).dp,
                blueY = 380.dp,
                blueSize = 230.dp,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .windowInsetsPadding(WindowInsets.systemBars),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(start = 16.dp, top = 64.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                DurationCard(
                    durationMinutes = state.durationMinutes,
                    onOpen = { onIntent(MeditationSetupIntent.ShowSheet(SetupSheetValue.DURATION)) },
                    onSelect = { onIntent(MeditationSetupIntent.SelectDuration(it)) },
                )
                BellGroup(state = state, onIntent = onIntent)
            }
            AppPrimaryButton(
                text = stringResource(Res.string.meditation_start),
                onClick = { onIntent(MeditationSetupIntent.StartMeditation) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
                icon = DesignRes.drawable.ic_play,
            )
        }
        AppTopBar(
            title = stringResource(Res.string.meditation_title),
            onNavigateBack = { onIntent(MeditationSetupIntent.NavigateBack) },
            isScrolled = isScrolled,
        )
        SetupSheets(state = state, bellOptions = bellOptions, onIntent = onIntent)
    }
}

@Composable
private fun DurationCard(
    durationMinutes: Int,
    onOpen: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val c = LocalAppColors.current
    val durationLabel = stringResource(Res.string.meditation_duration_value, durationMinutes)

    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape22dp,
    ) {
        AppIncense(
            burnedFraction = { 0f },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 18.dp, end = 26.dp)
                .size(96.dp, 134.dp),
            isBurning = false,
            hasSmoke = false,
        )
        Column(modifier = Modifier.padding(start = 17.dp, top = 22.dp, end = 17.dp, bottom = 17.dp)) {
            BasicText(
                text = stringResource(Res.string.meditation_duration_label),
                color = { c.textMuted },
                style = LabelMediumSemiBold,
            )
            Row(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .onClick(action = onOpen)
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        contentDescription = durationLabel
                    },
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BasicText(
                    text = durationMinutes.toString(),
                    color = { c.primaryDeep },
                    style = Number92,
                    modifier = Modifier.alignByBaseline(),
                )
                BasicText(
                    text = stringResource(Res.string.meditation_minutes_unit),
                    color = { c.textMuted },
                    style = BodyXLargeBold,
                    modifier = Modifier
                        .padding(start = 2.dp)
                        .alignByBaseline(),
                )
                Spacer(
                    modifier = Modifier
                        .alignBy { it.measuredHeight }
                        .size(18.dp)
                        .drawIcon(painterResource(DesignRes.drawable.ic_caret_down)) { c.textMuted },
                )
            }
            FlowRow(
                modifier = Modifier.padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                QUICK_DURATIONS.forEach { minutes ->
                    AppChip(
                        text = minutes.toString(),
                        isSelected = minutes == durationMinutes,
                        onClick = { onSelect(minutes) },
                        modifier = Modifier.widthIn(min = 52.dp),
                        contentDescription = stringResource(Res.string.meditation_duration_value, minutes),
                    )
                }
            }
        }
    }
}

@Composable
private fun BellGroup(
    state: MeditationSetupState,
    onIntent: (MeditationSetupIntent) -> Unit,
) {
    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp)) {
            AppValueRow(
                title = stringResource(Res.string.meditation_start_bell),
                onClick = { onIntent(MeditationSetupIntent.ShowSheet(SetupSheetValue.START_BELL)) },
                icon = DesignRes.drawable.ic_bell,
                value = stringResource(state.startBell.title),
            )
            IntervalRow(
                isEnabled = state.isIntervalEnabled,
                subtitle = if (state.isIntervalTooLong) {
                    stringResource(Res.string.meditation_interval_too_long)
                } else {
                    stringResource(Res.string.meditation_interval_every, state.intervalMinutes)
                },
                onOpen = { onIntent(MeditationSetupIntent.ShowSheet(SetupSheetValue.INTERVAL)) },
                onToggle = { onIntent(MeditationSetupIntent.ToggleInterval(it)) },
            )
            AppValueRow(
                title = stringResource(Res.string.meditation_end_bell),
                onClick = { onIntent(MeditationSetupIntent.ShowSheet(SetupSheetValue.END_BELL)) },
                icon = DesignRes.drawable.ic_bell_ringing,
                value = stringResource(state.endBell.title),
            )
            AppSwitchRow(
                title = stringResource(Res.string.meditation_prepare_toggle, PREPARE_SECONDS),
                isChecked = state.isPrepareEnabled,
                onCheckedChange = { onIntent(MeditationSetupIntent.TogglePrepare(it)) },
                subtitle = stringResource(Res.string.meditation_prepare_note),
                icon = DesignRes.drawable.ic_hourglass_medium,
                hasDivider = false,
            )
        }
    }
}

@Composable
private fun IntervalRow(
    isEnabled: Boolean,
    subtitle: String,
    onOpen: () -> Unit,
    onToggle: (Boolean) -> Unit,
) {
    val haptic = LocalHaptic.current
    val title = stringResource(Res.string.meditation_interval_bell)

    AppRow(
        title = title,
        modifier = Modifier
            .onClick(action = onOpen)
            .semantics { role = Role.Button },
        subtitle = subtitle,
        icon = DesignRes.drawable.ic_repeat,
    ) {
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
                .semantics { contentDescription = title },
            contentAlignment = Alignment.CenterEnd,
        ) {
            AppSwitch(isChecked = isEnabled)
        }
    }
}

@Composable
private fun SetupSheets(
    state: MeditationSetupState,
    bellOptions: List<AppSoundOption>,
    onIntent: (MeditationSetupIntent) -> Unit,
) {
    DurationSheet(
        isVisible = state.sheet == SetupSheetValue.DURATION,
        draftMinutes = state.draftDurationMinutes,
        onChange = { onIntent(MeditationSetupIntent.ChangeDraftDuration(it)) },
        onConfirm = { onIntent(MeditationSetupIntent.ConfirmDuration) },
        onDismiss = { onIntent(MeditationSetupIntent.DismissSheet) },
    )
    IntervalBellSheet(
        isVisible = state.sheet == SetupSheetValue.INTERVAL,
        intervalMinutes = state.intervalMinutes,
        bellName = stringResource(state.intervalBell.title),
        isTooLong = state.isIntervalTooLong,
        onSelectInterval = { onIntent(MeditationSetupIntent.SelectInterval(it)) },
        onOpenBell = { onIntent(MeditationSetupIntent.ShowSheet(SetupSheetValue.INTERVAL_BELL)) },
        onDismiss = { onIntent(MeditationSetupIntent.DismissSheet) },
    )
    BellSheet(SetupSheetValue.START_BELL, Res.string.meditation_start_bell_sheet, state.startBell, state.sheet, bellOptions, onIntent)
    BellSheet(SetupSheetValue.INTERVAL_BELL, Res.string.meditation_interval_bell_sheet, state.intervalBell, state.sheet, bellOptions, onIntent)
    BellSheet(SetupSheetValue.END_BELL, Res.string.meditation_end_bell_sheet, state.endBell, state.sheet, bellOptions, onIntent)
}

@Composable
private fun BellSheet(
    slot: SetupSheetValue,
    title: StringResource,
    bell: BellSoundValue,
    sheet: SetupSheetValue?,
    options: List<AppSoundOption>,
    onIntent: (MeditationSetupIntent) -> Unit,
) {
    AppSoundPickerSheet(
        isVisible = sheet == slot,
        title = stringResource(title),
        options = options,
        selectedId = bell.id,
        onSelect = { onIntent(MeditationSetupIntent.SelectBell(slot, it)) },
        onPreview = { onIntent(MeditationSetupIntent.PreviewBell(it)) },
        onDismiss = { onIntent(MeditationSetupIntent.DismissSheet) },
    )
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MeditationSetupContentPreview() {
    Theme(isDark = false) {
        MeditationSetupContent(state = previewSetupState(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MeditationSetupContentDarkPreview() {
    Theme(isDark = true) {
        MeditationSetupContent(state = previewSetupState(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun MeditationSetupContentLargeFontPreview() {
    Theme(isDark = false) {
        MeditationSetupContent(state = previewSetupState(), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MeditationSetupDurationSheetPreview() {
    Theme(isDark = false) {
        MeditationSetupContent(state = previewSetupState(sheet = SetupSheetValue.DURATION), onIntent = {})
    }
}

private fun previewSetupState(sheet: SetupSheetValue? = null) = MeditationSetupState(
    durationMinutes = 20,
    isIntervalEnabled = true,
    sheet = sheet,
)
