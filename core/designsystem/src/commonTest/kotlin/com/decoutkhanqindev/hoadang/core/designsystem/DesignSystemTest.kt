package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.tween
import com.decoutkhanqindev.hoadang.core.designsystem.motion.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue1F4E9E
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue1F4E9EAlpha55
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DarkAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Ground0E1522
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GroundE8ECF2
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LightAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RedC62828Alpha92
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DesignSystemTest {
    private val full: AnimationSpec<Float> = tween(durationMillis = 300)
    private val reduced: AnimationSpec<Float> = tween(durationMillis = 150)

    @Test
    fun `LightAppColors ground equals README value`() {
        assertEquals(GroundE8ECF2, LightAppColors.ground)
    }

    @Test
    fun `DarkAppColors ground equals README value`() {
        assertEquals(Ground0E1522, DarkAppColors.ground)
    }

    @Test
    fun `LightAppColors primaryMain equals spec value`() {
        assertEquals(Blue1F4E9E, LightAppColors.primaryMain)
    }

    @Test
    fun `lotus colors use 92 percent in light and 55 percent in dark`() {
        assertEquals(RedC62828Alpha92, LightAppColors.lotusRed)
        assertEquals(Blue1F4E9EAlpha55, DarkAppColors.lotusBlue)
    }

    @Test
    fun `motionSpec with MINIMAL returns a snap spec`() {
        assertIs<SnapSpec<Float>>(motionSpec(MotionLevel.MINIMAL, full, reduced))
    }

    @Test
    fun `motionSpec with FULL returns full spec`() {
        assertEquals(full, motionSpec(MotionLevel.FULL, full, reduced))
    }

    @Test
    fun `motionSpec with REDUCED returns reduced spec`() {
        assertEquals(reduced, motionSpec(MotionLevel.REDUCED, full, reduced))
    }
}
