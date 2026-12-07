package com.decoutkhanqindev.hoadang.core.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_lotus_blue
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ill_lotus_red
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.ui.LotusLayer.Companion.BLUE_SIZE
import com.decoutkhanqindev.hoadang.core.ui.LotusLayer.Companion.BLUE_X
import com.decoutkhanqindev.hoadang.core.ui.LotusLayer.Companion.BLUE_Y
import com.decoutkhanqindev.hoadang.core.ui.LotusLayer.Companion.RED_SIZE
import com.decoutkhanqindev.hoadang.core.ui.LotusLayer.Companion.RED_X
import com.decoutkhanqindev.hoadang.core.ui.LotusLayer.Companion.RED_Y
import com.decoutkhanqindev.hoadang.core.ui.LotusLayer.Companion.VALUE_COUNT
import org.jetbrains.compose.resources.painterResource

@Composable
fun LotusBackdrop(
    spot: LotusSpot,
    modifier: Modifier = Modifier,
    scrollY: () -> Int = { 0 },
    bloom: () -> Float = { 1f },
) {
    val c = LocalAppColors.current
    val state = LocalLotusBackdropState.current
    val currentSpot by rememberUpdatedState(spot)
    val currentScrollY by rememberUpdatedState(scrollY)
    val currentVisibility by rememberUpdatedState(LocalScreenVisibility.current)
    val layer = remember {
        LotusLayer(
            spot = { currentSpot },
            scrollY = { currentScrollY() },
            visibility = { currentVisibility() },
        )
    }

    DisposableEffect(state, layer) {
        state?.add(layer)
        onDispose { state?.remove(layer) }
    }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .appBlurSource()
            .then(
                LotusBackdropElement(
                    state = state,
                    layer = layer,
                    red = painterResource(Res.drawable.ill_lotus_red),
                    blue = painterResource(Res.drawable.ill_lotus_blue),
                    ground = c.ground,
                    lotusAlpha = c.lotusAlpha,
                    bloom = bloom,
                ),
            ),
    )
}

private data class LotusBackdropElement(
    val state: LotusBackdropState?,
    val layer: LotusLayer,
    val red: Painter,
    val blue: Painter,
    val ground: Color,
    val lotusAlpha: Float,
    val bloom: () -> Float,
) : ModifierNodeElement<LotusBackdropNode>() {
    override fun create(): LotusBackdropNode = LotusBackdropNode(state, layer, red, blue, ground, lotusAlpha, bloom)

    override fun update(node: LotusBackdropNode) {
        node.state = state
        node.layer = layer
        node.red = red
        node.blue = blue
        node.ground = ground
        node.lotusAlpha = lotusAlpha
        node.bloom = bloom
        node.invalidateDraw()
    }
}

private class LotusBackdropNode(
    var state: LotusBackdropState?,
    var layer: LotusLayer,
    var red: Painter,
    var blue: Painter,
    var ground: Color,
    var lotusAlpha: Float,
    var bloom: () -> Float,
) : Modifier.Node(), DrawModifierNode {
    private val shared = FloatArray(VALUE_COUNT)
    private val own = FloatArray(VALUE_COUNT)

    override fun ContentDrawScope.draw() {
        drawRect(ground)
        own.fill(0f)
        layer.accumulate(own, 1f, this)
        val isShared = state?.blend(shared, this) == true
        val spot = if (isShared) shared else own
        val origin = if (isShared) requireLayoutCoordinates().positionInRoot() else Offset.Zero
        val progress = bloom()
        val sink = state?.sink() ?: 0f
        drawLotus(red, spot[RED_X] - origin.x, spot[RED_Y] - origin.y, spot[RED_SIZE], own[RED_SIZE], progress, sink)
        drawLotus(blue, spot[BLUE_X] - origin.x, spot[BLUE_Y] - origin.y, spot[BLUE_SIZE], own[BLUE_SIZE], progress, sink)
        drawContent()
    }

    private fun DrawScope.drawLotus(
        painter: Painter,
        x: Float,
        y: Float,
        size: Float,
        rasterSize: Float,
        progress: Float,
        sink: Float,
    ) {
        val shownProgress = progress * (1f - sink)
        if (shownProgress <= 0f || size <= 0f || rasterSize <= 0f) return
        val shown = size * (0.55f + 0.45f * progress)
        val left = x + (size - shown) / 2f
        val top = y + (size - shown) / 2f + (1f - shownProgress) * 40.dp.toPx()
        translate(left, top) {
            scale(shown / rasterSize, pivot = Offset.Zero) {
                with(painter) { draw(Size(rasterSize, rasterSize), alpha = lotusAlpha * shownProgress) }
            }
        }
    }
}
