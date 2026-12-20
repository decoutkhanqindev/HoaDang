package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.AppPressIndication
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic

@Composable
fun AppRadioRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    hasDivider: Boolean = true,
    minHeight: Dp = 55.dp,
    labelStyle: TextStyle = BodyLargeSemiBold,
    selectedLabelStyle: TextStyle = BodyLargeBold,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .bottomDivider(hasDivider),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .selectable(
                    selected = isSelected,
                    interactionSource = null,
                    indication = AppPressIndication,
                    role = Role.RadioButton,
                ) {
                    if (!isSelected) haptic(HapticToken.TOGGLE)
                    onClick()
                }
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppRadio(isSelected = isSelected)
            Column {
                Text(
                    text = label,
                    color = if (isSelected) c.primaryDeep else c.textPrimary,
                    style = if (isSelected) selectedLabelStyle else labelStyle,
                )
                if (subtitle != null) {
                    Text(text = subtitle, color = c.textMuted, style = LabelLarge)
                }
            }
        }

        trailing()
    }
}

@Composable
private fun AppRadioRowSamples() {
    AppRadioRow(label = "Tự nhập câu niệm", subtitle = "Câu của riêng bạn", isSelected = true, onClick = {})
    AppRadioRow(label = "Không hiện câu niệm", isSelected = false, onClick = {}, hasDivider = false)
}

@Preview(widthDp = 360)
@Composable
private fun AppRadioRowPreview() {
    AppPreviewBox { AppRadioRowSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppRadioRowLargeFontPreview() {
    AppPreviewBox { AppRadioRowSamples() }
}
