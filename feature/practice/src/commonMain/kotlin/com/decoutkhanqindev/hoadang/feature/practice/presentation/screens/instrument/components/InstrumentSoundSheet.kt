package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSliderRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSoundOption
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSoundOptionRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_speaker_high
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_speaker_low
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_speaker_slash
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument.InstrumentValue
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentIntent
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentState
import com.decoutkhanqindev.hoadang.feature.practice.resources.Res
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_done
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_mute
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_mute_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_pick_sound
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_silent_mode
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_bell_family
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_bell_family_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_bell_small
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_bell_small_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_bell_temple
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_bell_temple_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_khanh
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_mo_bamboo
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_mo_bamboo_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_mo_large
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_mo_large_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_mo_small
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_mo_small_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_tab_bell
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_tab_khanh
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_sound_tab_mo
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_volume
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun InstrumentSoundSheet(
    state: InstrumentState,
    onIntent: (InstrumentIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sound = state.sound

    AppSheet(
        isVisible = sound.showSheet,
        onDismissRequest = { onIntent(InstrumentIntent.Sound.DismissSoundSheet) },
        modifier = modifier,
    ) {
        AppSheetHeader(
            title = stringResource(Res.string.instrument_pick_sound),
            actionLabel = stringResource(Res.string.instrument_done),
            onAction = { onIntent(InstrumentIntent.Sound.DismissSoundSheet) },
        )
        AppSegmentedTabs(
            options = listOf(
                stringResource(Res.string.instrument_sound_tab_mo),
                stringResource(Res.string.instrument_sound_tab_bell),
                stringResource(Res.string.instrument_sound_tab_khanh),
            ),
            selectedIndex = sound.sheetInstrument.ordinal,
            onSelect = { onIntent(InstrumentIntent.Sound.SelectSheetInstrument(InstrumentValue.entries[it])) },
            modifier = Modifier.padding(top = 6.dp),
        )
        Column(modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)) {
            val soundIds = sound.sheetInstrument.soundIds
            soundIds.forEachIndexed { index, soundId ->
                AppSoundOptionRow(
                    option = AppSoundOption(
                        id = soundId,
                        name = stringResource(soundName(soundId)),
                        description = soundNote(soundId)?.let { stringResource(it) },
                    ),
                    isSelected = soundId == sound.selectedSoundId,
                    hasDivider = index < soundIds.lastIndex,
                    onSelect = { onIntent(InstrumentIntent.Sound.SelectSound(soundId)) },
                    onPreview = { onIntent(InstrumentIntent.Sound.PreviewSound(soundId)) },
                )
            }
        }
        AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
            Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp)) {
                AppSliderRow(
                    title = stringResource(Res.string.instrument_volume),
                    value = (sound.volume * 100).roundToInt(),
                    valueRange = 0..100,
                    onValueChange = { onIntent(InstrumentIntent.Sound.ChangeVolume(it / 100f)) },
                    step = 5,
                    startIcon = DesignRes.drawable.ic_speaker_low,
                    endIcon = DesignRes.drawable.ic_speaker_high,
                    hasDivider = true,
                )
                AppSwitchRow(
                    title = stringResource(Res.string.instrument_mute),
                    subtitle = stringResource(Res.string.instrument_mute_note),
                    isChecked = sound.isMuted,
                    onCheckedChange = { onIntent(InstrumentIntent.Sound.ToggleMute(it)) },
                    icon = DesignRes.drawable.ic_speaker_slash,
                    hasDivider = state.isIos,
                )
                if (state.isIos) {
                    AppSwitchRow(
                        title = stringResource(Res.string.instrument_silent_mode),
                        isChecked = sound.isPlayInSilentMode,
                        onCheckedChange = { onIntent(InstrumentIntent.Sound.TogglePlayInSilentMode(it)) },
                        icon = DesignRes.drawable.ic_speaker_high,
                        hasDivider = false,
                    )
                }
            }
        }
    }
}

private fun soundName(soundId: String): StringResource = when (soundId) {
    "mo_large" -> Res.string.instrument_sound_mo_large
    "mo_bamboo" -> Res.string.instrument_sound_mo_bamboo
    "bell_small" -> Res.string.instrument_sound_bell_small
    "bell_family" -> Res.string.instrument_sound_bell_family
    "bell_temple" -> Res.string.instrument_sound_bell_temple
    "khanh" -> Res.string.instrument_sound_khanh
    else -> Res.string.instrument_sound_mo_small
}

private fun soundNote(soundId: String): StringResource? = when (soundId) {
    "mo_small" -> Res.string.instrument_sound_mo_small_note
    "mo_large" -> Res.string.instrument_sound_mo_large_note
    "mo_bamboo" -> Res.string.instrument_sound_mo_bamboo_note
    "bell_small" -> Res.string.instrument_sound_bell_small_note
    "bell_family" -> Res.string.instrument_sound_bell_family_note
    "bell_temple" -> Res.string.instrument_sound_bell_temple_note
    else -> null
}
