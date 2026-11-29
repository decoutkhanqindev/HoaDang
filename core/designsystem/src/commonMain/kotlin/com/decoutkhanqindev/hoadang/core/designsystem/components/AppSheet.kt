package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineSmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape3dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerTopShape28dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Scrim0F141EAlpha35
import dev.chrisbanes.haze.blur.HazeBlurDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T : Any> AppSheet(
    value: T?,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    isDragEnabled: Boolean = true,
    scrimColor: Color = Scrim0F141EAlpha35,
    content: @Composable ColumnScope.(T) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var shown by remember { mutableStateOf(value) }
    val c = LocalAppColors.current
    val isBlurEnabled = HazeBlurDefaults.isBlurEnabledByDefault()

    LaunchedEffect(value) {
        if (value != null) {
            shown = value
        } else if (shown != null) {
            sheetState.hide()
            shown = null
        }
    }

    shown?.let { current ->
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            sheetState = sheetState,
            sheetGesturesEnabled = isDragEnabled,
            shape = RoundedCornerTopShape28dp,
            containerColor = if (isBlurEnabled) c.glass78 else c.glassOpaque,
            contentColor = c.textPrimary,
            scrimColor = scrimColor,
            tonalElevation = 0.dp,
            dragHandle = { AppSheetHandle() },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
            ) {
                content(current)
            }
        }
    }
}

@Composable
fun AppSheet(
    isVisible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    isDragEnabled: Boolean = true,
    scrimColor: Color = Scrim0F141EAlpha35,
    content: @Composable ColumnScope.() -> Unit,
) {
    AppSheet(
        value = if (isVisible) Unit else null,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        isDragEnabled = isDragEnabled,
        scrimColor = scrimColor,
    ) {
        content()
    }
}

@Composable
fun AppSheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    isActionEnabled: Boolean = true,
) {
    val c = LocalAppColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                color = c.textPrimary,
                style = HeadlineSmall,
            )

            if (subtitle != null) {
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 2.dp),
                    color = c.textMuted,
                    style = BodySmall,
                )
            }
        }

        if (actionLabel != null && onAction != null) {
            AppTextButton(
                text = actionLabel,
                onClick = onAction,
                isEnabled = isActionEnabled,
            )
        }
    }
}

@Composable
private fun AppSheetHandle() {
    val c = LocalAppColors.current

    Box(
        modifier = Modifier
            .padding(top = 10.dp, bottom = 12.dp)
            .size(width = 44.dp, height = 5.dp)
            .background(c.handle, RoundedCornerShape3dp),
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppSheetHeaderPreview() {
    AppPreviewBox {
        AppGlass(
            shape = RoundedCornerTopShape28dp,
            fill = LocalAppColors.current.glass78,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                AppSheetHandle()
                AppSheetHeader(
                    title = "Chọn ngày",
                    subtitle = "Chọn ngày âm lịch",
                    actionLabel = "Xong",
                    onAction = {},
                )
            }
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppSheetHeaderDarkPreview() {
    AppPreviewBox(isDark = true) {
        AppGlass(
            shape = RoundedCornerTopShape28dp,
            fill = LocalAppColors.current.glass78,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                AppSheetHandle()
                AppSheetHeader(
                    title = "Chọn ngày",
                    subtitle = "Chọn ngày âm lịch",
                )
            }
        }
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSheetHeaderLargeFontPreview() {
    AppPreviewBox {
        AppGlass(
            shape = RoundedCornerTopShape28dp,
            fill = LocalAppColors.current.glass78,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                AppSheetHandle()
                AppSheetHeader(
                    title = "Chọn ngày",
                )
            }
        }
    }
}
