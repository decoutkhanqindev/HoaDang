package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineSmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerTopShape28dp
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_cancel
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppConfirmSheet(
    isVisible: Boolean,
    title: String,
    description: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = true,
    cancelLabel: String = stringResource(Res.string.action_cancel),
) {
    val c = LocalAppColors.current

    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            color = c.textPrimary,
            style = HeadlineSmall,
        )

        Text(
            text = description,
            modifier = Modifier.padding(top = 8.dp),
            color = c.textBody,
            style = BodyMedium,
        )

        if (isDestructive) {
            AppDangerButton(
                text = confirmLabel,
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
            )
        } else {
            AppPrimaryButton(
                text = confirmLabel,
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
            )
        }

        AppTextButton(
            text = cancelLabel,
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 4.dp),
            color = c.textMuted,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppConfirmSheetBodyPreview() {
    AppPreviewBox {
        AppGlass(
            shape = RoundedCornerTopShape28dp,
            fill = LocalAppColors.current.glass78,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text(
                    text = "Xoá ngày giỗ?",
                    modifier = Modifier.semantics { heading() },
                    color = LocalAppColors.current.textPrimary,
                    style = HeadlineSmall,
                )
                Text(
                    text = "Thao tác này không thể hoàn tác.",
                    modifier = Modifier.padding(top = 18.dp),
                    color = LocalAppColors.current.textBody,
                    style = BodyMedium,
                )
                AppDangerButton(
                    text = "Xoá",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                )
                AppTextButton(
                    text = "Huỷ",
                    onClick = {},
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp),
                    color = LocalAppColors.current.textMuted,
                )
            }
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppConfirmSheetBodyDarkPreview() {
    AppPreviewBox(isDark = true) {
        AppGlass(
            shape = RoundedCornerTopShape28dp,
            fill = LocalAppColors.current.glass78,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text(
                    text = "Xoá ngày giỗ?",
                    modifier = Modifier.semantics { heading() },
                    color = LocalAppColors.current.textPrimary,
                    style = HeadlineSmall,
                )
                Text(
                    text = "Thao tác này không thể hoàn tác.",
                    modifier = Modifier.padding(top = 18.dp),
                    color = LocalAppColors.current.textBody,
                    style = BodyMedium,
                )
                AppDangerButton(
                    text = "Xoá",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                )
                AppTextButton(
                    text = "Huỷ",
                    onClick = {},
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp),
                    color = LocalAppColors.current.textMuted,
                )
            }
        }
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppConfirmSheetBodyLargeFontPreview() {
    AppPreviewBox {
        AppGlass(
            shape = RoundedCornerTopShape28dp,
            fill = LocalAppColors.current.glass78,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text(
                    text = "Xác nhận?",
                    modifier = Modifier.semantics { heading() },
                    color = LocalAppColors.current.textPrimary,
                    style = HeadlineSmall,
                )
                AppPrimaryButton(
                    text = "Đồng ý",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                )
            }
        }
    }
}
