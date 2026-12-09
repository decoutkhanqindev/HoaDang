package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineSmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.NightDDE5F2Alpha78
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Scrim0F141EAlpha45
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_end
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_end_confirm_body
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_end_confirm_title
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_resume
import org.jetbrains.compose.resources.stringResource

@Composable
fun EndMeditationSheet(
    isVisible: Boolean,
    elapsedSeconds: Int,
    onResume: () -> Unit,
    onEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppSheet(
        isVisible = isVisible,
        onDismissRequest = onResume,
        modifier = modifier,
        scrimColor = Scrim0F141EAlpha45,
    ) {
        BasicText(
            text = stringResource(Res.string.meditation_end_confirm_title),
            color = { c.nightText },
            style = HeadlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        BasicText(
            text = stringResource(Res.string.meditation_end_confirm_body, elapsedSeconds / 60, elapsedSeconds % 60),
            color = { NightDDE5F2Alpha78 },
            style = BodyMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, alignment = Alignment.End),
        ) {
            AppTextButton(
                text = stringResource(Res.string.meditation_resume),
                onClick = onResume,
                color = c.nightText,
            )
            AppTextButton(
                text = stringResource(Res.string.meditation_end),
                onClick = onEnd,
                color = c.nightEmber,
            )
        }
    }
}
