package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bookmark_simple
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_resume_continue
import com.decoutkhanqindev.hoadang.core.designsystem.resources.reader_resume_from_start
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppReaderResumeCard(
    line: String,
    onReadFromStart: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape18dp,
        tint = AppGlassTint.PRIMARY,
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 14.dp, bottom = 15.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Spacer(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(22.dp)
                        .drawIcon(painterResource(Res.drawable.ic_bookmark_simple)) { c.primaryMain },
                )
                Text(
                    text = line,
                    modifier = Modifier.weight(1f),
                    color = c.textPrimary,
                    style = BodyMediumSemiBold,
                )
            }
            Row(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppTextButton(
                    text = stringResource(Res.string.reader_resume_from_start),
                    onClick = onReadFromStart,
                    color = c.textBody,
                )
                AppPrimaryButton(
                    text = stringResource(Res.string.reader_resume_continue),
                    onClick = onContinue,
                    modifier = Modifier.width(112.dp),
                    height = 40.dp,
                )
            }
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppReaderResumeCardPreview() {
    AppPreviewBox {
        AppReaderResumeCard(line = "Lần trước đọc tới phần 3: Phần mẫu 3", onReadFromStart = {}, onContinue = {})
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppReaderResumeCardLargeFontPreview() {
    AppPreviewBox {
        AppReaderResumeCard(line = "Lần trước đọc tới phần 3: Phần mẫu 3", onReadFromStart = {}, onContinue = {})
    }
}
