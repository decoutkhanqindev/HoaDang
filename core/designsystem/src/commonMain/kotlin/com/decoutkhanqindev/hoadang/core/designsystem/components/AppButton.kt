package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.dimmed
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.withHalo
import com.decoutkhanqindev.hoadang.core.designsystem.theme.WhiteAlpha35
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperFCF8EEAlpha78
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldC09423Alpha60
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldFFF0BEAlpha45
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.button_loading

@Composable
fun AppPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
    colorIcon: DrawableResource? = null,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
    height: Dp = 54.dp,
) {
    val c = LocalAppColors.current

    AppButtonBox(
        text = text,
        onClick = onClick,
        surface = Modifier
            .dropShadow(
                shape = RoundedCornerShape16dp,
                shadow = Shadow(
                    radius = 18.dp,
                    color = c.primaryShadow,
                    offset = DpOffset(0.dp, 8.dp),
                ),
            )
            .clip(RoundedCornerShape16dp)
            .background(
                Brush.verticalGradient(
                    0f to c.primaryGradientTop,
                    0.52f to c.primaryMain,
                    1f to c.primaryGradientBottom,
                ),
            )
            .innerShadow(
                shape = RoundedCornerShape16dp,
                shadow = Shadow(
                    radius = 1.dp,
                    color = c.primaryInnerHighlight,
                    offset = DpOffset(0.dp, 1.dp),
                ),
            )
            .appGoldRim(RoundedCornerShape16dp, 1.5.dp),
        modifier = modifier,
        icon = icon,
        colorIcon = colorIcon,
        isEnabled = isEnabled,
        isLoading = isLoading,
        height = height,
        contentColor = c.inkOnPrimary,
    )
}

@Composable
fun AppSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
    colorIcon: DrawableResource? = null,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
    height: Dp = 54.dp,
    color: Color = LocalAppColors.current.primaryDeep,
) {
    val c = LocalAppColors.current

    AppButtonBox(
        text = text,
        onClick = onClick,
        surface = Modifier
            .appGlass(RoundedCornerShape16dp, fill = PaperFCF8EEAlpha78, blurRadius = 10.dp)
            .border(1.5.dp, GoldC09423Alpha60, RoundedCornerShape16dp),
        modifier = modifier,
        icon = icon,
        colorIcon = colorIcon,
        isEnabled = isEnabled,
        isLoading = isLoading,
        height = height,
        contentColor = color,
        iconSpacing = 8.dp,
    )
}

@Composable
fun AppDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
    height: Dp = 54.dp,
) {
    val c = LocalAppColors.current

    AppButtonBox(
        text = text,
        onClick = onClick,
        surface = Modifier
            .dropShadow(
                shape = RoundedCornerShape16dp,
                shadow = Shadow(
                    radius = 24.dp,
                    color = c.dangerShadow,
                    offset = DpOffset(0.dp, 10.dp),
                ),
            )
            .clip(RoundedCornerShape16dp)
            .background(c.statusDanger)
            .innerShadow(
                shape = RoundedCornerShape16dp,
                shadow = Shadow(
                    radius = 1.dp,
                    color = WhiteAlpha35,
                    offset = DpOffset(0.dp, 1.dp),
                ),
            )
            .border(1.dp, WhiteAlpha35, RoundedCornerShape16dp),
        modifier = modifier,
        icon = icon,
        isEnabled = isEnabled,
        isLoading = isLoading,
        height = height,
        contentColor = c.inkOnPrimary,
    )
}

@Composable
fun AppTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = LocalAppColors.current.primaryMain,
    leadingIcon: DrawableResource? = null,
    trailingIcon: DrawableResource? = null,
    isEnabled: Boolean = true,
    hasHalo: Boolean = false,
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .dimmed(!isEnabled)
            .then(if (isEnabled) Modifier.onClick(action = onClick) else Modifier)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (!isEnabled) disabled()
            }
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(
                painter = painterResource(leadingIcon),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = color,
            )
        }

        Text(
            text = text,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = if (hasHalo) BodyMediumBold.withHalo() else BodyMediumBold,
        )

        if (trailingIcon != null) {
            Icon(
                painter = painterResource(trailingIcon),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = color,
            )
        }
    }
}

@Composable
private fun AppButtonBox(
    text: String,
    onClick: () -> Unit,
    surface: Modifier,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
    colorIcon: DrawableResource? = null,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
    height: Dp = 54.dp,
    contentColor: Color,
    iconSpacing: Dp = 10.dp,
) {
    val loadingText = stringResource(Res.string.button_loading)

    Row(
        modifier = modifier
            .heightIn(min = height)
            .dimmed(!isEnabled)
            .then(if (isEnabled && !isLoading) Modifier.onClick(action = onClick) else Modifier)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (!isEnabled) disabled()
                if (isLoading) contentDescription = loadingText
            }
            .then(surface)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(iconSpacing, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.dp,
            )
        } else {
            if (colorIcon != null) {
                Image(
                    painter = painterResource(colorIcon),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            } else if (icon != null) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = contentColor,
                )
            }

            Text(
                text = text,
                color = contentColor,
                textAlign = TextAlign.Center,
                style = BodyLargeBold,
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppButtonPreview() {
    AppPreviewBox {
        AppPrimaryButton(
            text = "Lưu",
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
        )
        AppSecondaryButton(
            text = "Huỷ",
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
        )
        AppDangerButton(
            text = "Xoá ngày giỗ",
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppButtonLargeFontPreview() {
    AppPreviewBox {
        AppPrimaryButton(
            text = "Lưu",
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
