package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox

@Composable
fun AppTextArea(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    hint: String? = null,
    error: String? = null,
    minHeight: Dp = 96.dp,
) {
    AppTextField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        hint = hint,
        error = error,
        singleLine = false,
        minHeight = minHeight,
    )
}

@Composable
private fun AppTextAreaSamples() {
    AppTextArea(label = "Ghi chú", value = "", onValueChange = {}, placeholder = "Điều muốn nhớ về người đã khuất")
}

@Preview(widthDp = 360)
@Composable
private fun AppTextAreaPreview() {
    AppPreviewBox { AppTextAreaSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppTextAreaDarkPreview() {
    AppPreviewBox(isDark = true) { AppTextAreaSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppTextAreaLargeFontPreview() {
    AppPreviewBox { AppTextAreaSamples() }
}
