package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_bell
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: DrawableResource? = null,
    colorIcon: DrawableResource? = null,
    iconTint: Color? = null,
    titleColor: Color = LocalAppColors.current.textPrimary,
    hasDivider: Boolean = true,
    minHeight: Dp = 56.dp,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = LocalAppColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .bottomDivider(hasDivider),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            colorIcon != null -> {
                Image(
                    painter = painterResource(colorIcon),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                )
            }
            icon != null && iconTint != null -> {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = iconTint,
                )
            }
            icon != null -> {
                AppMedal(icon = icon, size = 32.dp)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(text = title, color = titleColor, style = BodyLargeSemiBold)
            if (subtitle != null) {
                Text(text = subtitle, color = c.textMuted, style = BodySmall)
            }
        }

        trailing()
    }
}

@Composable
private fun AppRowSamples() {
    AppGlass(shape = RoundedCornerShape20dp) {
        Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp)) {
            AppRow(title = "Nhắc trước", subtitle = "Theo từng ngày giỗ", colorIcon = Res.drawable.hd_bell)
            AppRow(title = "Âm thanh", hasDivider = false)
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppRowPreview() {
    AppPreviewBox { AppRowSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppRowLargeFontPreview() {
    AppPreviewBox { AppRowSamples() }
}
