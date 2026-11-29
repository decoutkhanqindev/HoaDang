package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_blank
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_down
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppSelectField(
    label: String,
    value: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    hint: String? = null,
    error: String? = null,
    leadingIcon: DrawableResource? = null,
    trailingIcon: DrawableResource = Res.drawable.ic_caret_down,
) {
    val c = LocalAppColors.current

    AppFieldFrame(label = label, hint = hint, error = error, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .appGlass(RoundedCornerShape14dp, blurRadius = 12.dp, hasShadow = false)
                .border(1.5.dp, if (error != null) c.fieldErrorBorder else Color.Transparent, RoundedCornerShape14dp)
                .onClick(shape = RoundedCornerShape14dp, action = onClick)
                .semantics(mergeDescendants = true) {
                    role = Role.DropdownList
                    contentDescription = label
                    if (error != null) error(error)
                }
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(
                    painter = painterResource(leadingIcon),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = c.primaryMain,
                )
            }
            Text(
                text = value ?: placeholder.orEmpty(),
                modifier = Modifier.weight(1f),
                color = if (value != null) c.textPrimary else c.textMuted,
                style = BodyLargeSemiBold,
            )
            Icon(
                painter = painterResource(trailingIcon),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = c.textMuted,
            )
        }
    }
}

@Composable
private fun AppSelectFieldSamples() {
    AppSelectField(
        label = "Ngày mất (âm lịch)",
        value = "Mùng 5 tháng Chạp",
        onClick = {},
        leadingIcon = Res.drawable.ic_calendar_blank,
    )
    AppSelectField(label = "Nhắc trước", value = null, placeholder = "Chọn số ngày", onClick = {})
}

@Preview(widthDp = 360)
@Composable
private fun AppSelectFieldPreview() {
    AppPreviewBox { AppSelectFieldSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppSelectFieldDarkPreview() {
    AppPreviewBox(isDark = true) { AppSelectFieldSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSelectFieldLargeFontPreview() {
    AppPreviewBox { AppSelectFieldSamples() }
}
