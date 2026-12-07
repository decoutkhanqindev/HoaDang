package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp

@Composable
fun AppChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .onClick(shape = RoundedCornerShape14dp) {
                if (!isSelected) haptic(HapticToken.TOGGLE)
                onClick()
            }
            .semantics {
                role = Role.RadioButton
                selected = isSelected
                if (contentDescription != null) this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        Box(
            modifier = Modifier
                .requiredHeightIn(min = 40.dp)
                .then(
                    if (isSelected) {
                        Modifier.appGlassPick(RoundedCornerShape14dp, isTinted = true)
                    } else {
                        Modifier.appGlass(RoundedCornerShape14dp, blurRadius = 10.dp)
                    },
                )
                .padding(horizontal = 15.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = if (isSelected) c.primaryDeep else c.textBody,
                maxLines = 1,
                style = if (isSelected) BodyMediumBold else BodyMediumMedium,
            )
        }
    }
}

@Composable
fun AppLinkChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .onClick(shape = RoundedCornerShape14dp, action = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button },
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        Box(
            modifier = Modifier
                .requiredHeightIn(min = 40.dp)
                .appGlass(RoundedCornerShape14dp, blurRadius = 10.dp)
                .padding(horizontal = 15.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = text, color = c.textBody, maxLines = 1, style = BodyMediumMedium)
        }
    }
}

@Composable
private fun AppChipSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppChip(text = "Trước 1 ngày", isSelected = true, onClick = {})
        AppChip(text = "Đúng ngày", isSelected = false, onClick = {})
        AppLinkChip(text = "Chú Đại Bi", onClick = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppChipPreview() {
    AppPreviewBox { AppChipSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppChipDarkPreview() {
    AppPreviewBox(isDark = true) { AppChipSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppChipLargeFontPreview() {
    AppPreviewBox { AppChipSamples() }
}
