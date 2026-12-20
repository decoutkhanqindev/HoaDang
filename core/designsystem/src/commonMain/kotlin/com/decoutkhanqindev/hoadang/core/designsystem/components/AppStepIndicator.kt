package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.preview.AppPreviewBox
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.step_indicator_description
import com.decoutkhanqindev.hoadang.core.designsystem.resources.step_indicator_label
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLargeSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape3dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperFCF8EEAlpha85
import com.decoutkhanqindev.hoadang.core.designsystem.theme.GoldC09423Alpha40
import com.decoutkhanqindev.hoadang.core.designsystem.theme.withHalo
import org.jetbrains.compose.resources.stringResource

@Composable
fun AppStepIndicator(
    current: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    val description = stringResource(Res.string.step_indicator_description, current, total)

    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(total) { index ->
                Box(
                    modifier = Modifier
                        .size(width = 28.dp, height = 6.dp)
                        .clip(RoundedCornerShape3dp)
                        .then(
                            if (index < current) {
                                Modifier.background(c.primaryMain)
                            } else {
                                Modifier
                                    .background(PaperFCF8EEAlpha85)
                                    .border(1.dp, GoldC09423Alpha40, RoundedCornerShape3dp)
                            },
                        ),
                )
            }
        }
        Text(
            text = stringResource(Res.string.step_indicator_label, current, total),
            color = c.textMuted,
            style = LabelLargeSemiBold.withHalo(),
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppStepIndicatorPreview() {
    AppPreviewBox { AppStepIndicator(current = 2, total = 4) }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun AppStepIndicatorLargeFontPreview() {
    AppPreviewBox { AppStepIndicator(current = 2, total = 4) }
}
