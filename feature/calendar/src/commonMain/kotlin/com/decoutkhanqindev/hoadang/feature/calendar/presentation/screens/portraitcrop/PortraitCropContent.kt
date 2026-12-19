package com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.appGlass
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_arrow_clockwise
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_arrow_counter_clockwise
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_check
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.CreamF3EBD8
import com.decoutkhanqindev.hoadang.core.designsystem.theme.CreamF3EBD8Alpha75
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldF6DD79
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Ink1C1E16Alpha84
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape26dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Scrim080C16Alpha66
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.White
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha35
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.portraitcrop.CoverCrop
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.state.PortraitCropIntent
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.state.PortraitCropState
import com.decoutkhanqindev.hoadang.feature.calendar.resources.Res
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_cancel
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_done
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_hint
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_move_down
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_move_left
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_move_right
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_move_up
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_note
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_reset
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_rotate
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_title
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_use
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_zoom_in
import com.decoutkhanqindev.hoadang.feature.calendar.resources.portrait_crop_zoom_out
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun PortraitCropContent(
    state: PortraitCropState,
    onIntent: (PortraitCropIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val image = state.image
    var turns by rememberSaveable { mutableIntStateOf(0) }
    var scale by rememberSaveable { mutableFloatStateOf(1f) }
    var offsetX by rememberSaveable { mutableFloatStateOf(0f) }
    var offsetY by rememberSaveable { mutableFloatStateOf(0f) }
    val canConfirm = image != null && !state.isSaving

    fun update(newTurns: Int, newScale: Float, newX: Float, newY: Float) {
        val bitmap = image ?: return
        val crop = CoverCrop.of(bitmap.width.toFloat(), bitmap.height.toFloat(), 1f, newTurns, newScale, newX, newY)
        turns = crop.rotationQuarterTurns
        scale = crop.scale
        offsetX = crop.offsetX
        offsetY = crop.offsetY
    }

    fun confirm() {
        val bitmap = image ?: return
        onIntent(PortraitCropIntent.ConfirmCrop(CoverCrop.of(bitmap.width.toFloat(), bitmap.height.toFloat(), 1f, turns, scale, offsetX, offsetY)))
    }

    Box(modifier = modifier.fillMaxSize()) {
        AppPaperBackdrop(veil = Ink1C1E16Alpha84)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
            ) {
                AppTextButton(
                    text = stringResource(Res.string.portrait_crop_cancel),
                    onClick = { onIntent(PortraitCropIntent.NavigateBack) },
                    modifier = Modifier.align(Alignment.CenterStart),
                    color = CreamF3EBD8,
                )
                BasicText(
                    text = stringResource(Res.string.portrait_crop_title),
                    modifier = Modifier.align(Alignment.Center),
                    color = { CreamF3EBD8 },
                    style = TitleLarge,
                )
                AppTextButton(
                    text = stringResource(Res.string.portrait_crop_done),
                    onClick = ::confirm,
                    modifier = Modifier.align(Alignment.CenterEnd),
                    color = GoldF6DD79,
                    isEnabled = canConfirm,
                )
            }
            if (image != null) {
                CropArea(
                    image = image,
                    turns = { turns },
                    scale = { scale },
                    offsetX = { offsetX },
                    offsetY = { offsetY },
                    onTransform = { zoom, panX, panY -> update(turns, scale * zoom, offsetX + panX, offsetY + panY) },
                    modifier = Modifier
                        .padding(start = 20.dp, top = 20.dp, end = 20.dp)
                        .fillMaxWidth()
                        .aspectRatio(0.8f),
                )
            } else {
                Spacer(
                    modifier = Modifier
                        .padding(start = 20.dp, top = 20.dp, end = 20.dp)
                        .fillMaxWidth()
                        .aspectRatio(0.8f),
                )
            }
            BasicText(
                text = stringResource(Res.string.portrait_crop_hint),
                modifier = Modifier.padding(start = 24.dp, top = 20.dp, end = 24.dp),
                color = { CreamF3EBD8 },
                style = BodyMedium.merge(textAlign = TextAlign.Center),
            )
            Row(
                modifier = Modifier.padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(36.dp),
            ) {
                RoundButton(
                    icon = DesignRes.drawable.ic_arrow_counter_clockwise,
                    label = stringResource(Res.string.portrait_crop_rotate),
                    onClick = { update(turns + 3, scale, 0f, 0f) },
                )
                RoundButton(
                    icon = DesignRes.drawable.ic_arrow_clockwise,
                    label = stringResource(Res.string.portrait_crop_reset),
                    onClick = { update(0, 1f, 0f, 0f) },
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            AppPrimaryButton(
                text = stringResource(Res.string.portrait_crop_use),
                onClick = ::confirm,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                icon = DesignRes.drawable.ic_check,
                isEnabled = image != null,
                isLoading = state.isSaving,
            )
            BasicText(
                text = stringResource(Res.string.portrait_crop_note),
                modifier = Modifier.padding(start = 24.dp, top = 10.dp, end = 24.dp),
                color = { CreamF3EBD8Alpha75 },
                style = LabelLarge.merge(textAlign = TextAlign.Center),
            )
        }
    }
}

@Composable
private fun CropArea(
    image: ImageBitmap,
    turns: () -> Int,
    scale: () -> Float,
    offsetX: () -> Float,
    offsetY: () -> Float,
    onTransform: (zoom: Float, panX: Float, panY: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hint = stringResource(Res.string.portrait_crop_hint)
    val zoomIn = stringResource(Res.string.portrait_crop_zoom_in)
    val zoomOut = stringResource(Res.string.portrait_crop_zoom_out)
    val moveUp = stringResource(Res.string.portrait_crop_move_up)
    val moveDown = stringResource(Res.string.portrait_crop_move_down)
    val moveLeft = stringResource(Res.string.portrait_crop_move_left)
    val moveRight = stringResource(Res.string.portrait_crop_move_right)

    Box(
        modifier = modifier
            .clipToBounds()
            .semantics {
                contentDescription = hint
                customActions = listOf(
                    CustomAccessibilityAction(zoomIn) { onTransform(1.25f, 0f, 0f); true },
                    CustomAccessibilityAction(zoomOut) { onTransform(0.8f, 0f, 0f); true },
                    CustomAccessibilityAction(moveUp) { onTransform(1f, 0f, -0.1f); true },
                    CustomAccessibilityAction(moveDown) { onTransform(1f, 0f, 0.1f); true },
                    CustomAccessibilityAction(moveLeft) { onTransform(1f, -0.1f, 0f); true },
                    CustomAccessibilityAction(moveRight) { onTransform(1f, 0.1f, 0f); true },
                )
            }
            .pointerInput(image) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val frameWidth = size.width * CoverCrop.FRAME_IN_AREA
                    onTransform(zoom, pan.x / frameWidth, pan.y / (frameWidth * CoverCrop.FRAME_RATIO))
                }
            }
            .drawWithCache {
                val frameWidth = size.width * CoverCrop.FRAME_IN_AREA
                val frameHeight = frameWidth * CoverCrop.FRAME_RATIO
                val left = (size.width - frameWidth) / 2f
                val top = (size.height - frameHeight) / 2f
                val arch = Path().apply {
                    moveTo(left, top + frameWidth / 2f)
                    arcTo(Rect(left, top, left + frameWidth, top + frameWidth), 180f, 180f, false)
                    lineTo(left + frameWidth, top + frameHeight)
                    lineTo(left, top + frameHeight)
                    close()
                }
                val shade = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(Rect(0f, 0f, size.width, size.height))
                    addPath(arch)
                }
                val border = Stroke(width = 2.dp.toPx())
                val line = 1.dp.toPx()
                onDrawBehind {
                    val quarterTurns = turns()
                    val drawScale = CoverCrop.drawScale(image.width.toFloat(), image.height.toFloat(), frameWidth, quarterTurns, scale())
                    withTransform({
                        translate(size.width / 2f + offsetX() * frameWidth, size.height / 2f + offsetY() * frameHeight)
                        rotate(quarterTurns * 90f, pivot = Offset.Zero)
                        scale(drawScale, drawScale, pivot = Offset.Zero)
                    }) {
                        drawImage(image, dstOffset = IntOffset(-image.width / 2, -image.height / 2))
                    }
                    drawPath(shade, Scrim080C16Alpha66)
                    clipPath(arch) {
                        for (i in 1..2) {
                            val x = left + frameWidth * i / 3f
                            val y = top + frameHeight * i / 3f
                            drawLine(WhiteAlpha35, Offset(x, top), Offset(x, top + frameHeight), line)
                            drawLine(WhiteAlpha35, Offset(left, y), Offset(left + frameWidth, y), line)
                        }
                    }
                    drawPath(arch, White, style = border)
                }
            },
    )
}

@Composable
private fun RoundButton(
    icon: DrawableResource,
    label: String,
    onClick: () -> Unit,
) {
    val c = LocalAppColors.current

    Column(
        modifier = Modifier.onClick(action = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .appGlass(RoundedCornerShape26dp, fill = c.nightGlow, isBlurred = false),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                colorFilter = ColorFilter.tint(CreamF3EBD8),
            )
        }
        BasicText(
            text = label,
            modifier = Modifier.padding(top = 6.dp),
            color = { CreamF3EBD8 },
            style = LabelLargeSemiBold,
        )
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PortraitCropLoadingPreview() {
    Theme { PortraitCropContent(state = PortraitCropState(), onIntent = {}) }
}
