package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

@Composable
fun AppInputSheet(
    isVisible: Boolean,
    title: String,
    actionLabel: String,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    placeholder: String? = null,
    hint: String? = null,
) {
    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AppSheetHeader(
            title = title,
            subtitle = subtitle,
            actionLabel = actionLabel,
            onAction = onConfirm,
            isActionEnabled = value.isNotBlank(),
        )
        AppTextField(
            label = label,
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp),
            placeholder = placeholder,
            hint = hint,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        )
    }
}
