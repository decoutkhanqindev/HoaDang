package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppChip
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppDateWheel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppWheelColumn
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.touchOutset
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.MeditationSetupViewModel.Companion.DURATION_STEP
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.MeditationSetupViewModel.Companion.MAX_DURATION
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.MeditationSetupViewModel.Companion.MIN_DURATION
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationsetup.MeditationSetupViewModel.Companion.SHEET_DURATIONS
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_done_action
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_duration_sheet_hint
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_duration_sheet_title
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_duration_value
import org.jetbrains.compose.resources.stringResource

@Composable
fun DurationSheet(
    isVisible: Boolean,
    draftMinutes: Int,
    onChange: (Int) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(Res.string.meditation_duration_sheet_title)

    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AppSheetHeader(
            title = title,
            subtitle = stringResource(Res.string.meditation_duration_sheet_hint, MIN_DURATION, MAX_DURATION),
            actionLabel = stringResource(Res.string.meditation_done_action),
            onAction = onConfirm,
        )
        AppDateWheel(
            columns = listOf(
                AppWheelColumn(
                    items = (MIN_DURATION..MAX_DURATION step DURATION_STEP).map {
                        stringResource(Res.string.meditation_duration_value, it)
                    },
                    selectedIndex = (draftMinutes - MIN_DURATION) / DURATION_STEP,
                    label = title,
                    width = 160.dp,
                ),
            ),
            onSelect = { _, index -> onChange(MIN_DURATION + index * DURATION_STEP) },
            modifier = Modifier.padding(top = 10.dp),
        )
        FlowRow(
            modifier = Modifier
                .padding(top = 14.dp, bottom = 24.dp)
                .touchOutset(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SHEET_DURATIONS.forEach { minutes ->
                AppChip(
                    text = minutes.toString(),
                    isSelected = minutes == draftMinutes,
                    onClick = { onChange(minutes) },
                    modifier = Modifier.widthIn(min = 70.dp),
                    contentDescription = stringResource(Res.string.meditation_duration_value, minutes),
                )
            }
        }
    }
}
