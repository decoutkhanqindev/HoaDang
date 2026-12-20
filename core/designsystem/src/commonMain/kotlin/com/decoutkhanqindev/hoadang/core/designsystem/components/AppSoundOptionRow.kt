package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.touchOutset
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_play
import com.decoutkhanqindev.hoadang.core.designsystem.resources.sound_picker_preview
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppSoundOptionRow(
    option: AppSoundOption,
    isSelected: Boolean,
    hasDivider: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val previewLabel = stringResource(Res.string.sound_picker_preview, option.name)

    AppRadioRow(
        label = option.name,
        isSelected = isSelected,
        onClick = onSelect,
        modifier = modifier,
        subtitle = option.description,
        hasDivider = hasDivider,
        minHeight = 59.dp,
    ) {
        Box(
            modifier = Modifier
                .touchOutset(horizontal = 2.dp)
                .size(48.dp)
                .onClick(shape = CircleShape, action = onPreview)
                .semantics {
                    role = Role.Button
                    contentDescription = previewLabel
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .appGlass(CircleShape, blurRadius = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_play),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = c.primaryMain,
                )
            }
        }
    }
}

@Composable
private fun AppSoundOptionRowSamples() {
    AppSoundOptionRow(
        option = AppSoundOption(id = "family", name = "Chuông gia đình", description = "Ấm, ngân vừa"),
        isSelected = true,
        hasDivider = true,
        onSelect = {},
        onPreview = {},
    )
    AppSoundOptionRow(
        option = AppSoundOption(id = "khanh", name = "Khánh", description = null),
        isSelected = false,
        hasDivider = false,
        onSelect = {},
        onPreview = {},
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppSoundOptionRowPreview() {
    AppPreviewBox { AppSoundOptionRowSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSoundOptionRowLargeFontPreview() {
    AppPreviewBox { AppSoundOptionRowSamples() }
}
