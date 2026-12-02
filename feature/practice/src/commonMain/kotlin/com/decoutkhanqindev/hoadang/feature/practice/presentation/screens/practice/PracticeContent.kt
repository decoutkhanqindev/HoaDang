package com.decoutkhanqindev.hoadang.feature.practice.presentation.screens.practice

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppSectionLabel
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.onClick
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyLargeBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LabelLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape20dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape4dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LocalBottomBarInset
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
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
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_bell
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_incense
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_mala
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_mo
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_sutra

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
        LotusBackdrop(
            spot = LotusSpot(redX = 214.dp, redY = 96.dp, redSize = 200.dp, blueX = (-120).dp, blueY = 566.dp, blueSize = 250.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f)
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 16.dp, top = 58.dp, end = 16.dp, bottom = 24.dp + bottomBarInset),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            InProgressSection(mala = state.malaInProgress, reading = state.readingInProgress, onIntent = onIntent)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PracticeCard(
                    icon = DesignRes.drawable.ic_hd_mo,
                    title = stringResource(Res.string.practice_instrument),
                    status = if (state.todayStrikes > 0) {
                        stringResource(Res.string.practice_today_strikes, state.todayStrikes)
                    } else {
                        stringResource(Res.string.practice_instrument_empty)
                    },
                    onClick = { onIntent(PracticeIntent.NavigateToInstrument) },
                    modifier = Modifier.weight(1f),
                )
                PracticeCard(
                    icon = DesignRes.drawable.ic_hd_mala,
                    title = stringResource(Res.string.practice_mala),
                    status = if (state.todayBeads > 0) {
                        stringResource(Res.string.practice_today_beads, state.todayBeads)
                    } else {
                        stringResource(Res.string.practice_mala_empty)
                    },
                    onClick = { onIntent(PracticeIntent.NavigateToMala) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PracticeCard(
                    icon = DesignRes.drawable.ic_hd_sutra,
                    title = stringResource(Res.string.practice_sutras),
                    status = stringResource(Res.string.practice_sutra_count, state.sutraCount),
                    onClick = { onIntent(PracticeIntent.NavigateToSutras) },
                    modifier = Modifier.weight(1f),
                )
                PracticeCard(
                    icon = DesignRes.drawable.ic_hd_incense,
                    title = stringResource(Res.string.practice_meditation),
                    status = stringResource(Res.string.practice_meditation_status),
                    onClick = { onIntent(PracticeIntent.NavigateToMeditation) },
                    modifier = Modifier.weight(1f),
                )
            }
            PracticeCard(
                icon = DesignRes.drawable.ic_hd_bell,
                title = stringResource(Res.string.practice_mindfulness),
                status = mindfulnessStatus(state.mindfulness),
                onClick = { onIntent(PracticeIntent.NavigateToMindfulnessBell) },
                modifier = Modifier.fillMaxWidth(),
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
    AppSectionLabel(text = stringResource(Res.string.practice_in_progress), modifier = Modifier.padding(start = 4.dp))
    AppGlass(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape20dp) {
        Column {
            if (mala != null) {
                AppRow(
                    title = stringResource(Res.string.practice_mala),
                    subtitle = stringResource(Res.string.practice_mala_paused, mala.bead, mala.beadsPerRound, mala.round),
                    icon = DesignRes.drawable.ic_hd_mala,
                    hasDivider = reading != null,
                    modifier = Modifier.onClick { onIntent(PracticeIntent.NavigateToMala) },
                )
            }
            if (reading != null) {
                AppRow(
                    title = reading.title,
                    subtitle = stringResource(Res.string.practice_reading_part, reading.partIndex, reading.partCount),
                    icon = DesignRes.drawable.ic_hd_sutra,
                    hasDivider = false,
                    modifier = Modifier.onClick { onIntent(PracticeIntent.NavigateToReader(reading.contentId)) },
                )
            }
        }
    }
}

@Composable
private fun PracticeCard(
    icon: DrawableResource,
    title: String,
    status: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = modifier
            .onClick(shape = RoundedCornerShape16dp, action = onClick)
            .semantics(mergeDescendants = true) { role = Role.Button },
        shape = RoundedCornerShape16dp,
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(c.accentRed),
        )
        Spacer(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 1.dp)
                .size(8.dp)
                .background(c.glassOpaque, RoundedCornerShape4dp),
        )
        Column(
            modifier = Modifier.padding(start = 14.dp, top = 18.dp, end = 14.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                colorFilter = ColorFilter.tint(c.primaryMain),
            )
            BasicText(text = title, color = { c.textPrimary }, style = BodyLargeBold, modifier = Modifier.padding(top = 4.dp))
            BasicText(text = status, color = { c.textMuted }, style = LabelLarge)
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
    Theme(isDark = false) {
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

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PracticeContentEmptyDarkPreview() {
    Theme(isDark = true) {
        PracticeContent(state = PracticeState(isLoading = false, sutraCount = 14), onIntent = {})
    }
}

@Preview(widthDp = 360, heightDp = 1400, fontScale = 2f)
@Composable
private fun PracticeContentLargeFontPreview() {
    Theme(isDark = false) {
        PracticeContent(state = PracticeState(isLoading = false, todayStrikes = 54, sutraCount = 14), onIntent = {})
    }
}
