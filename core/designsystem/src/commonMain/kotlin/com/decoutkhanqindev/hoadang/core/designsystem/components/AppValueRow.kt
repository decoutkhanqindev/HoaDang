package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_clock
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.isLargeText
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

@Composable
fun AppValueRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: DrawableResource? = null,
    colorIcon: DrawableResource? = null,
    value: String? = null,
    hasDivider: Boolean = true,
) {
    val c = LocalAppColors.current
    val isStacked = value != null && isLargeText()

    AppRow(
        title = title,
        modifier = modifier
            .onClick(action = onClick)
            .semantics { role = Role.Button },
        subtitle = if (isStacked) listOfNotNull(subtitle, value).joinToString("\n") else subtitle,
        icon = icon,
        colorIcon = colorIcon,
        hasDivider = hasDivider,
    ) {
        if (value != null && !isStacked) {
            Text(
                text = value,
                modifier = Modifier.layout { measurable, constraints ->
                    val maxWidth = if (constraints.hasBoundedWidth) (constraints.maxWidth * 0.5f).roundToInt() else constraints.maxWidth
                    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = maxWidth))
                    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                },
                color = c.textMuted,
                textAlign = TextAlign.End,
                maxLines = 2,
                style = BodyMediumMedium,
            )
        }
        Icon(
            painter = painterResource(Res.drawable.ic_caret_right),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = c.textFaint,
        )
    }
}

@Composable
private fun AppValueRowSamples() {
    AppGlass(shape = RoundedCornerShape20dp) {
        Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp)) {
            AppValueRow(title = "Giờ nhắc", icon = Res.drawable.ic_clock, value = "18:00", onClick = {})
            AppValueRow(title = "Giao diện", subtitle = "Sáng, tối hoặc theo máy", value = "Theo máy", onClick = {})
            AppValueRow(title = "Sao lưu", onClick = {}, hasDivider = false)
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppValueRowPreview() {
    AppPreviewBox { AppValueRowSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppValueRowLargeFontPreview() {
    AppPreviewBox { AppValueRowSamples() }
}
