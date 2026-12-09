package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.AppPressIndication
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_check
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape9dp
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppCheckRow(
    text: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    hasDivider: Boolean = true,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .bottomDivider(hasDivider)
            .toggleable(
                value = isChecked,
                interactionSource = null,
                indication = AppPressIndication,
                role = Role.Checkbox,
            ) { isOn ->
                haptic(HapticToken.TOGGLE)
                onCheckedChange(isOn)
            },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(28.dp)) {
            if (!isChecked) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .appGlass(RoundedCornerShape9dp, blurRadius = 6.dp, hasShadow = false)
                        .border(1.5.dp, c.radioOffBorder, RoundedCornerShape9dp),
                )
            }
            AppSeal(
                size = 28.dp,
                modifier = Modifier.graphicsLayer { alpha = if (isChecked) 1f else 0f },
                isStamped = isChecked,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = c.accentRedDeep,
                )
            }
        }

        Column(modifier = Modifier.weight(1f).padding(vertical = 6.dp)) {
            Text(
                text = text,
                color = if (isChecked) c.textMuted else c.textPrimary,
                textDecoration = if (isChecked) TextDecoration.LineThrough else null,
                style = BodyLargeMedium,
            )
            if (subtitle != null) {
                Text(text = subtitle, color = c.textMuted, style = BodySmall)
            }
        }
        trailing()
    }
}

@Composable
private fun AppCheckRowSamples() {
    AppGlass(shape = RoundedCornerShape20dp) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
            AppCheckRow(text = "Hoa tươi", isChecked = true, onCheckedChange = {})
            AppCheckRow(text = "Trái cây", subtitle = "Năm loại", isChecked = false, onCheckedChange = {})
            AppCheckRow(text = "Hương", isChecked = false, onCheckedChange = {}, hasDivider = false)
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppCheckRowPreview() {
    AppPreviewBox { AppCheckRowSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppCheckRowDarkPreview() {
    AppPreviewBox(isDark = true) { AppCheckRowSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppCheckRowLargeFontPreview() {
    AppPreviewBox { AppCheckRowSamples() }
}
