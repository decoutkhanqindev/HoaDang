package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.ReadingMedium

@Composable
fun AppMarkedText(
    text: AnnotatedString,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: () -> Color = LocalAppColors.current.let { colors -> { colors.textPrimary } },
    markText: Color = LocalAppColors.current.primaryDeep,
    markFill: () -> Color = LocalAppColors.current.let { colors -> { colors.surfaceTint } },
    markLine: () -> Color = LocalAppColors.current.let { colors -> { colors.primaryMain } },
) {
    val marks = remember(text) { text.getStringAnnotations(AppReaderPart.MARK, 0, text.length) }
    if (marks.isEmpty()) {
        BasicText(text = text, modifier = modifier, color = { color() }, style = style)
        return
    }
    val styled = remember(text, markText) {
        AnnotatedString.Builder(text).apply {
            marks.forEach { addStyle(SpanStyle(color = markText, fontWeight = FontWeight.Bold), it.start, it.end) }
        }.toAnnotatedString()
    }
    val spoken = remember(text) { spokenText(text, marks) }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }

    BasicText(
        text = styled,
        modifier = modifier
            .drawWithCache {
                val rects = layout?.let { markRects(it, marks, style.fontSize.toPx(), 2.dp.toPx()) }.orEmpty()
                val radius = CornerRadius(4.dp.toPx())
                val stroke = 1.5.dp.toPx()
                val dash = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.dp.toPx()))
                onDrawBehind {
                    val fill = markFill()
                    val line = markLine()
                    rects.forEach { rect ->
                        drawRoundRect(color = fill, topLeft = rect.topLeft, size = rect.size, cornerRadius = radius)
                        drawLine(
                            color = line,
                            start = Offset(rect.left, rect.bottom),
                            end = Offset(rect.right, rect.bottom),
                            strokeWidth = stroke,
                            pathEffect = dash,
                        )
                    }
                }
            }
            .then(if (spoken != null) Modifier.clearAndSetSemantics { this.text = AnnotatedString(spoken) } else Modifier),
        color = { color() },
        style = style,
        onTextLayout = { layout = it },
    )
}

private fun markRects(
    layout: TextLayoutResult,
    marks: List<AnnotatedString.Range<String>>,
    fontSize: Float,
    inset: Float,
): List<Rect> {
    val length = layout.layoutInput.text.length
    return marks.flatMap { mark ->
        val start = mark.start.coerceIn(0, length)
        val end = mark.end.coerceIn(0, length)
        if (end <= start) return@flatMap emptyList()
        (layout.getLineForOffset(start)..layout.getLineForOffset(end - 1)).mapNotNull { line ->
            val lineEnd = layout.getLineEnd(line, visibleEnd = true)
            val from = maxOf(start, layout.getLineStart(line))
            val to = minOf(end, lineEnd)
            if (to <= from) return@mapNotNull null
            val left = layout.getHorizontalPosition(from, usePrimaryDirection = true)
            val right = if (to >= lineEnd) layout.getLineRight(line) else layout.getHorizontalPosition(to, usePrimaryDirection = true)
            val baseline = layout.getLineBaseline(line)
            Rect(minOf(left, right) - inset, baseline - fontSize, maxOf(left, right) + inset, baseline + fontSize * 0.3f)
        }
    }
}

private fun spokenText(text: AnnotatedString, marks: List<AnnotatedString.Range<String>>): String? {
    if (marks.none { it.item.isNotEmpty() }) return null
    return buildString {
        var index = 0
        marks.sortedBy { it.start }.forEach { mark ->
            if (mark.start < index) return@forEach
            append(text.text, index, mark.start)
            append(mark.item.ifEmpty { text.text.substring(mark.start, mark.end) })
            index = mark.end
        }
        append(text.text, index, text.length)
    }
}

@Composable
private fun AppMarkedTextSample() {
    AppMarkedText(
        text = buildAnnotatedString {
            append("Tín chủ con là ")
            pushStringAnnotation(AppReaderPart.MARK, "")
            append("Nguyễn Văn An")
            pop()
            append(", ngụ tại ")
            pushStringAnnotation(AppReaderPart.MARK, "")
            append("phường Hoàn Kiếm, Hà Nội")
            pop()
            append(".")
        },
        style = ReadingMedium,
        modifier = Modifier.padding(16.dp),
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppMarkedTextPreview() {
    AppPreviewBox { AppMarkedTextSample() }
}
