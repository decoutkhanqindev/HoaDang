package com.decoutkhanqindev.hoadang.feature.calendar

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.portraitcrop.CoverCrop
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CoverCropTest {
    private val frameWidth = 228f
    private val frameHeight = frameWidth * CoverCrop.FRAME_RATIO

    private fun coversFrame(imageWidth: Float, imageHeight: Float, turns: Int, scale: Float, offsetX: Float, offsetY: Float) {
        val crop = CoverCrop.of(imageWidth, imageHeight, frameWidth, turns, scale, offsetX, offsetY)
        val drawScale = CoverCrop.drawScale(imageWidth, imageHeight, frameWidth, crop.rotationQuarterTurns, crop.scale)
        val isSideways = crop.rotationQuarterTurns % 2 == 1
        val drawnWidth = (if (isSideways) imageHeight else imageWidth) * drawScale
        val drawnHeight = (if (isSideways) imageWidth else imageHeight) * drawScale
        val centerX = crop.offsetX * frameWidth
        val centerY = crop.offsetY * frameHeight

        assertTrue(drawnWidth >= frameWidth - 0.01f && drawnHeight >= frameHeight - 0.01f)
        assertTrue(centerX - drawnWidth / 2 <= -frameWidth / 2 + 0.01f && centerX + drawnWidth / 2 >= frameWidth / 2 - 0.01f)
        assertTrue(centerY - drawnHeight / 2 <= -frameHeight / 2 + 0.01f && centerY + drawnHeight / 2 >= frameHeight / 2 - 0.01f)
    }

    @Test
    fun `F04-12 portrait and landscape images cover the frame at every turn and scale and offset`() {
        listOf(3000f to 4000f, 4000f to 3000f).forEach { (width, height) ->
            (0..3).forEach { turns ->
                listOf(0.5f, 1f, 5f).forEach { scale ->
                    listOf(-9f to 9f, 0f to 0f, 9f to -9f).forEach { (x, y) -> coversFrame(width, height, turns, scale, x, y) }
                }
            }
        }
    }

    @Test
    fun `F04-12 the scale stays between 1 and 4`() {
        assertEquals(1f, CoverCrop.of(3000f, 4000f, frameWidth, 0, 0.5f, 0f, 0f).scale)
        assertEquals(4f, CoverCrop.of(3000f, 4000f, frameWidth, 0, 5f, 0f, 0f).scale)
    }

    @Test
    fun `turns wrap around and an offset inside the slack is kept`() {
        val crop = CoverCrop.of(4000f, 3000f, frameWidth, -1, 2f, 0.1f, 0f)

        assertEquals(3, crop.rotationQuarterTurns)
        assertEquals(0.1f, crop.offsetX)
    }
}
