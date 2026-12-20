package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppChip
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSliderRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.touchOutset
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.MalaViewModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaIntent
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.mala.state.MalaState
import com.decoutkhanqindev.hoadang.feature.practice.resources.Res
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_anti_mistouch
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_anti_mistouch_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_bead_haptic
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_bead_haptic_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_bead_sound
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_bead_sound_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_beads_per_round
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_beads_per_round_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_done
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_keep_screen_on
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_keep_screen_on_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_round_bell
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_round_bell_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_settings_title
import com.decoutkhanqindev.hoadang.feature.practice.resources.mala_volume
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_bell
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_shield_check
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_speaker_high
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_speaker_low
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_sun
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_vibrate
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_waveform

@Composable
fun MalaSettingsSheet(
    state: MalaState,
    onIntent: (MalaIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val settings = state.settings

    AppSheet(
        isVisible = settings.showSheet,
        onDismissRequest = { onIntent(MalaIntent.Settings.DismissSettingsSheet) },
        modifier = modifier,
    ) {
        AppSheetHeader(
            title = stringResource(Res.string.mala_settings_title),
            actionLabel = stringResource(Res.string.mala_done),
            onAction = { onIntent(MalaIntent.Settings.DismissSettingsSheet) },
        )
        Column(modifier = Modifier.padding(bottom = 20.dp)) {
            AppSectionLabel(
                text = stringResource(Res.string.mala_beads_per_round),
                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                startPadding = 0.dp,
            )
            FlowRow(
                modifier = Modifier.touchOutset(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MalaViewModel.BEADS_PER_ROUND_OPTIONS.forEach { beads ->
                    AppChip(
                        text = beads.toString(),
                        isSelected = beads == state.beadsPerRound,
                        onClick = { onIntent(MalaIntent.Settings.SelectBeadsPerRound(beads)) },
                        modifier = Modifier.widthIn(min = 64.dp),
                    )
                }
            }
            BasicText(
                text = stringResource(Res.string.mala_beads_per_round_note),
                modifier = Modifier.padding(top = 8.dp, bottom = 14.dp),
                color = { c.textMuted },
                style = LabelLarge,
            )
            AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
                Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp)) {
                    AppSwitchRow(
                        title = stringResource(Res.string.mala_bead_haptic),
                        subtitle = stringResource(Res.string.mala_bead_haptic_note),
                        isChecked = settings.isBeadHapticEnabled,
                        onCheckedChange = { onIntent(MalaIntent.Settings.ToggleBeadHaptic(it)) },
                        icon = DesignRes.drawable.ic_vibrate,
                    )
                    AppSwitchRow(
                        title = stringResource(Res.string.mala_bead_sound),
                        subtitle = stringResource(Res.string.mala_bead_sound_note),
                        isChecked = settings.isBeadSoundEnabled,
                        onCheckedChange = { onIntent(MalaIntent.Settings.ToggleBeadSound(it)) },
                        icon = DesignRes.drawable.ic_waveform,
                    )
                    AppSwitchRow(
                        title = stringResource(Res.string.mala_round_bell),
                        subtitle = stringResource(Res.string.mala_round_bell_note),
                        isChecked = settings.isRoundBellEnabled,
                        onCheckedChange = { onIntent(MalaIntent.Settings.ToggleRoundBell(it)) },
                        colorIcon = DesignRes.drawable.hd_bell,
                    )
                    AppSliderRow(
                        title = stringResource(Res.string.mala_volume),
                        value = (settings.volume * 100).roundToInt(),
                        valueRange = 0..100,
                        onValueChange = { onIntent(MalaIntent.Settings.ChangeVolume(it / 100f)) },
                        step = 5,
                        startIcon = DesignRes.drawable.ic_speaker_low,
                        endIcon = DesignRes.drawable.ic_speaker_high,
                        hasDivider = true,
                    )
                    AppSwitchRow(
                        title = stringResource(Res.string.mala_keep_screen_on),
                        subtitle = stringResource(Res.string.mala_keep_screen_on_note),
                        isChecked = settings.isKeepScreenOn,
                        onCheckedChange = { onIntent(MalaIntent.Settings.ToggleKeepScreenOn(it)) },
                        icon = DesignRes.drawable.ic_sun,
                    )
                    AppSwitchRow(
                        title = stringResource(Res.string.mala_anti_mistouch),
                        subtitle = stringResource(Res.string.mala_anti_mistouch_note),
                        isChecked = settings.isAntiMistouchEnabled,
                        onCheckedChange = { onIntent(MalaIntent.Settings.ToggleAntiMistouch(it)) },
                        icon = DesignRes.drawable.ic_shield_check,
                        hasDivider = false,
                    )
                }
            }
        }
    }
}
