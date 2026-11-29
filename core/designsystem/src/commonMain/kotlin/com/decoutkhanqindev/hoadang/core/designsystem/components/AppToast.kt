package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

data class AppToastData(
    override val message: String,
    override val actionLabel: String? = null,
) : SnackbarVisuals {
    override val withDismissAction: Boolean = false
    override val duration: SnackbarDuration = SnackbarDuration.Short
}

suspend fun SnackbarHostState.showAppToast(data: AppToastData): SnackbarResult {
    currentSnackbarData?.dismiss()
    return showSnackbar(data)
}

@Composable
fun AppToastHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier,
    ) { data ->
        AppToast(
            message = data.visuals.message,
            actionLabel = data.visuals.actionLabel,
            onAction = { data.performAction() },
        )
    }
}

@Composable
fun AppToast(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    val c = LocalAppColors.current

    Row(
        modifier = modifier
            .widthIn(max = 328.dp)
            .heightIn(min = 52.dp)
            .appGlass(
                shape = RoundedCornerShape18dp,
                fill = c.glass80,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            modifier = Modifier.weight(1f, fill = false),
            color = c.textPrimary,
            style = BodyMedium,
        )

        if (actionLabel != null) {
            AppTextButton(
                text = actionLabel,
                onClick = onAction,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppToastPreview() {
    AppPreviewBox {
        AppToast(message = "Đã lưu thay đổi")
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppToastDarkPreview() {
    AppPreviewBox(isDark = true) {
        AppToast(message = "Đã lưu thay đổi", actionLabel = "Hoàn tác", onAction = {})
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppToastLargeFontPreview() {
    AppPreviewBox {
        AppToast(message = "Đã lưu")
    }
}
