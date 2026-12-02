package com.decoutkhanqindev.hoadang.core.platform

import com.decoutkhanqindev.hoadang.core.platform.portrait.CropSpec
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitCropTransform
import com.decoutkhanqindev.hoadang.core.platform.portrait.portraitCropTransform
import kotlin.test.Test
import kotlin.test.assertEquals

class PortraitCropTransformTest {
    private fun crop(turns: Int = 0, scale: Float = 1f, offsetX: Float = 0f, offsetY: Float = 0f) =
        CropSpec(rotationQuarterTurns = turns, scale = scale, offsetX = offsetX, offsetY = offsetY)

    @Test
    fun `a landscape photo covers the arch frame from its center`() {
        assertEquals(
            PortraitCropTransform(scale = 1.2f, rotationDegrees = 0f, centerX = 480f, centerY = 600f, outputWidth = 960, outputHeight = 1200),
            portraitCropTransform(2000, 1000, crop()),
        )
    }

    @Test
    fun `a quarter turn swaps the sides before covering the frame`() {
        val transform = portraitCropTransform(2000, 1000, crop(turns = 1))

        assertEquals(0.96f, transform.scale)
        assertEquals(90f, transform.rotationDegrees)
    }

    @Test
    fun `negative turns wrap and zoom multiplies the cover scale`() {
        val transform = portraitCropTransform(2000, 1000, crop(turns = -1, scale = 2f))

        assertEquals(270f, transform.rotationDegrees)
        assertEquals(1.92f, transform.scale)
    }

    @Test
    fun `offsets stay inside the photo so the frame never shows a gap`() {
        val transform = portraitCropTransform(2000, 1000, crop(offsetX = 2f, offsetY = -1f))

        assertEquals(1200f, transform.centerX)
        assertEquals(600f, transform.centerY)
    }

    @Test
    fun `zooming out below the cover size is not allowed`() {
        assertEquals(1.2f, portraitCropTransform(2000, 1000, crop(scale = 0.5f)).scale)
    }
}
