package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppSheetPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_done
import com.decoutkhanqindev.hoadang.core.designsystem.resources.sound_picker_hint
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

@Preview(widthDp = 360, heightDp = 900, fontScale = 2f)
@Composable
private fun AppSoundPickerSheetLargeFontPreview() {
    AppSheetPreviewBox { AppSoundPickerSheetSample() }
}
