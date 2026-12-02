package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppOptionRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSegmentedTabs
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSliderRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSwitchRow
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_play
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument.InstrumentValue
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentIntent
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentState
import com.decoutkhanqindev.hoadang.feature.practice.resources.Res
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_done
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_mute
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_mute_note
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_pick_sound
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_preview
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_silent_mode
import com.decoutkhanqindev.hoadang.feature.practice.resources.instrument_silent_mode_note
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
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Column(modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 8.dp)) {
            sound.sheetInstrument.soundIds.forEach { soundId ->
                val name = stringResource(soundName(soundId))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppOptionRow(
                        label = name,
                        subtitle = soundNote(soundId)?.let { stringResource(it) },
                        isSelected = soundId == sound.selectedSoundId,
                        onClick = { onIntent(InstrumentIntent.Sound.SelectSound(soundId)) },
                        modifier = Modifier.weight(1f),
                    )
                    AppIconButton(
                        icon = DesignRes.drawable.ic_play,
                        contentDescription = stringResource(Res.string.instrument_preview, name),
                        onClick = { onIntent(InstrumentIntent.Sound.PreviewSound(soundId)) },
                    )
                }
            }
        }
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            AppSliderRow(
                title = stringResource(Res.string.instrument_volume),
                value = (sound.volume * 100).roundToInt(),
                valueRange = 0..100,
                onValueChange = { onIntent(InstrumentIntent.Sound.ChangeVolume(it / 100f)) },
                step = 5,
            )
            AppSwitchRow(
                title = stringResource(Res.string.instrument_mute),
                subtitle = stringResource(Res.string.instrument_mute_note),
                isChecked = sound.isMuted,
                onCheckedChange = { onIntent(InstrumentIntent.Sound.ToggleMute(it)) },
            )
            AppSwitchRow(
                title = stringResource(Res.string.instrument_silent_mode),
                subtitle = stringResource(Res.string.instrument_silent_mode_note),
                isChecked = sound.isPlayInSilentMode,
                onCheckedChange = { onIntent(InstrumentIntent.Sound.TogglePlayInSilentMode(it)) },
                hasDivider = false,
            )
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
