package com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation

import androidx.compose.runtime.Composable
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSoundOption
import org.jetbrains.compose.resources.stringResource

@Composable
fun bellSoundOptions(): List<AppSoundOption> = BellSoundValue.entries.map { bell ->
    AppSoundOption(id = bell.id, name = stringResource(bell.title), description = stringResource(bell.note))
}
