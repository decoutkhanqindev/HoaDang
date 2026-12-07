package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTimeWheel
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.mindfulnessbell.MindfulnessBellViewModel.Companion.TIME_STEP_MINUTES
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_done_action
import org.jetbrains.compose.resources.stringResource

@Composable
fun WindowTimeSheet(
    isVisible: Boolean,
    title: String,
    minuteOfDay: Int,
    onChange: (Int) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AppSheetHeader(
            title = title,
            actionLabel = stringResource(Res.string.meditation_done_action),
            onAction = onConfirm,
        )
        AppTimeWheel(
            minuteOfDay = minuteOfDay,
            onMinuteOfDayChange = onChange,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
            minuteStep = TIME_STEP_MINUTES,
        )
    }
}
