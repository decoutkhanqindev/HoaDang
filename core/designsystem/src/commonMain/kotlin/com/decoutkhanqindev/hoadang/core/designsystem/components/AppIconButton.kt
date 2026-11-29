package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.shape.CircleShape
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.dimmed
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_left
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_x
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppIconButton(
    icon: DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalAppColors.current.textPrimary,
    iconSize: Dp = 24.dp,
    isEnabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .then(if (isEnabled) Modifier.onClick(shape = CircleShape, action = onClick) else Modifier)
            .dimmed(!isEnabled)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (!isEnabled) disabled()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize),
            tint = tint,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppIconButtonPreview() {
    AppPreviewBox {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppIconButton(
                icon = Res.drawable.ic_caret_left,
                contentDescription = "Quay lại",
                onClick = {},
            )
            AppIconButton(
                icon = Res.drawable.ic_x,
                contentDescription = "Đóng",
                onClick = {},
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppIconButtonDarkPreview() {
    AppPreviewBox(isDark = true) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppIconButton(
                icon = Res.drawable.ic_caret_left,
                contentDescription = "Quay lại",
                onClick = {},
            )
        }
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppIconButtonLargeFontPreview() {
    AppPreviewBox {
        AppIconButton(
            icon = Res.drawable.ic_caret_left,
            contentDescription = "Quay lại",
            onClick = {},
        )
    }
}
