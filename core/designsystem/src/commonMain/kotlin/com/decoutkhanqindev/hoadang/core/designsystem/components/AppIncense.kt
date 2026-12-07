package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.motion.IncenseSystem
import com.decoutkhanqindev.hoadang.core.designsystem.motion.motionSpec
import com.decoutkhanqindev.hoadang.core.designsystem.motion.rememberFrameClock
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue1F4E9E
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Blue8197C3
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BlueBCCAE4
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BlueC8D5EA
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BlueF4F7FB
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown3B3631
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Brown8B4A2E
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.NightDDE5F2
import com.decoutkhanqindev.hoadang.core.designsystem.theme.NightDDE5F2Alpha00
import com.decoutkhanqindev.hoadang.core.designsystem.theme.NightEmberE89A55
import com.decoutkhanqindev.hoadang.core.designsystem.theme.NightEmberE89A55Alpha00
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import kotlin.math.min

@Composable
fun AppIncense(
    burnedFraction: () -> Float,
    modifier: Modifier = Modifier,
    isBurning: Boolean = true,
    isLit: Boolean = true,
    hasSmoke: Boolean = true,
) {
    val level = LocalMotionLevel.current
    val isFull = level == MotionLevel.FULL
    val hasPhysics = hasSmoke && isFull
    val isSmoldering = isBurning && isLit
    val system = remember { IncenseSystem(seed = 7) }
    val frame = rememberFrameClock(isRunning = level != MotionLevel.MINIMAL && (isSmoldering || !system.isAtRest)) { dt ->
        system.step(dt, burnedFraction(), isSmoldering, hasPhysics)
    }
    val ember = animateFloatAsState(
        targetValue = if (isLit) 1f else 0f,
        animationSpec = motionSpec(
            level = level,
            full = tween(1_200, easing = AppMotion.Easing.Calm),
            reduced = tween(1_200, easing = AppMotion.Easing.Calm),
        ),
        label = "IncenseEmber",
    )

    Spacer(
        modifier = modifier.drawWithCache {
            val unit = min(size.width / 300f, size.height / 420f)
            system.unitDp = unit / density
            val originX = (size.width - 300f * unit) / 2f
            val originY = size.height - 420f * unit
            val body = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = 72f,
                        top = 336f,
                        right = 228f,
                        bottom = 408f,
                        topLeftCornerRadius = CornerRadius.Zero,
                        topRightCornerRadius = CornerRadius.Zero,
                        bottomRightCornerRadius = CornerRadius(78f, 64f),
                        bottomLeftCornerRadius = CornerRadius(78f, 64f),
                    ),
                )
            }
            val bodyBrush = Brush.linearGradient(
                0f to BlueF4F7FB,
                0.55f to BlueBCCAE4,
                1f to Blue8197C3,
                start = Offset(126f, 336f),
                end = Offset(174f, 408f),
            )
            val glow = Brush.radialGradient(
                0f to NightEmberE89A55,
                1f to NightEmberE89A55Alpha00,
                center = Offset.Zero,
                radius = 22f,
            )
            val puff = Brush.radialGradient(
                0f to NightDDE5F2,
                1f to NightDDE5F2Alpha00,
                center = Offset.Zero,
                radius = 1f,
            )
            val ghost = PathEffect.dashPathEffect(floatArrayOf(2f, 5f))
            onDrawBehind {
                frame.value
                val tip = IncenseSystem.tipY(burnedFraction())
                val ash = if (hasPhysics) system.ashFraction * IncenseSystem.STICK_LENGTH else 0f
                val emberAlpha = ember.value
                val breath = if (level != MotionLevel.MINIMAL) system.emberScale else 1f
                val twinkle = if (isFull) system.emberTwinkle else 1f
                if (hasPhysics) {
                    val smokeX = originX + IncenseSystem.STICK_X * unit
                    val smokeY = originY + tip * unit
                    val particles = system.smoke.particles
                    for (index in particles.indices) {
                        val particle = particles[index]
                        val radius = particle.radius.dp.toPx()
                        translate(smokeX + particle.x.dp.toPx(), smokeY + particle.y.dp.toPx()) {
                            scale(radius, radius, pivot = Offset.Zero) {
                                drawCircle(puff, radius = 1f, center = Offset.Zero, alpha = particle.alpha)
                            }
                        }
                    }
                }
                translate(originX, originY) {
                    scale(unit, unit, pivot = Offset.Zero) {
                        val ashTop = tip - ash
                        if (ashTop > IncenseSystem.STICK_TOP) {
                            drawLine(NightDDE5F2, Offset(150f, 40f), Offset(150f, ashTop), 3f, StrokeCap.Round, ghost, alpha = 0.22f)
                        }
                        drawLine(Brown8B4A2E, Offset(150f, tip), Offset(150f, 340f), 4f, StrokeCap.Round)
                        if (ash > 0f) {
                            drawLine(NightDDE5F2, Offset(150f, ashTop), Offset(150f, tip), 4f, StrokeCap.Round, alpha = 0.5f)
                        }
                        if (emberAlpha > 0f) {
                            translate(150f, tip) {
                                scale(breath, breath, pivot = Offset.Zero) {
                                    drawCircle(glow, radius = 22f, center = Offset.Zero, alpha = 0.45f * twinkle * emberAlpha)
                                    drawCircle(NightEmberE89A55, radius = 6f, center = Offset.Zero, alpha = emberAlpha)
                                }
                            }
                        }
                        drawOval(BlueC8D5EA, Offset(70f, 326f), Size(160f, 22f))
                        drawOval(Brown3B3631, Offset(80f, 330f), Size(140f, 13f))
                        if (hasPhysics) {
                            val pieces = system.ashPieces
                            for (index in pieces.indices) {
                                val piece = pieces[index]
                                val half = piece.visibleLength / 2f
                                rotate(piece.angleDegrees, pivot = Offset(piece.x, piece.y)) {
                                    drawLine(
                                        NightDDE5F2,
                                        Offset(piece.x, piece.y - half),
                                        Offset(piece.x, piece.y + half),
                                        4f,
                                        StrokeCap.Round,
                                        alpha = 0.5f * piece.alpha,
                                    )
                                }
                            }
                        }
                        drawPath(body, bodyBrush)
                        drawRect(Blue1F4E9E, Offset(78f, 350f), Size(144f, 3f), alpha = 0.75f)
                        drawRect(Blue1F4E9E, Offset(94f, 358f), Size(112f, 1.5f), alpha = 0.45f)
                    }
                }
            }
        },
    )
}

@Preview(widthDp = 360, heightDp = 420)
@Composable
private fun AppIncensePreview() {
    Theme(isDark = true) {
        AppNightBackdrop()
        Row {
            AppIncense(burnedFraction = { 0.27f }, modifier = Modifier.size(180.dp, 252.dp))
            AppIncense(burnedFraction = { 0.97f }, modifier = Modifier.size(180.dp, 252.dp), isBurning = false, isLit = false)
        }
    }
}

@Preview(widthDp = 120, heightDp = 140)
@Composable
private fun AppIncenseSmallPreview() {
    Theme(isDark = false) {
        AppIncense(burnedFraction = { 0f }, modifier = Modifier.size(96.dp, 134.dp), isBurning = false, hasSmoke = false)
    }
}
