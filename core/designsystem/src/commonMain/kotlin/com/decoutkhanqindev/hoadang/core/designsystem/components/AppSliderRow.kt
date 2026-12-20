package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_speaker_high
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_speaker_low
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppSliderRow(
    title: String,
    value: Int,
    valueRange: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    step: Int = 1,
    startIcon: DrawableResource? = null,
    endIcon: DrawableResource? = null,
    hasDivider: Boolean = false,
) {
    val c = LocalAppColors.current

    Column(
        modifier = modifier
            .bottomDivider(hasDivider)
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(text = title, color = c.textPrimary, style = BodyMediumSemiBold)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (startIcon != null) {
                Icon(
                    painter = painterResource(startIcon),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = c.textMuted,
                )
            }
            AppSlider(
                value = value,
                valueRange = valueRange,
                onValueChange = onValueChange,
                contentDescription = title,
                modifier = Modifier.weight(1f),
                step = step,
            )
            if (endIcon != null) {
                Icon(
                    painter = painterResource(endIcon),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = c.primaryMain,
                )
            }
        }
    }
}

@Composable
private fun AppSliderRowSamples() {
    AppSliderRow(
        title = "Âm lượng",
        value = 70,
        valueRange = 0..100,
        onValueChange = {},
        startIcon = Res.drawable.ic_speaker_low,
        endIcon = Res.drawable.ic_speaker_high,
    )
}

@Preview(widthDp = 360)
@Composable
private fun AppSliderRowPreview() {
    AppPreviewBox { AppSliderRowSamples() }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppSliderRowLargeFontPreview() {
    AppPreviewBox { AppSliderRowSamples() }
}
