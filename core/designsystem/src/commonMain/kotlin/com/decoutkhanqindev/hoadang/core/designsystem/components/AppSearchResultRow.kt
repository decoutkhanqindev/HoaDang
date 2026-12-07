package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_scroll
import com.decoutkhanqindev.hoadang.core.designsystem.theme.AppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppSearchResultRow(
    title: AnnotatedString,
    subtitle: String,
    icon: Painter,
    caret: Painter,
    colors: AppColors,
    hasDivider: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .drawBehind {
                if (hasDivider) {
                    val y = size.height - 0.5.dp.toPx()
                    drawLine(colors.divider, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                }
            }
            .onClick(action = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button },
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(modifier = Modifier.size(24.dp).drawIcon(icon) { colors.primaryMain })
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            BasicText(text = title, color = { colors.textPrimary }, style = BodyLargeSemiBold)
            if (subtitle.isNotEmpty()) BasicText(text = subtitle, color = { colors.textMuted }, style = BodySmall)
        }
        Spacer(modifier = Modifier.size(20.dp).drawIcon(caret) { colors.textFaint })
    }
}

fun searchMatchStyle(colors: AppColors) = SpanStyle(color = colors.primaryDeep, fontWeight = FontWeight.Bold, background = colors.surfaceTint)

fun highlightMatches(text: String, ranges: List<IntRange>, style: SpanStyle): AnnotatedString = buildAnnotatedString {
    append(text)
    ranges.forEach { range ->
        val end = (range.last + 1).coerceAtMost(text.length)
        if (range.first in 0 until end) addStyle(style, range.first, end)
    }
}

@Composable
private fun AppSearchResultRowSamples() {
    val c = LocalAppColors.current
    val icon = painterResource(Res.drawable.ic_hd_scroll)
    val caret = painterResource(Res.drawable.ic_caret_right)
    AppGlass(shape = RoundedCornerShape20dp) {
        Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp)) {
            AppSearchResultRow(
                title = highlightMatches("Chú Đại Bi", listOf(0..9), searchMatchStyle(c)),
                subtitle = "Chú · 8 phút",
                icon = icon,
                caret = caret,
                colors = c,
                hasDivider = true,
                onClick = {},
            )
            AppSearchResultRow(
                title = highlightMatches("Văn khấn Thần Tài ngày rằm", listOf(0..8, 23..25), searchMatchStyle(c)),
                subtitle = "Thần linh trong nhà",
                icon = icon,
                caret = caret,
                colors = c,
                hasDivider = false,
                onClick = {},
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppSearchResultRowPreview() {
    AppPreviewBox { AppSearchResultRowSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppSearchResultRowDarkPreview() {
    AppPreviewBox(isDark = true) { AppSearchResultRowSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSearchResultRowLargeFontPreview() {
    AppPreviewBox { AppSearchResultRowSamples() }
}
