package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppChip
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppValueRow
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.MeditationSetupViewModel.Companion.INTERVAL_OPTIONS
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_bell_sound
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_done_action
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_duration_value
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_interval_bell
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_interval_too_long
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell

@Composable
fun IntervalBellSheet(
    isVisible: Boolean,
    intervalMinutes: Int,
    bellName: String,
    isTooLong: Boolean,
    onSelectInterval: (Int) -> Unit,
    onOpenBell: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AppSheetHeader(
            title = stringResource(Res.string.meditation_interval_bell),
            actionLabel = stringResource(Res.string.meditation_done_action),
            onAction = onDismiss,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            INTERVAL_OPTIONS.forEach { minutes ->
                AppChip(
                    text = minutes.toString(),
                    isSelected = minutes == intervalMinutes,
                    onClick = { onSelectInterval(minutes) },
                    modifier = Modifier.weight(1f),
                    contentDescription = stringResource(Res.string.meditation_duration_value, minutes),
                )
            }
        }
        if (isTooLong) {
            BasicText(
                text = stringResource(Res.string.meditation_interval_too_long),
                color = { c.textMuted },
                style = BodySmall,
                modifier = Modifier.padding(top = 10.dp),
            )
        }
        AppValueRow(
            title = stringResource(Res.string.meditation_bell_sound),
            onClick = onOpenBell,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
            icon = DesignRes.drawable.ic_bell,
            value = bellName,
            hasDivider = false,
        )
    }
}
