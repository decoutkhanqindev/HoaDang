package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppSheetPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.paper_backdrop
import com.decoutkhanqindev.hoadang.core.designsystem.resources.share_card_app_name
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldC09423Alpha40
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.theme.ReadingMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun AppShareCard(
    exportLayer: GraphicsLayer,
    modifier: Modifier = Modifier,
    contentWidth: Dp = 328.dp,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val c = LocalAppColors.current
    val backdropImage: ImageBitmap? = LocalPaperBackdrop.current?.image

    Box(
        modifier = modifier
            .width(268.dp)
            .aspectRatio(0.8f)
            .clip(RoundedCornerShape20dp)
            .drawWithContent {
                val scaleX = 1080f / size.width
                val scaleY = 1350f / size.height
                exportLayer.record(size = IntSize(1080, 1350)) {
                    scale(scaleX, scaleY, pivot = Offset.Zero) {
                        this@drawWithContent.drawContent()
                    }
                }
                drawContent()
            }
            .background(c.ground),
    ) {
        if (LocalInspectionMode.current) {
            Image(
                painter = painterResource(Res.drawable.paper_backdrop),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
            )
        } else if (backdropImage != null) {
            Image(
                bitmap = backdropImage,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, GoldC09423Alpha40, RoundedCornerShape20dp),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 14.dp, top = 14.dp, end = 14.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                AppShareCardScaledContent(contentWidth = contentWidth, content = content)
            }
            footer?.invoke()
            Row(
                modifier = Modifier.clearAndSetSemantics {},
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppLogo(size = 18.dp)
                BasicText(
                    text = stringResource(Res.string.share_card_app_name),
                    color = { c.textMuted },
                    style = LabelMediumSemiBold,
                )
            }
        }
    }
}

@Composable
private fun AppShareCardScaledContent(
    contentWidth: Dp,
    content: @Composable () -> Unit,
) {
    Layout(content = content) { measurables, constraints ->
        val width = contentWidth.roundToPx()
        val placeable = measurables.first().measure(Constraints(minWidth = width, maxWidth = width))
        val scale = min(
            1f,
            min(constraints.maxWidth / placeable.width.toFloat(), constraints.maxHeight / placeable.height.toFloat()),
        )
        layout((placeable.width * scale).roundToInt(), (placeable.height * scale).roundToInt()) {
            placeable.placeWithLayer(0, 0) {
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = scale
                scaleY = scale
            }
        }
    }
}

@Composable
private fun AppShareCardSample() {
    val c = LocalAppColors.current

    AppShareCard(exportLayer = rememberGraphicsLayer()) {
        BasicText(
            text = "Công cha như núi Thái Sơn,\nNghĩa mẹ như nước trong nguồn chảy ra.",
            modifier = Modifier.padding(24.dp),
            color = { c.textPrimary },
            style = ReadingMedium,
        )
    }
}

@Preview(widthDp = 360, heightDp = 420)
@Composable
private fun AppShareCardPreview() {
    AppSheetPreviewBox { AppShareCardSample() }
}
