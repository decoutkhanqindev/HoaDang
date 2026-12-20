package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.dimmed
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.AppPressIndication
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_vibrate
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun AppSwitchRow(
    title: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: DrawableResource? = null,
    colorIcon: DrawableResource? = null,
    isEnabled: Boolean = true,
    hasDivider: Boolean = true,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current

    AppRow(
        title = title,
        modifier = modifier
            .toggleable(
                value = isChecked,
                interactionSource = null,
                indication = AppPressIndication,
                enabled = isEnabled,
                role = Role.Switch,
            ) { isOn ->
                haptic(HapticToken.TOGGLE)
                onCheckedChange(isOn)
            },
        subtitle = subtitle,
        icon = icon,
        colorIcon = colorIcon,
        titleColor = if (isEnabled) c.textPrimary else c.textMuted,
        hasDivider = hasDivider,
    ) {
        AppSwitch(isChecked = isChecked, modifier = Modifier.dimmed(!isEnabled, alpha = 0.45f))
    }
}

@Composable
private fun AppSwitchRowSamples() {
    AppGlass(shape = RoundedCornerShape20dp) {
        Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp)) {
            AppSwitchRow(
                title = "Rung khi chạm",
                subtitle = "Rung nhẹ khi bấm nút",
                icon = Res.drawable.ic_vibrate,
                isChecked = true,
                onCheckedChange = {},
            )
            AppSwitchRow(title = "Nhắc chiều hôm trước", isChecked = false, onCheckedChange = {})
            AppSwitchRow(
                title = "Âm báo",
                isChecked = true,
                onCheckedChange = {},
                isEnabled = false,
                hasDivider = false,
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppSwitchRowPreview() {
    AppPreviewBox { AppSwitchRowSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSwitchRowLargeFontPreview() {
    AppPreviewBox { AppSwitchRowSamples() }
}
