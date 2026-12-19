package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.tween
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade4A7550
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LightAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperF3E8D2
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DesignSystemTest {
    private val full: AnimationSpec<Float> = tween(durationMillis = 300)
    private val reduced: AnimationSpec<Float> = tween(durationMillis = 150)

    @Test
    fun `LightAppColors ground equals README value`() {
        assertEquals(PaperF3E8D2, LightAppColors.ground)
    }

    @Test
    fun `LightAppColors primaryMain equals spec value`() {
        assertEquals(Jade4A7550, LightAppColors.primaryMain)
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
