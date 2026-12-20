package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.registerOnLayoutRectChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.paper_backdrop
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperF3E8D2Alpha42
import org.jetbrains.compose.resources.imageResource
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun AppPaperBackdrop(
    modifier: Modifier = Modifier,
    veil: Color? = null,
) {
    val ground = LocalAppColors.current.ground
    val state = LocalPaperBackdrop.current
    val previewImage = if (LocalInspectionMode.current) imageResource(Res.drawable.paper_backdrop) else null

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .appBlurSource()
            .then(PaperBackdropElement(state = state, previewImage = previewImage, ground = ground, veil = veil)),
    )
}

private data class PaperBackdropElement(
    val state: AppPaperBackdropState?,
    val previewImage: ImageBitmap?,
    val ground: Color,
    val veil: Color?,
) : ModifierNodeElement<PaperBackdropNode>() {
    override fun create(): PaperBackdropNode = PaperBackdropNode(state, previewImage, ground, veil)

    override fun update(node: PaperBackdropNode) {
        node.state = state
        node.previewImage = previewImage
        node.ground = ground
        node.veil = veil
        node.invalidateDraw()
    }
}

private class PaperBackdropNode(
    var state: AppPaperBackdropState?,
    var previewImage: ImageBitmap?,
    var ground: Color,
    var veil: Color?,
) : Modifier.Node(), DrawModifierNode {
    private var rectHandle: DelegatableNode.RegistrationHandle? = null

    override fun onAttach() {
        rectHandle = registerOnLayoutRectChanged(throttleMillis = 0, debounceMillis = 0) { invalidateDraw() }
    }

    override fun onDetach() {
        rectHandle?.unregister()
        rectHandle = null
    }

    override fun ContentDrawScope.draw() {
        drawRect(ground)
        val image = previewImage ?: state?.image
        val alpha = if (previewImage != null) 1f else state?.alpha ?: 0f
        if (image != null && alpha > 0f) {
            val coordinates = requireLayoutCoordinates()
            val window = coordinates.findRootCoordinates().size
            val origin = coordinates.positionInRoot()
            val scale = max(window.width.toFloat() / image.width, window.height.toFloat() / image.height)
            val width = image.width * scale
            val height = image.height * scale
            val left = (window.width - width) / 2f - origin.x
            val top = -origin.y
            drawImage(
                image = image,
                dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                dstSize = IntSize(width.roundToInt(), height.roundToInt()),
                alpha = alpha,
            )
        }
        veil?.let { drawRect(it) }
        drawContent()
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun AppPaperBackdropPreview() {
    AppPreviewBox { AppPaperBackdrop() }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun AppPaperBackdropVeilPreview() {
    AppPreviewBox { AppPaperBackdrop(veil = PaperF3E8D2Alpha42) }
}
