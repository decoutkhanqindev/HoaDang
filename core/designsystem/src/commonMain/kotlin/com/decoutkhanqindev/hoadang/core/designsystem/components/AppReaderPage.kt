package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BlackAlpha35
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue163B78
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue1F4E9E
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue1F4E9EAlpha12
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue86AAEE
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue86AAEEAlpha14
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown3C280AAlpha12
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown7A6A52Alpha20
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Eyebrow
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Night0D1524Alpha90
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Night1A2740Alpha85
import com.decoutkhanqindev.hoadang.core.designsystem.theme.NightDDE5F2
import com.decoutkhanqindev.hoadang.core.designsystem.theme.NightDDE5F2Alpha14
import com.decoutkhanqindev.hoadang.core.designsystem.theme.NightDDE5F2Alpha16
import com.decoutkhanqindev.hoadang.core.designsystem.theme.NightDDE5F2Alpha78
import com.decoutkhanqindev.hoadang.core.designsystem.theme.ReadingLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerTopShape22dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha70

@Composable
fun AppReaderPage(
    parts: List<AppReaderPart>,
    fontStep: Int,
    lineSpacing: AppReaderLineSpacing,
    background: AppReaderBackground,
    progress: (() -> Float)?,
    progressLabel: String,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
) {
    val c = LocalAppColors.current
    val shape = RoundedCornerTopShape22dp
    val textColor = when (background) {
        AppReaderBackground.LIGHT -> c.textPrimary
        AppReaderBackground.IVORY -> c.readerText
        AppReaderBackground.DARK -> c.nightText
    }
    val subColor = when (background) {
        AppReaderBackground.LIGHT -> c.textMuted
        AppReaderBackground.IVORY -> c.readerSub
        AppReaderBackground.DARK -> NightDDE5F2Alpha78
    }
    val trackColor = when (background) {
        AppReaderBackground.LIGHT -> c.readerTrack
        AppReaderBackground.IVORY -> Brown7A6A52Alpha20
        AppReaderBackground.DARK -> NightDDE5F2Alpha16
    }
    val fillColor = if (background == AppReaderBackground.LIGHT) c.primaryMain else subColor
    val markText = when (background) {
        AppReaderBackground.LIGHT -> c.primaryDeep
        AppReaderBackground.IVORY -> Blue163B78
        AppReaderBackground.DARK -> NightDDE5F2
    }
    val markFill = when (background) {
        AppReaderBackground.LIGHT -> c.surfaceTint
        AppReaderBackground.IVORY -> Blue1F4E9EAlpha12
        AppReaderBackground.DARK -> Blue86AAEEAlpha14
    }
    val markLine = when (background) {
        AppReaderBackground.LIGHT -> c.primaryMain
        AppReaderBackground.IVORY -> Blue1F4E9E
        AppReaderBackground.DARK -> Blue86AAEE
    }
    val surface = when (background) {
        AppReaderBackground.LIGHT -> Modifier.appGlass(shape = shape, fill = c.glass80)
        AppReaderBackground.IVORY -> Modifier
            .dropShadow(shape, Shadow(radius = 28.dp, color = Brown3C280AAlpha12, offset = DpOffset(0.dp, 10.dp)))
            .background(c.readerPaper, shape)
            .border(1.dp, WhiteAlpha70, shape)
        AppReaderBackground.DARK -> Modifier
            .dropShadow(shape, Shadow(radius = 28.dp, color = BlackAlpha35, offset = DpOffset(0.dp, 10.dp)))
            .background(Brush.verticalGradient(0f to Night1A2740Alpha85, 1f to Night0D1524Alpha90), shape)
            .border(1.dp, NightDDE5F2Alpha14, shape)
    }
    val fontSize = when (fontStep.coerceIn(0, 4)) {
        0 -> 16
        1 -> 18
        2 -> 20
        3 -> 23
        else -> 26
    }
    val lineHeight = when (lineSpacing) {
        AppReaderLineSpacing.NORMAL -> fontSize * 1.5f
        AppReaderLineSpacing.WIDE -> fontSize * 1.8f
        AppReaderLineSpacing.EXTRA_WIDE -> fontSize * 2.1f
    }
    val paragraphStyle = ReadingLarge.copy(fontSize = fontSize.sp, lineHeight = lineHeight.sp)
    val eyebrowStyle = Eyebrow
    val titleStyle = HeadlineLarge

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp)
            .then(surface),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = WindowInsets.navigationBars
                .add(WindowInsets(left = 22.dp, top = 22.dp, right = 22.dp, bottom = 56.dp))
                .asPaddingValues(),
        ) {
            if (header != null) {
                item(key = "header", contentType = "header") { header() }
            }
            parts.forEach { part ->
                if (part.eyebrow != null || part.title != null) {
                    item(key = "${part.id}_title", contentType = "title") {
                        AppReaderPartTitle(
                            eyebrow = part.eyebrow,
                            title = part.title,
                            eyebrowStyle = eyebrowStyle,
                            titleStyle = titleStyle,
                            textColor = textColor,
                            subColor = subColor,
                        )
                    }
                }
                itemsIndexed(
                    items = part.paragraphs,
                    key = { index, _ -> "${part.id}_$index" },
                    contentType = { _, _ -> "paragraph" },
                ) { _, paragraph ->
                    AppMarkedText(
                        text = paragraph,
                        style = paragraphStyle,
                        modifier = Modifier.padding(bottom = 16.dp),
                        color = textColor,
                        markText = markText,
                        markFill = markFill,
                        markLine = markLine,
                    )
                }
            }
        }

        if (progress != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .drawBehind {
                            val radius = CornerRadius(size.height / 2)
                            drawRoundRect(color = trackColor, cornerRadius = radius)
                            drawRoundRect(
                                color = fillColor,
                                size = size.copy(width = size.width * progress().coerceIn(0f, 1f)),
                                cornerRadius = radius,
                            )
                        },
                )
                Text(text = progressLabel, color = subColor, style = LabelLarge)
            }
        }
    }
}

@Composable
private fun AppReaderPartTitle(
    eyebrow: String?,
    title: String?,
    eyebrowStyle: TextStyle,
    titleStyle: TextStyle,
    textColor: Color,
    subColor: Color,
) {
    Column(modifier = Modifier.padding(bottom = 14.dp)) {
        if (eyebrow != null) {
            Text(text = eyebrow, color = subColor, style = eyebrowStyle)
        }
        if (title != null) {
            Text(
                text = title,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .semantics { heading() },
                color = textColor,
                style = titleStyle,
            )
        }
    }
}

private fun sampleReaderParts(): List<AppReaderPart> = listOf(
    AppReaderPart(
        id = "part5",
        eyebrow = "PHẦN 5/7 · BÀI MẪU",
        title = "Phần mẫu 5",
        paragraphs = (1..3).map { AnnotatedString("Đoạn mẫu $it: chữ giữ chỗ để xem cỡ chữ, giãn dòng và màu nền của trang đọc.") } +
            buildAnnotatedString {
                append("Đoạn mẫu 4 có chỗ điền ")
                pushStringAnnotation(AppReaderPart.MARK, "")
                append("mùng 1 tháng 11 năm Bính Ngọ")
                pop()
                append(", chỗ thiếu ")
                pushStringAnnotation(AppReaderPart.MARK, "chưa có")
                append("…")
                pop()
                append(".")
            },
    ),
)

@Composable
private fun AppReaderPageSample(background: AppReaderBackground) {
    AppReaderPage(
        parts = sampleReaderParts(),
        fontStep = 2,
        lineSpacing = AppReaderLineSpacing.WIDE,
        background = background,
        progress = { 0.62f },
        progressLabel = "phần 5/7",
        listState = rememberLazyListState(),
        modifier = Modifier.height(560.dp),
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AppReaderPagePreview() {
    AppPreviewBox { AppReaderPageSample(AppReaderBackground.LIGHT) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AppReaderPageIvoryPreview() {
    AppPreviewBox { AppReaderPageSample(AppReaderBackground.IVORY) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AppReaderPageDarkPreview() {
    AppPreviewBox(isDark = true) { AppReaderPageSample(AppReaderBackground.DARK) }
}

@Preview(widthDp = 360, heightDp = 640, fontScale = 2f)
@Composable
private fun AppReaderPageLargeFontPreview() {
    AppPreviewBox { AppReaderPageSample(AppReaderBackground.LIGHT) }
}
