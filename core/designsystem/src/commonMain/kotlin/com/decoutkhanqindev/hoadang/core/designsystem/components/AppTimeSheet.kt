package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppSheetPreviewBox

@Composable
fun AppTimeSheet(
    isVisible: Boolean,
    title: String,
    actionLabel: String,
    minuteOfDay: Int,
    onChange: (Int) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    minuteStep: Int = 1,
) {
    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AppTimeSheetContent(
            title = title,
            actionLabel = actionLabel,
            minuteOfDay = minuteOfDay,
            onChange = onChange,
            onConfirm = onConfirm,
            minuteStep = minuteStep,
        )
    }
}

@Composable
private fun AppTimeSheetContent(
    title: String,
    actionLabel: String,
    minuteOfDay: Int,
    onChange: (Int) -> Unit,
    onConfirm: () -> Unit,
    minuteStep: Int,
) {
    AppSheetHeader(title = title, actionLabel = actionLabel, onAction = onConfirm)
    AppTimeWheel(
        minuteOfDay = minuteOfDay,
        onMinuteOfDayChange = onChange,
        modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
        minuteStep = minuteStep,
    )
}

@Composable
private fun AppTimeSheetSample() {
    AppTimeSheetContent(
        title = "Giờ nhắc hôm trước",
        actionLabel = "Xong",
        minuteOfDay = 18 * 60,
        onChange = {},
        onConfirm = {},
        minuteStep = 5,
    )
}

@Preview(widthDp = 360, heightDp = 420)
@Composable
private fun AppTimeSheetPreview() {
    AppSheetPreviewBox { AppTimeSheetSample() }
}

@Preview(widthDp = 360, heightDp = 420)
@Composable
private fun AppTimeSheetDarkPreview() {
    AppSheetPreviewBox(isDark = true) { AppTimeSheetSample() }
}

@Preview(widthDp = 360, heightDp = 620, fontScale = 2f)
@Composable
private fun AppTimeSheetLargeFontPreview() {
    AppSheetPreviewBox { AppTimeSheetSample() }
}
