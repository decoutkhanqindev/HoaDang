package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppSheetPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_done
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bell_ringing
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_clock
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reminder_sheet_days_before
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reminder_sheet_days_chip
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reminder_sheet_days_range
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reminder_sheet_days_unit
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reminder_sheet_evening
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reminder_sheet_time
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppReminderSheet(
    isVisible: Boolean,
    title: String,
    daysBefore: Int,
    onDaysChange: (Int) -> Unit,
    minuteOfDay: Int,
    timeLabel: String,
    onMinuteOfDayChange: (Int) -> Unit,
    summary: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isEveningEnabled: Boolean? = null,
    eveningLine: String = "",
    onEveningChange: (Boolean) -> Unit = {},
) {
    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AppReminderSheetContent(
            title = title,
            daysBefore = daysBefore,
            onDaysChange = onDaysChange,
            minuteOfDay = minuteOfDay,
            timeLabel = timeLabel,
            onMinuteOfDayChange = onMinuteOfDayChange,
            summary = summary,
            onConfirm = onConfirm,
            isEveningEnabled = isEveningEnabled,
            eveningLine = eveningLine,
            onEveningChange = onEveningChange,
        )
    }
}

@Composable
private fun AppReminderSheetContent(
    title: String,
    daysBefore: Int,
    onDaysChange: (Int) -> Unit,
    minuteOfDay: Int,
    timeLabel: String,
    onMinuteOfDayChange: (Int) -> Unit,
    summary: String?,
    onConfirm: () -> Unit,
    isEveningEnabled: Boolean?,
    eveningLine: String,
    onEveningChange: (Boolean) -> Unit,
    isTimeWheelOpen: Boolean = false,
) {
    val c = LocalAppColors.current
    var isTimeOpen by rememberSaveable { mutableStateOf(isTimeWheelOpen) }

    AppSheetHeader(
        title = title,
        actionLabel = stringResource(Res.string.action_done),
        onAction = onConfirm,
    )
    Text(
        text = stringResource(Res.string.reminder_sheet_days_before),
        modifier = Modifier.padding(start = 2.dp, top = 8.dp, end = 2.dp, bottom = 8.dp),
        color = c.textMuted,
        style = LabelLargeSemiBold,
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppStepper(
            value = daysBefore.toString(),
            unit = " " + stringResource(Res.string.reminder_sheet_days_unit),
            onDecrease = { onDaysChange((daysBefore - 1).coerceAtLeast(1)) },
            onIncrease = { onDaysChange((daysBefore + 1).coerceAtMost(30)) },
            isDecreaseEnabled = daysBefore > 1,
            isIncreaseEnabled = daysBefore < 30,
        )
        Text(
            text = stringResource(Res.string.reminder_sheet_days_range),
            color = c.textMuted,
            style = LabelLarge,
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf(1, 3, 7, 14, 30).forEach { days ->
            AppChip(
                text = days.toString(),
                isSelected = days == daysBefore,
                onClick = { onDaysChange(days) },
                modifier = Modifier.weight(1f),
                contentDescription = stringResource(Res.string.reminder_sheet_days_chip, days),
            )
        }
    }
    AppSelectField(
        label = stringResource(Res.string.reminder_sheet_time),
        value = timeLabel,
        onClick = { isTimeOpen = !isTimeOpen },
        modifier = Modifier.padding(top = 14.dp),
        leadingIcon = Res.drawable.ic_clock,
    )
    AnimatedVisibility(visible = isTimeOpen) {
        AppTimeWheel(
            minuteOfDay = minuteOfDay,
            onMinuteOfDayChange = onMinuteOfDayChange,
            modifier = Modifier.padding(top = 8.dp),
            minuteStep = 5,
        )
    }
    if (isEveningEnabled != null) {
        AppGlass(
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape20dp,
        ) {
            AppSwitchRow(
                title = stringResource(Res.string.reminder_sheet_evening),
                isChecked = isEveningEnabled,
                onCheckedChange = onEveningChange,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                subtitle = eveningLine,
                icon = Res.drawable.ic_bell_ringing,
                hasDivider = false,
            )
        }
    }
    if (summary != null) {
        Text(
            text = summary,
            modifier = Modifier.padding(top = 12.dp),
            color = c.textMuted,
            style = BodySmall,
        )
    }
}

@Composable
private fun AppReminderSheetSample(isTimeWheelOpen: Boolean) {
    AppReminderSheetContent(
        title = "Nhắc ngày giỗ",
        daysBefore = 7,
        onDaysChange = {},
        minuteOfDay = 9 * 60,
        timeLabel = "9:00 sáng",
        onMinuteOfDayChange = {},
        summary = "Sẽ nhắc lúc 9:00 Thứ Tư 9/12 và 18:00 Thứ Ba 15/12.",
        onConfirm = {},
        isEveningEnabled = true,
        eveningLine = "Lúc 18:00, Thứ Ba 15/12",
        onEveningChange = {},
        isTimeWheelOpen = isTimeWheelOpen,
    )
}

@Preview(widthDp = 360, heightDp = 620)
@Composable
private fun AppReminderSheetPreview() {
    AppSheetPreviewBox { AppReminderSheetSample(isTimeWheelOpen = false) }
}

@Preview(widthDp = 360, heightDp = 860)
@Composable
private fun AppReminderSheetDarkPreview() {
    AppSheetPreviewBox(isDark = true) { AppReminderSheetSample(isTimeWheelOpen = true) }
}

@Preview(widthDp = 360, heightDp = 1200, fontScale = 2f)
@Composable
private fun AppReminderSheetLargeFontPreview() {
    AppSheetPreviewBox { AppReminderSheetSample(isTimeWheelOpen = false) }
}
