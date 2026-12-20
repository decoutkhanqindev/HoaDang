package com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIncense
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.DisplayMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperF3E8D2Alpha42
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.withHalo
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.state.MeditationDoneIntent
import com.decoutkhanqindev.hoadang.feature.meditation.presentation.screens.meditationdone.state.MeditationDoneState
import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_done_action
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_done_quote
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_done_title
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_done_today
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_done_under_minute
import org.jetbrains.compose.resources.stringResource

@Composable
fun MeditationDoneContent(
    state: MeditationDoneState,
    onIntent: (MeditationDoneIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    Box(modifier = modifier.fillMaxSize()) {
        AppPaperBackdrop(veil = PaperF3E8D2Alpha42)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 96.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                AppIncense(
                    burnedFraction = { 0.97f },
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(300f / 420f),
                )
            }
            BasicText(
                text = if (state.actualMinutes > 0) {
                    stringResource(Res.string.meditation_done_title, state.actualMinutes)
                } else {
                    stringResource(Res.string.meditation_done_under_minute)
                },
                color = { c.textPrimary },
                style = DisplayMedium.withHalo().copy(textAlign = TextAlign.Center),
                modifier = Modifier
                    .padding(top = 20.dp)
                    .semantics { heading() },
            )
            BasicText(
                text = stringResource(Res.string.meditation_done_quote),
                color = { c.textMuted },
                style = BodyLarge.withHalo().copy(textAlign = TextAlign.Center),
                modifier = Modifier.padding(top = 8.dp),
            )
            val todayMinutes = state.todayMinutes
            if (todayMinutes != null) {
                BasicText(
                    text = stringResource(Res.string.meditation_done_today, todayMinutes),
                    color = { c.textMuted },
                    style = BodySmall.withHalo().copy(textAlign = TextAlign.Center),
                    modifier = Modifier.padding(top = 13.dp),
                )
            }
            AppPrimaryButton(
                text = stringResource(Res.string.meditation_done_action),
                onClick = { onIntent(MeditationDoneIntent.NavigateToPractice) },
                modifier = Modifier
                    .padding(top = 40.dp, bottom = 26.dp)
                    .fillMaxWidth(),
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun MeditationDoneContentPreview() {
    Theme {
        MeditationDoneContent(state = MeditationDoneState(actualMinutes = 20, todayMinutes = 20), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun MeditationDoneContentLargeFontPreview() {
    Theme {
        MeditationDoneContent(state = MeditationDoneState(actualMinutes = 0, todayMinutes = 35), onIntent = {})
    }
}
