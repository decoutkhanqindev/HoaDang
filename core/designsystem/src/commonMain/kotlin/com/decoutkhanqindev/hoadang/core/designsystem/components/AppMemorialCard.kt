package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.memorial_days_left
import com.decoutkhanqindev.hoadang.core.designsystem.resources.memorial_today
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelSmallBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number20
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Number26
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppMemorialCard(
    relationLabel: String,
    fullName: String,
    dateLine: String,
    kindLine: String,
    daysLeft: Int,
    photo: ImageBitmap?,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .onClick(action = onClick)
            .clearAndSetSemantics {
                role = Role.Button
                this.contentDescription = contentDescription
            }
            .appGlass(RoundedCornerShape18dp)
            .padding(start = 14.dp, top = 12.dp, end = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppPortraitFrame(size = 50.dp, photo = photo)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = relationLabel, color = c.textPrimary, style = TitleLarge)
            Text(text = fullName, color = c.textMuted, style = BodySmall)
            Text(
                text = dateLine,
                modifier = Modifier.padding(top = 2.dp),
                color = c.textBody,
                style = BodyMediumSemiBold,
            )
            Text(text = kindLine, color = c.textMuted, style = LabelLarge)
        }
        AppMemorialCountSeal(daysLeft = daysLeft)
    }
}

@Composable
private fun AppMemorialCountSeal(daysLeft: Int) {
    val c = LocalAppColors.current
    val isNear = daysLeft <= 30
    val color = if (isNear) c.accentRedDeep else c.primaryDeep

    AppSeal(
        size = 58.dp,
        tint = if (isNear) AppGlassTint.RED else AppGlassTint.PRIMARY,
    ) {
        if (daysLeft == 0) {
            Text(text = stringResource(Res.string.memorial_today), color = color, maxLines = 1, style = LabelLargeBold)
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = daysLeft.toString(),
                    color = color,
                    maxLines = 1,
                    style = if (daysLeft >= 100) Number20 else Number26,
                )
                Text(
                    text = stringResource(Res.string.memorial_days_left),
                    color = color,
                    maxLines = 1,
                    style = LabelSmallBold,
                )
            }
        }
    }
}

@Composable
private fun AppMemorialCardSamples() {
    AppMemorialCard(
        relationLabel = "Bà nội",
        fullName = "Nguyễn Thị Lan",
        dateLine = "8/11 âm · Thứ Tư 16/12",
        kindLine = "Giỗ thường · năm thứ 28",
        daysLeft = 8,
        photo = null,
        contentDescription = "Ngày giỗ Bà nội",
        onClick = {},
    )
    AppMemorialCard(
        relationLabel = "Ông ngoại",
        fullName = "Trần Văn Hải",
        dateLine = "25/3 âm · Thứ Bảy 1/5",
        kindLine = "Giỗ hết (đại tường)",
        daysLeft = 144,
        photo = null,
        contentDescription = "Ngày giỗ Ông ngoại",
        onClick = {},
    )
    AppMemorialCard(
        relationLabel = "Cha",
        fullName = "Lê Văn Minh",
        dateLine = "1/1 âm · Thứ Năm 29/1",
        kindLine = "Giỗ đầu (tiểu tường)",
        daysLeft = 0,
        photo = null,
        contentDescription = "Ngày giỗ Cha",
        onClick = {},
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppMemorialCardPreview() {
    AppPreviewBox { AppMemorialCardSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppMemorialCardDarkPreview() {
    AppPreviewBox(isDark = true) { AppMemorialCardSamples() }
}

@Preview(widthDp = 360, heightDp = 1000, fontScale = 2f)
@Composable
private fun AppMemorialCardLargeFontPreview() {
    AppPreviewBox { AppMemorialCardSamples() }
}
