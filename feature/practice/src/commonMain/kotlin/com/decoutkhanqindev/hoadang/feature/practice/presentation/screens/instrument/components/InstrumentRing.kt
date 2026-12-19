package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldC09423Alpha45
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldF6DD79
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldF6DD79Alpha90
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Jade4A7550Alpha92
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperFCF8EEAlpha80
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.instrument.InstrumentValue
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.InstrumentViewModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.instrument.state.InstrumentState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_bell
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_khanh

@Composable
fun InstrumentRing(
    state: InstrumentState,
    label: String,
    onStrike: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val isAnimated = LocalMotionLevel.current != MotionLevel.MINIMAL
    val announced = state.todayCount - state.todayCount % InstrumentViewModel.ANNOUNCE_EVERY
    val dots = min(state.goal, InstrumentViewModel.MAX_DOTS)
    val filled by rememberUpdatedState(
        if (state.goal <= 0) 0 else (min(state.todayCount.toFloat() / state.goal, 1f) * dots).toInt(),
    )
    val pressScale = Modifier.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }

    Box(
        modifier = modifier
            .size(300.dp)
            .drawWithCache {
                val radius = size.minDimension / 2f - 6.4.dp.toPx()
                val dotRadius = 3.2.dp.toPx()
                val guruRadius = 6.7.dp.toPx()
                val stroke = Stroke(1.dp.toPx())
                val guruStroke = Stroke(1.4.dp.toPx())
                val centers = List(dots) { index ->
                    val angle = 2 * PI * index / dots - PI / 2
                    Offset(size.width / 2f + radius * cos(angle).toFloat(), size.height / 2f + radius * sin(angle).toFloat())
                }
                val guru = Offset(size.width / 2f, size.height / 2f - radius)
                onDrawBehind {
                    val struck = filled
                    for (index in 1 until centers.size) {
                        val isFilled = index < struck
                        drawCircle(if (isFilled) Jade4A7550Alpha92 else PaperFCF8EEAlpha80, dotRadius, centers[index])
                        drawCircle(if (isFilled) GoldF6DD79Alpha90 else GoldC09423Alpha45, dotRadius, centers[index], style = stroke)
                    }
                    drawCircle(c.accentRed, guruRadius, guru)
                    drawCircle(GoldF6DD79, guruRadius, guru, style = guruStroke)
                }
            }
            .semantics(mergeDescendants = true) {
                contentDescription = label
                role = Role.Button
                stateDescription = announced.toString()
                liveRegion = LiveRegionMode.Polite
            }
            .onClick {
                onStrike()
                if (isAnimated) {
                    scope.launch {
                        scale.snapTo(0.95f)
                        scale.animateTo(1f, tween(AppMotion.DurationMillis.Quick, easing = AppMotion.Easing.Enter))
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        when (state.instrument) {
            InstrumentValue.MO -> WoodenFish(modifier = pressScale)
            InstrumentValue.BELL -> Image(
                painter = painterResource(DesignRes.drawable.hd_bell),
                contentDescription = null,
                modifier = Modifier.size(160.dp).then(pressScale),
            )
            InstrumentValue.KHANH -> Image(
                painter = painterResource(DesignRes.drawable.hd_khanh),
                contentDescription = null,
                modifier = Modifier.size(160.dp).then(pressScale),
            )
        }
    }
}
