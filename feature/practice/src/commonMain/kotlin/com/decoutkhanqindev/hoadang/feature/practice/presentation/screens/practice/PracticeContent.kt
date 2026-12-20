package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.withHalo
import com.decoutkhanqindev.hoadang.core.ui.LocalBottomBarInset
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.practice.MalaProgressUiModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.practice.MindfulnessSummaryUiModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.model.practice.ReadingProgressUiModel
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice.state.PracticeIntent
import com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice.state.PracticeState
import com.decoutkhanqindev.hoadang.feature.practice.resources.Res
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_in_progress
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_instrument
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_instrument_empty
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_mala
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_mala_empty
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_mala_paused
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_meditation
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_meditation_status
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_mindfulness
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_mindfulness_off
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_mindfulness_on
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_reading_part
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_sutra_count
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_sutras
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_title
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_today_beads
import com.decoutkhanqindev.hoadang.feature.practice.resources.practice_today_strikes
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_bell
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_bodhi
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_mala
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_mo
import com.decoutkhanqindev.hoadang.core.designsystem.resources.hd_sutra
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_caret_right

@Composable
fun PracticeContent(
    state: PracticeState,
    onIntent: (PracticeIntent) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
) {
    val bottomBarInset = LocalBottomBarInset.current
    val isScrolled by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }

    Box(modifier = modifier.fillMaxSize()) {
        AppPaperBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 16.dp, top = 63.dp, end = 16.dp, bottom = 24.dp + bottomBarInset),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            InProgressSection(mala = state.malaInProgress, reading = state.readingInProgress, onIntent = onIntent)
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PracticeCard(
                    icon = DesignRes.drawable.hd_mo,
                    title = stringResource(Res.string.practice_instrument),
                    status = if (state.todayStrikes > 0) {
                        stringResource(Res.string.practice_today_strikes, state.todayStrikes)
                    } else {
                        stringResource(Res.string.practice_instrument_empty)
                    },
                    onClick = { onIntent(PracticeIntent.NavigateToInstrument) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                PracticeCard(
                    icon = DesignRes.drawable.hd_mala,
                    title = stringResource(Res.string.practice_mala),
                    status = if (state.todayBeads > 0) {
                        stringResource(Res.string.practice_today_beads, state.todayBeads)
                    } else {
                        stringResource(Res.string.practice_mala_empty)
                    },
                    onClick = { onIntent(PracticeIntent.NavigateToMala) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PracticeCard(
                    icon = DesignRes.drawable.hd_sutra,
                    title = stringResource(Res.string.practice_sutras),
                    status = stringResource(Res.string.practice_sutra_count, state.sutraCount),
                    onClick = { onIntent(PracticeIntent.NavigateToSutras) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                PracticeCard(
                    icon = DesignRes.drawable.hd_bodhi,
                    title = stringResource(Res.string.practice_meditation),
                    status = stringResource(Res.string.practice_meditation_status),
                    onClick = { onIntent(PracticeIntent.NavigateToMeditation) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
            PracticeCard(
                icon = DesignRes.drawable.hd_bell,
                title = stringResource(Res.string.practice_mindfulness),
                status = mindfulnessStatus(state.mindfulness),
                onClick = { onIntent(PracticeIntent.NavigateToMindfulnessBell) },
                modifier = Modifier.fillMaxWidth(),
                isWide = true,
            )
        }
        AppTopBar(
            title = stringResource(Res.string.practice_title),
            isLarge = true,
            isScrolled = isScrolled,
        )
    }
}

@Composable
private fun InProgressSection(
    mala: MalaProgressUiModel?,
    reading: ReadingProgressUiModel?,
    onIntent: (PracticeIntent) -> Unit,
) {
    if (mala == null && reading == null) return
    val c = LocalAppColors.current

    BasicText(
        text = stringResource(Res.string.practice_in_progress),
        modifier = Modifier.semantics { heading() },
        color = { c.textPrimary },
        style = TitleLarge.withHalo(),
    )
    AppGlass(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), shape = RoundedCornerShape20dp) {
        Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 3.dp)) {
            if (mala != null) {
                AppRow(
                    title = stringResource(Res.string.practice_mala),
                    subtitle = stringResource(Res.string.practice_mala_paused, mala.bead, mala.beadsPerRound, mala.round),
                    colorIcon = DesignRes.drawable.hd_mala,
                    hasDivider = reading != null,
                    modifier = Modifier.onClick { onIntent(PracticeIntent.NavigateToMala) },
                    trailing = { RowCaret() },
                )
            }
            if (reading != null) {
                AppRow(
                    title = reading.title,
                    subtitle = stringResource(Res.string.practice_reading_part, reading.partIndex, reading.partCount),
                    colorIcon = DesignRes.drawable.hd_sutra,
                    hasDivider = false,
                    modifier = Modifier.onClick { onIntent(PracticeIntent.NavigateToReader(reading.contentId)) },
                    trailing = { RowCaret() },
                )
            }
        }
    }
}

@Composable
private fun RowCaret() {
    val c = LocalAppColors.current
    val caret = painterResource(DesignRes.drawable.ic_caret_right)

    Spacer(modifier = Modifier.size(20.dp).drawIcon(caret) { c.textFaint })
}

@Composable
private fun PracticeCard(
    icon: DrawableResource,
    title: String,
    status: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isWide: Boolean = false,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier
            .onClick(shape = RoundedCornerShape18dp, action = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button },
        shape = RoundedCornerShape18dp,
    ) {
        if (isWide) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(52.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BasicText(text = title, color = { c.textPrimary }, style = BodyLargeBold)
                    BasicText(text = status, color = { c.textMuted }, style = LabelLarge)
                }
            }
        } else {
            Column(
                modifier = Modifier.padding(start = 15.dp, top = 15.dp, end = 15.dp, bottom = 17.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Image(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(bottom = 7.dp)
                        .size(52.dp),
                )
                BasicText(text = title, color = { c.textPrimary }, style = BodyLargeBold)
                BasicText(text = status, color = { c.textMuted }, style = LabelLarge)
            }
        }
    }
}

@Composable
private fun mindfulnessStatus(summary: MindfulnessSummaryUiModel): String = if (summary.isEnabled) {
    stringResource(Res.string.practice_mindfulness_on, summary.intervalMinutes, summary.windowStart, summary.windowEnd)
} else {
    stringResource(Res.string.practice_mindfulness_off)
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PracticeContentPreview() {
    Theme {
        PracticeContent(
            state = PracticeState(
                isLoading = false,
                malaInProgress = MalaProgressUiModel(bead = 42, beadsPerRound = 108, round = 2),
                readingInProgress = ReadingProgressUiModel(contentId = "kinh_a_di_da", title = "Kinh A Di Đà", partIndex = 5, partCount = 7),
                todayStrikes = 54,
                todayBeads = 258,
                sutraCount = 14,
                mindfulness = MindfulnessSummaryUiModel(isEnabled = true, intervalMinutes = 30, windowStart = "07:00", windowEnd = "21:00"),
            ),
            onIntent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 1400, fontScale = 2f)
@Composable
private fun PracticeContentLargeFontPreview() {
    Theme {
        PracticeContent(state = PracticeState(isLoading = false, todayStrikes = 54, sutraCount = 14), onIntent = {})
    }
}
