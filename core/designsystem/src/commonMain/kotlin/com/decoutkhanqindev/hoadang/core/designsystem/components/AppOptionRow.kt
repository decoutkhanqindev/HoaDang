package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.AppPressIndication
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_moon
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_sun
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.White
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha70
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: DrawableResource? = null,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .then(
                if (isSelected) {
                    Modifier.appGlassPick(RoundedCornerShape18dp, isTinted = true)
                } else {
                    Modifier.appGlass(RoundedCornerShape18dp)
                },
            )
            .selectable(
                selected = isSelected,
                interactionSource = null,
                indication = AppPressIndication,
                role = Role.RadioButton,
            ) {
                if (!isSelected) haptic(HapticToken.TOGGLE)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(
                painter = painterResource(leadingIcon),
                contentDescription = null,
                modifier = Modifier.size(26.dp),
                tint = if (isSelected) c.primaryMain else c.textMuted,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                color = if (isSelected) c.primaryDeep else c.textPrimary,
                style = BodyLargeBold,
            )
            if (subtitle != null) {
                Text(text = subtitle, color = c.textMuted, style = BodySmall)
            }
        }

        AppRadioDot(isSelected = isSelected)
    }
}

@Composable
private fun AppRadioDot(isSelected: Boolean) {
    val c = LocalAppColors.current

    if (isSelected) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .dropShadow(
                    shape = CircleShape,
                    shadow = Shadow(radius = 6.dp, color = c.primaryShadow, offset = DpOffset(0.dp, 2.dp)),
                )
                .background(Brush.verticalGradient(0f to c.primaryGradientTop, 1f to c.primaryGradientBottom), CircleShape)
                .border(1.dp, WhiteAlpha70, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(modifier = Modifier.size(8.dp).background(White, CircleShape))
        }
    } else {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(c.radioOffFill, CircleShape)
                .border(1.5.dp, c.radioOffBorder, CircleShape),
        )
    }
}

@Composable
private fun AppOptionRowSamples() {
    AppOptionRow(
        label = "Sáng",
        subtitle = "Nền xanh nhạt",
        leadingIcon = Res.drawable.ic_sun,
        isSelected = true,
        onClick = {},
    )
    AppOptionRow(label = "Tối", leadingIcon = Res.drawable.ic_moon, isSelected = false, onClick = {})
}

@Preview(widthDp = 360)
@Composable
private fun AppOptionRowPreview() {
    AppPreviewBox { AppOptionRowSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppOptionRowDarkPreview() {
    AppPreviewBox(isDark = true) { AppOptionRowSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppOptionRowLargeFontPreview() {
    AppPreviewBox { AppOptionRowSamples() }
}
