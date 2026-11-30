package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_close
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_download_simple
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_share_network
import com.decoutkhanqindev.hoadang.core.designsystem.resources.share_sheet_save
import com.decoutkhanqindev.hoadang.core.designsystem.resources.share_sheet_share
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppShareSheet(
    isVisible: Boolean,
    title: String,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isBusy: Boolean = false,
    preview: @Composable () -> Unit,
) {
    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AppSheetHeader(
            title = title,
            actionLabel = stringResource(Res.string.action_close),
            onAction = onDismiss,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            preview()
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppPrimaryButton(
                text = stringResource(Res.string.share_sheet_share),
                onClick = onShare,
                modifier = Modifier.weight(1f),
                icon = Res.drawable.ic_share_network,
                isEnabled = !isBusy,
                isLoading = isBusy,
            )
            AppSecondaryButton(
                text = stringResource(Res.string.share_sheet_save),
                onClick = onSave,
                modifier = Modifier.weight(1f),
                icon = Res.drawable.ic_download_simple,
                isEnabled = !isBusy,
            )
        }
    }
}
