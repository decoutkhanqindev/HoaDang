package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheetHeader
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTimeWheel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.notificationsettings.NotificationSettingsViewModel.Companion.TIME_STEP_MINUTES
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_den
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_khung_gio
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_tu
import com.decoutkhanqindev.hoadang.feature.settings.resources.notification_settings_xong
import org.jetbrains.compose.resources.stringResource

@Composable
fun WindowRangeSheet(
    isVisible: Boolean,
    startMinuteOfDay: Int,
    endMinuteOfDay: Int,
    onStartChange: (Int) -> Unit,
    onEndChange: (Int) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppSheet(isVisible = isVisible, onDismissRequest = onDismiss) {
        AppSheetHeader(
            title = stringResource(Res.string.notification_settings_khung_gio),
            actionLabel = stringResource(Res.string.notification_settings_xong),
            onAction = onConfirm,
        )
        Row(
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WindowColumn(
                label = stringResource(Res.string.notification_settings_tu),
                minuteOfDay = startMinuteOfDay,
                onChange = onStartChange,
                modifier = Modifier.weight(1f),
            )
            WindowColumn(
                label = stringResource(Res.string.notification_settings_den),
                minuteOfDay = endMinuteOfDay,
                onChange = onEndChange,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun WindowColumn(
    label: String,
    minuteOfDay: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        BasicText(text = label, color = { c.textMuted }, style = LabelMediumSemiBold)
        AppTimeWheel(
            minuteOfDay = minuteOfDay,
            onMinuteOfDayChange = onChange,
            modifier = Modifier.padding(top = 8.dp),
            minuteStep = TIME_STEP_MINUTES,
        )
    }
}
