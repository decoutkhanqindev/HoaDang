package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BlackAlpha30
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown3C280AAlpha14
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown5C4A1EAlpha12
import com.decoutkhanqindev.hoadang.core.designsystem.theme.CreamECE3CB
import com.decoutkhanqindev.hoadang.core.designsystem.theme.CreamECE3CBAlpha10
import com.decoutkhanqindev.hoadang.core.designsystem.theme.CreamECE3CBAlpha16
import com.decoutkhanqindev.hoadang.core.designsystem.theme.CreamECE3CBAlpha68
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldC09423Alpha34
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldC09423Alpha40
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Ink1E2018Alpha98
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Ink2A2C22Alpha97
import com.decoutkhanqindev.hoadang.core.designsystem.theme.JadeA9C29A
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperF1E2C0Alpha97
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperFFFDF7Alpha97
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown7A6A52Alpha20
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Eyebrow
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.ReadingLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerTopShape22dp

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
    hasInnerFrame: Boolean = false,
    header: (@Composable () -> Unit)? = null,
) {
    val c = LocalAppColors.current
    val shape = RoundedCornerTopShape22dp
    val textColor by animateReaderColor(
        when (background) {
            AppReaderBackground.LIGHT -> c.textPrimary
            AppReaderBackground.IVORY -> c.readerText
            AppReaderBackground.DARK -> CreamECE3CB
        },
    )
    val subColor by animateReaderColor(
        when (background) {
            AppReaderBackground.LIGHT -> c.textMuted
            AppReaderBackground.IVORY -> c.readerSub
            AppReaderBackground.DARK -> CreamECE3CBAlpha68
        },
    )
    val trackColor by animateReaderColor(
        when (background) {
            AppReaderBackground.LIGHT -> c.readerTrack
            AppReaderBackground.IVORY -> Brown7A6A52Alpha20
            AppReaderBackground.DARK -> CreamECE3CBAlpha16
        },
    )
    val fillColor by animateReaderColor(
        when (background) {
            AppReaderBackground.LIGHT -> c.primaryMain
            AppReaderBackground.IVORY -> c.readerSub
            AppReaderBackground.DARK -> CreamECE3CBAlpha68
        },
    )
    val markText = when (background) {
        AppReaderBackground.LIGHT, AppReaderBackground.IVORY -> c.primaryDeep
        AppReaderBackground.DARK -> CreamECE3CB
    }
    val markFill by animateReaderColor(
        when (background) {
            AppReaderBackground.LIGHT -> c.surfaceTint
            AppReaderBackground.IVORY -> c.glassTintPrimaryTop
            AppReaderBackground.DARK -> CreamECE3CBAlpha10
        },
    )
    val markLine by animateReaderColor(
        when (background) {
            AppReaderBackground.LIGHT, AppReaderBackground.IVORY -> c.primaryMain
            AppReaderBackground.DARK -> JadeA9C29A
        },
    )
    val paperTop by animateReaderColor(
        when (background) {
            AppReaderBackground.LIGHT -> PaperFFFDF7Alpha97
            AppReaderBackground.IVORY -> PaperF1E2C0Alpha97
            AppReaderBackground.DARK -> Ink2A2C22Alpha97
        },
    )
    val paperBottom by animateReaderColor(
        when (background) {
            AppReaderBackground.LIGHT -> PaperFFFDF7Alpha97
            AppReaderBackground.IVORY -> PaperF1E2C0Alpha97
            AppReaderBackground.DARK -> Ink1E2018Alpha98
        },
    )
    val shadowColor by animateReaderColor(
        when (background) {
            AppReaderBackground.LIGHT -> Brown5C4A1EAlpha12
            AppReaderBackground.IVORY -> Brown3C280AAlpha14
            AppReaderBackground.DARK -> BlackAlpha30
        },
    )
    val paperBorder = if (background == AppReaderBackground.LIGHT) GoldC09423Alpha34 else GoldC09423Alpha40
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
    val navigationInsets = WindowInsets.navigationBars
    val listInsets = if (progress == null) navigationInsets else navigationInsets.only(WindowInsetsSides.Horizontal)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp)
            .dropShadow(shape) {
                radius = 28.dp.toPx()
                color = shadowColor
                offset = Offset(0f, 10.dp.toPx())
            }
            .drawWithCache {
                val outline = shape.createOutline(size, layoutDirection, this)
                val paper = Brush.verticalGradient(0f to paperTop, 1f to paperBottom)
                val inset = 7.5.dp.toPx()
                val frameOffset = Offset(inset, inset)
                val frameSize = Size(size.width - inset * 2, size.height + inset * 2)
                val frameRadius = CornerRadius(15.dp.toPx())
                val frameStroke = Stroke(1.dp.toPx())
                onDrawBehind {
                    drawOutline(outline, paper)
                    if (hasInnerFrame) {
                        clipRect { drawRoundRect(paperBorder, frameOffset, frameSize, frameRadius, frameStroke) }
                    }
                }
            }
            .border(1.dp, paperBorder, shape),
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            state = listState,
            contentPadding = listInsets
                .add(WindowInsets(left = 22.dp, top = 22.dp, right = 22.dp, bottom = if (progress == null) 56.dp else 8.dp))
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
                            textColor = { textColor },
                            subColor = { subColor },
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
                        color = { textColor },
                        markText = markText,
                        markFill = { markFill },
                        markLine = { markLine },
                    )
                }
            }
        }

        if (progress != null) {
            Row(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .fillMaxWidth()
                    .padding(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 18.dp),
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
                BasicText(text = progressLabel, color = { subColor }, style = LabelLarge)
            }
        }
    }
}

@Composable
fun animateReaderColor(target: Color): State<Color> = animateColorAsState(
    targetValue = target,
    animationSpec = motionSpec(
        level = LocalMotionLevel.current,
        full = tween(300, easing = AppMotion.Easing.Calm),
        reduced = tween(AppMotion.DurationMillis.Quick),
    ),
    label = "ReaderColor",
)

@Composable
private fun AppReaderPartTitle(
    eyebrow: String?,
    title: String?,
    eyebrowStyle: TextStyle,
    titleStyle: TextStyle,
    textColor: () -> Color,
    subColor: () -> Color,
) {
    Column(modifier = Modifier.padding(bottom = 14.dp)) {
        if (eyebrow != null) {
            BasicText(text = eyebrow, color = { subColor() }, style = eyebrowStyle)
        }
        if (title != null) {
            BasicText(
                text = title,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .semantics { heading() },
                color = { textColor() },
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

@Preview(widthDp = 360, heightDp = 640, fontScale = 2f)
@Composable
private fun AppReaderPageLargeFontPreview() {
    AppPreviewBox { AppReaderPageSample(AppReaderBackground.LIGHT) }
}
