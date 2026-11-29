package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppSheetPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.action_close
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_envelope_simple
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_export
import com.decoutkhanqindev.hoadang.core.designsystem.resources.quote_mark
import com.decoutkhanqindev.hoadang.core.designsystem.resources.report_typo_note_label
import com.decoutkhanqindev.hoadang.core.designsystem.resources.report_typo_note_placeholder
import com.decoutkhanqindev.hoadang.core.designsystem.resources.report_typo_send_email
import com.decoutkhanqindev.hoadang.core.designsystem.resources.report_typo_send_form
import com.decoutkhanqindev.hoadang.core.designsystem.resources.report_typo_title
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.ReadingSmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppReportTypoSheet(
    isVisible: Boolean,
    excerpt: String,
    sourceLine: String,
    note: String,
    onNoteChange: (String) -> Unit,
    codeLine: String,
    onSendEmail: () -> Unit,
    onSendForm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        AppReportTypoSheetContent(
            excerpt = excerpt,
            sourceLine = sourceLine,
            note = note,
            onNoteChange = onNoteChange,
            codeLine = codeLine,
            onSendEmail = onSendEmail,
            onSendForm = onSendForm,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun AppReportTypoSheetContent(
    excerpt: String,
    sourceLine: String,
    note: String,
    onNoteChange: (String) -> Unit,
    codeLine: String,
    onSendEmail: () -> Unit,
    onSendForm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = LocalAppColors.current

    AppSheetHeader(
        title = stringResource(Res.string.report_typo_title),
        actionLabel = stringResource(Res.string.action_close),
        onAction = onDismiss,
    )
    AppGlass(
        modifier = Modifier
            .padding(top = 6.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape16dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = stringResource(Res.string.quote_mark),
                modifier = Modifier
                    .height(22.dp)
                    .wrapContentHeight(align = Alignment.Top, unbounded = true)
                    .clearAndSetSemantics {},
                color = c.quoteMark,
                style = DisplayLarge,
            )
            Text(text = excerpt, color = c.textPrimary, style = ReadingSmall)
            Text(
                text = sourceLine,
                modifier = Modifier.padding(top = 6.dp),
                color = c.textMuted,
                style = LabelLargeSemiBold,
            )
        }
    }
    AppTextArea(
        label = stringResource(Res.string.report_typo_note_label),
        value = note,
        onValueChange = { if (it.length <= 500) onNoteChange(it) },
        modifier = Modifier.padding(top = 14.dp),
        placeholder = stringResource(Res.string.report_typo_note_placeholder),
        minHeight = 88.dp,
    )
    Text(
        text = codeLine,
        modifier = Modifier.padding(start = 2.dp, top = 10.dp, end = 2.dp, bottom = 14.dp),
        color = c.textMuted,
        style = LabelLarge,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AppPrimaryButton(
            text = stringResource(Res.string.report_typo_send_email),
            onClick = onSendEmail,
            modifier = Modifier.weight(1f),
            icon = Res.drawable.ic_envelope_simple,
        )
        AppSecondaryButton(
            text = stringResource(Res.string.report_typo_send_form),
            onClick = onSendForm,
            modifier = Modifier.weight(1f),
            icon = Res.drawable.ic_export,
        )
    }
}

@Composable
private fun AppReportTypoSheetSample() {
    AppReportTypoSheetContent(
        excerpt = "…đoạn mẫu 1: chữ giữ chỗ của đoạn đang đọc.",
        sourceLine = "Phần mẫu 5 · đoạn 1",
        note = "",
        onNoteChange = {},
        codeLine = "Gửi kèm mã bài KADD-05 và bản nội dung 1.0.3. Không cần tài khoản.",
        onSendEmail = {},
        onSendForm = {},
        onDismiss = {},
    )
}

@Preview(widthDp = 360, heightDp = 600)
@Composable
private fun AppReportTypoSheetPreview() {
    AppSheetPreviewBox { AppReportTypoSheetSample() }
}

@Preview(widthDp = 360, heightDp = 600)
@Composable
private fun AppReportTypoSheetDarkPreview() {
    AppSheetPreviewBox(isDark = true) { AppReportTypoSheetSample() }
}

@Preview(widthDp = 360, heightDp = 1100, fontScale = 2f)
@Composable
private fun AppReportTypoSheetLargeFontPreview() {
    AppSheetPreviewBox { AppReportTypoSheetSample() }
}
