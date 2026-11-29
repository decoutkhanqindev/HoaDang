package com.decoutkhanqindev.hoadang.core.designsystem.components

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.HapticToken
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.AppPressIndication
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppSheetPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_done
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_play
import com.decoutkhanqindev.hoadang.core.designsystem.resources.sound_picker_hint
import com.decoutkhanqindev.hoadang.core.designsystem.resources.sound_picker_preview
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalHaptic
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppSoundPickerSheet(
    isVisible: Boolean,
    title: String,
    options: List<AppSoundOption>,
    selectedId: String,
    onSelect: (String) -> Unit,
    onPreview: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AppSoundPickerSheetContent(
            title = title,
            options = options,
            selectedId = selectedId,
            onSelect = onSelect,
            onPreview = onPreview,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun AppSoundPickerSheetContent(
    title: String,
    options: List<AppSoundOption>,
    selectedId: String,
    onSelect: (String) -> Unit,
    onPreview: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AppSheetHeader(
        title = title,
        subtitle = stringResource(Res.string.sound_picker_hint),
        actionLabel = stringResource(Res.string.action_done),
        onAction = onDismiss,
    )
    Column(modifier = Modifier.padding(top = 6.dp)) {
        options.forEachIndexed { index, option ->
            AppSoundOptionRow(
                option = option,
                isSelected = option.id == selectedId,
                hasDivider = index < options.lastIndex,
                onSelect = { onSelect(option.id) },
                onPreview = { onPreview(option.id) },
            )
        }
    }
}

@Composable
private fun AppSoundOptionRow(
    option: AppSoundOption,
    isSelected: Boolean,
    hasDivider: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit,
) {
    val c = LocalAppColors.current
    val haptic = LocalHaptic.current
    val previewLabel = stringResource(Res.string.sound_picker_preview, option.name)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .bottomDivider(hasDivider),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .selectable(
                    selected = isSelected,
                    interactionSource = null,
                    indication = AppPressIndication,
                    role = Role.RadioButton,
                ) {
                    if (!isSelected) haptic(HapticToken.TOGGLE)
                    onSelect()
                }
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppRadio(isSelected = isSelected)
            Column {
                Text(
                    text = option.name,
                    color = if (isSelected) c.primaryDeep else c.textPrimary,
                    style = if (isSelected) BodyLargeBold else BodyLargeSemiBold,
                )
                if (option.description != null) {
                    Text(text = option.description, color = c.textMuted, style = LabelLarge)
                }
            }
        }
        Box(
            modifier = Modifier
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
private fun AppSoundPickerSheetSample() {
    AppSoundPickerSheetContent(
        title = "Tiếng chuông bắt đầu",
        options = listOf(
            AppSoundOption(id = "family", name = "Chuông gia đình", description = "Ấm, ngân vừa"),
            AppSoundOption(id = "temple", name = "Chuông chùa", description = "Trầm, ngân dài"),
            AppSoundOption(id = "small", name = "Chuông nhỏ", description = "Trong, ngắn"),
            AppSoundOption(id = "khanh", name = "Khánh", description = "Vang cao"),
            AppSoundOption(id = "mo", name = "Mõ gỗ", description = null),
        ),
        selectedId = "family",
        onSelect = {},
        onPreview = {},
        onDismiss = {},
    )
}

@Preview(widthDp = 360, heightDp = 520)
@Composable
private fun AppSoundPickerSheetPreview() {
    AppSheetPreviewBox { AppSoundPickerSheetSample() }
}

@Preview(widthDp = 360, heightDp = 520)
@Composable
private fun AppSoundPickerSheetDarkPreview() {
    AppSheetPreviewBox(isDark = true) { AppSoundPickerSheetSample() }
}

@Preview(widthDp = 360, heightDp = 900, fontScale = 2f)
@Composable
private fun AppSoundPickerSheetLargeFontPreview() {
    AppSheetPreviewBox { AppSoundPickerSheetSample() }
}
