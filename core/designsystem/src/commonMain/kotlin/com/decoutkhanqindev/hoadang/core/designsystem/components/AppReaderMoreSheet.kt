package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppSheetPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_pencil_simple
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_share_network
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_more_title
import com.decoutkhanqindev.hoadang.core.designsystem.resources.report_typo_title
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppReaderMoreSheet(
    isVisible: Boolean,
    shareLabel: String,
    onShare: () -> Unit,
    onReport: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AppReaderMoreSheetContent(shareLabel = shareLabel, onShare = onShare, onReport = onReport)
    }
}

@Composable
private fun AppReaderMoreSheetContent(
    shareLabel: String,
    onShare: () -> Unit,
    onReport: () -> Unit,
) {
    AppSheetHeader(title = stringResource(Res.string.reader_more_title))
    AppGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape20dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
            AppValueRow(
                title = shareLabel,
                onClick = onShare,
                icon = Res.drawable.ic_share_network,
            )
            AppValueRow(
                title = stringResource(Res.string.report_typo_title),
                onClick = onReport,
                icon = Res.drawable.ic_pencil_simple,
                hasDivider = false,
            )
        }
    }
}

@Composable
private fun AppReaderMoreSheetSample() {
    AppReaderMoreSheetContent(shareLabel = "Chia sẻ đoạn đang đọc", onShare = {}, onReport = {})
}

@Preview(widthDp = 360, heightDp = 300)
@Composable
private fun AppReaderMoreSheetPreview() {
    AppSheetPreviewBox { AppReaderMoreSheetSample() }
}

@Preview(widthDp = 360, heightDp = 300)
@Composable
private fun AppReaderMoreSheetDarkPreview() {
    AppSheetPreviewBox(isDark = true) { AppReaderMoreSheetSample() }
}

@Preview(widthDp = 360, heightDp = 500, fontScale = 2f)
@Composable
private fun AppReaderMoreSheetLargeFontPreview() {
    AppSheetPreviewBox { AppReaderMoreSheetSample() }
}
