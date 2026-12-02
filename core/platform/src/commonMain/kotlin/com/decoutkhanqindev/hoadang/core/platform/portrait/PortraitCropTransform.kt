package com.decoutkhanqindev.hoadang.core.platform.portrait

import kotlin.math.max

data class PortraitCropTransform(
    val scale: Float,
    val rotationDegrees: Float,
    val centerX: Float,
    val centerY: Float,
    val outputWidth: Int,
    val outputHeight: Int,
)

fun portraitCropTransform(imageWidth: Int, imageHeight: Int, crop: CropSpec): PortraitCropTransform {
    val quarterTurns = crop.rotationQuarterTurns.mod(4)
    val isSideways = quarterTurns % 2 == 1
    val rotatedWidth = (if (isSideways) imageHeight else imageWidth).toFloat()
    val rotatedHeight = (if (isSideways) imageWidth else imageHeight).toFloat()
    val outputWidth = PortraitManager.PORTRAIT_WIDTH_PX.toFloat()
    val outputHeight = PortraitManager.PORTRAIT_HEIGHT_PX.toFloat()
    val scale = max(outputWidth / rotatedWidth, outputHeight / rotatedHeight) * max(1f, crop.scale)
    val maxOffsetX = (rotatedWidth * scale - outputWidth) / 2f / outputWidth
    val maxOffsetY = (rotatedHeight * scale - outputHeight) / 2f / outputHeight
    return PortraitCropTransform(
        scale = scale,
        rotationDegrees = quarterTurns * 90f,
        centerX = outputWidth / 2f + crop.offsetX.coerceIn(-maxOffsetX, maxOffsetX) * outputWidth,
        centerY = outputHeight / 2f + crop.offsetY.coerceIn(-maxOffsetY, maxOffsetY) * outputHeight,
        outputWidth = PortraitManager.PORTRAIT_WIDTH_PX,
        outputHeight = PortraitManager.PORTRAIT_HEIGHT_PX,
    )
}
