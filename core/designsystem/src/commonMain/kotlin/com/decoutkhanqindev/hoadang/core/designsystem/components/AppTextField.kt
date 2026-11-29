package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_user
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape14dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    hint: String? = null,
    error: String? = null,
    leadingIcon: DrawableResource? = null,
    trailingIcon: DrawableResource? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    minHeight: Dp = 52.dp,
) {
    val c = LocalAppColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = when {
            error != null -> c.fieldErrorBorder
            isFocused -> c.primaryMain
            else -> Color.Transparent
        },
        animationSpec = tween(AppMotion.DurationMillis.Quick),
        label = "FieldBorder",
    )
    val textStyle = if (singleLine) BodyLargeMedium else BodyLarge

    AppFieldFrame(label = label, hint = hint, error = error, modifier = modifier) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = label
                    if (error != null) error(error)
                },
            textStyle = textStyle.copy(color = c.textPrimary),
            keyboardOptions = keyboardOptions,
            singleLine = singleLine,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(c.primaryMain),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .heightIn(min = minHeight)
                        .appGlass(RoundedCornerShape14dp, blurRadius = 12.dp, hasShadow = false)
                        .drawWithCache {
                            val width = 1.5.dp.toPx()
                            val inset = Offset(width / 2, width / 2)
                            val inner = Size(size.width - width, size.height - width)
                            val radius = CornerRadius(14.dp.toPx() - width / 2)
                            val stroke = Stroke(width)
                            onDrawWithContent {
                                drawContent()
                                drawRoundRect(borderColor, inset, inner, radius, style = stroke)
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = if (singleLine) 0.dp else 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            painter = painterResource(leadingIcon),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = c.primaryMain,
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(text = placeholder, color = c.textMuted, style = textStyle)
                        }
                        innerTextField()
                    }
                    if (trailingIcon != null) {
                        Icon(
                            painter = painterResource(trailingIcon),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = c.textMuted,
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun AppTextFieldSamples() {
    AppTextField(
        label = "Họ tên",
        value = "",
        onValueChange = {},
        placeholder = "Nhập họ tên",
        leadingIcon = Res.drawable.ic_user,
    )
    AppTextField(label = "Quan hệ", value = "Ông nội", onValueChange = {}, hint = "Cách gọi trong nhà")
    AppTextField(label = "Năm mất", value = "1890", onValueChange = {}, error = "Năm phải từ 1900 tới nay")
}

@Preview(widthDp = 360)
@Composable
private fun AppTextFieldPreview() {
    AppPreviewBox { AppTextFieldSamples() }
}

@Preview(widthDp = 360)
@Composable
private fun AppTextFieldDarkPreview() {
    AppPreviewBox(isDark = true) { AppTextFieldSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppTextFieldLargeFontPreview() {
    AppPreviewBox { AppTextFieldSamples() }
}
