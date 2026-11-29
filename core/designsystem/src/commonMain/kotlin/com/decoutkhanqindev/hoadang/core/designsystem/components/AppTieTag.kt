package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.motion.MotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_bodhi
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_mo
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_sutra
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BlackAlpha25
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha90
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppTieTag(
    icon: DrawableResource,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val level = LocalMotionLevel.current
    val scope = rememberCoroutineScope()
    val swing = remember { Animatable(0f) }

    Column(
        modifier = modifier
            .graphicsLayer {
                rotationZ = swing.value
                transformOrigin = TransformOrigin(0.5f, 0f)
            }
            .onClick {
                if (level != MotionLevel.MINIMAL) {
                    scope.launch {
                        swing.snapTo(2f)
                        swing.animateTo(0f, spring(dampingRatio = 0.3f, stiffness = 400f))
                    }
                }
                onClick()
            }
            .semantics { role = Role.Button }
            .appGlass(RoundedCornerShape14dp)
            .drawWithCache {
                val path = Path().apply { addOutline(RoundedCornerShape14dp.createOutline(size, layoutDirection, this@drawWithCache)) }
                val strip = Size(size.width, 5.dp.toPx())
                val holeRadius = 4.dp.toPx()
                val hole = Offset(size.width / 2, 5.dp.toPx() + holeRadius)
                val ring = Stroke(1.dp.toPx())
                onDrawWithContent {
                    clipPath(path) { drawRect(color = c.tieTop, size = strip) }
                    drawCircle(color = WhiteAlpha90, radius = holeRadius, center = hole)
                    drawCircle(color = BlackAlpha25, radius = holeRadius, center = hole, style = ring)
                    drawContent()
                }
            }
            .padding(start = 6.dp, top = 18.dp, end = 6.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = c.primaryMain,
        )
        Text(
            text = text,
            color = c.textPrimary,
            textAlign = TextAlign.Center,
            style = BodyMediumBold,
        )
    }
}

@Composable
private fun AppTieTagSamples() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppTieTag(icon = Res.drawable.ic_hd_mo, text = "Gõ mõ", onClick = {}, modifier = Modifier.weight(1f))
        AppTieTag(icon = Res.drawable.ic_hd_sutra, text = "Tụng kinh", onClick = {}, modifier = Modifier.weight(1f))
        AppTieTag(icon = Res.drawable.ic_hd_bodhi, text = "Thiền", onClick = {}, modifier = Modifier.weight(1f))
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppTieTagPreview() {
    AppPreviewBox { AppTieTagSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppTieTagDarkPreview() {
    AppPreviewBox(isDark = true) { AppTieTagSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppTieTagLargeFontPreview() {
    AppPreviewBox { AppTieTagSamples() }
}
