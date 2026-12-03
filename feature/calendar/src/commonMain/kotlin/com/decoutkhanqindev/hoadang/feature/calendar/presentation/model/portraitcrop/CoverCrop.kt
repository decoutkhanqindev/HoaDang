package com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.portraitcrop

import com.decoutkhanqindev.hoadang.core.platform.portrait.CropSpec
import kotlin.math.max

object CoverCrop {
    const val MIN_SCALE = 1f
    const val MAX_SCALE = 4f
    const val FRAME_RATIO = 1.25f
    const val FRAME_IN_AREA = 0.7125f

    fun of(
        imageWidth: Float,
        imageHeight: Float,
        frameWidth: Float,
        rotationQuarterTurns: Int,
        scale: Float,
        offsetX: Float,
        offsetY: Float,
    ): CropSpec {
        val turns = rotationQuarterTurns.mod(4)
        val clampedScale = scale.coerceIn(MIN_SCALE, MAX_SCALE)
        val drawScale = drawScale(imageWidth, imageHeight, frameWidth, turns, clampedScale)
        val frameHeight = frameWidth * FRAME_RATIO
        val isSideways = turns % 2 == 1
        val rotatedWidth = if (isSideways) imageHeight else imageWidth
        val rotatedHeight = if (isSideways) imageWidth else imageHeight
        val maxX = ((rotatedWidth * drawScale - frameWidth) / 2f / frameWidth).coerceAtLeast(0f)
        val maxY = ((rotatedHeight * drawScale - frameHeight) / 2f / frameHeight).coerceAtLeast(0f)
        return CropSpec(
            rotationQuarterTurns = turns,
            scale = clampedScale,
            offsetX = offsetX.coerceIn(-maxX, maxX),
            offsetY = offsetY.coerceIn(-maxY, maxY),
        )
    }

    fun drawScale(imageWidth: Float, imageHeight: Float, frameWidth: Float, rotationQuarterTurns: Int, scale: Float): Float {
        val isSideways = rotationQuarterTurns.mod(4) % 2 == 1
        val rotatedWidth = if (isSideways) imageHeight else imageWidth
        val rotatedHeight = if (isSideways) imageWidth else imageHeight
        return max(frameWidth / rotatedWidth, frameWidth * FRAME_RATIO / rotatedHeight) * scale
    }
}
