package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPrimaryButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderMoreSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderPage
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderPart
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderSettingsSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReportTypoSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_bookmark_simple
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_dots_three_vertical
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_list_bullets
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_text_aa
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMediumSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperEFE6D2Alpha90
import com.decoutkhanqindev.hoadang.core.designsystem.theme.PaperF7F1E2Alpha90
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape18dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerTopShape22dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.LotusBackdrop
import com.decoutkhanqindev.hoadang.core.ui.LotusSpot
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReaderIndex
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ResumeUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.components.TocSheet
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderIntent
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderState
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_load_failed
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_more
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_part_eyebrow
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_part_progress
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_resume_continue
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_resume_from_start
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_resume_line
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_retry
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_settings
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_share_paragraph
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_toc
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_code_line
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_source_line
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun ReaderContent(
    state: ReaderState,
    onIntent: (ReaderIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    listState: LazyListState = rememberLazyListState(),
) {
    val c = LocalAppColors.current
    val background = state.reader.background
    val contentColor = when (background) {
        AppReaderBackground.LIGHT -> c.textPrimary
        AppReaderBackground.IVORY -> c.readerText
        AppReaderBackground.DARK -> c.nightText
    }
    val title = state.header?.title.orEmpty()

    Box(modifier = modifier.fillMaxSize()) {
        ReaderBackdrop(background = background)
        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = title,
                onNavigateBack = { onIntent(ReaderIntent.NavigateBack) },
                contentColor = contentColor,
            ) {
                if (state.parts.size >= 2) {
                    AppIconButton(
                        icon = DesignRes.drawable.ic_list_bullets,
                        contentDescription = stringResource(Res.string.reader_toc),
                        onClick = { onIntent(ReaderIntent.Toc.ShowToc) },
                        tint = contentColor,
                    )
                }
                if (state.header != null) {
                    AppIconButton(
                        icon = DesignRes.drawable.ic_text_aa,
                        contentDescription = stringResource(Res.string.reader_settings),
                        onClick = { onIntent(ReaderIntent.Reader.ShowSettingsSheet) },
                        tint = contentColor,
                    )
                    AppIconButton(
                        icon = DesignRes.drawable.ic_dots_three_vertical,
                        contentDescription = stringResource(Res.string.reader_more),
                        onClick = { onIntent(ReaderIntent.More.ShowMoreSheet) },
                        tint = contentColor,
                    )
                }
            }
            when {
                state.hasError -> ErrorPage(onRetry = { onIntent(ReaderIntent.Retry) })
                state.isLoading -> LoadingPage()
                else -> ReaderPage(state = state, onIntent = onIntent, listState = listState)
            }
        }
        ReaderSheets(state = state, onIntent = onIntent)
        AppToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(16.dp),
        )
    }
}

@Composable
private fun ReaderBackdrop(background: AppReaderBackground) {
    val c = LocalAppColors.current

    LotusBackdrop(
        spot = LotusSpot(
            redX = 250.dp,
            redY = 200.dp,
            redSize = 200.dp,
            blueX = (-120).dp,
            blueY = 560.dp,
            blueSize = 180.dp,
        ),
    )
    when (background) {
        AppReaderBackground.LIGHT -> Unit
        AppReaderBackground.IVORY -> Spacer(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(0f to PaperEFE6D2Alpha90, 1f to PaperF7F1E2Alpha90)),
        )
        AppReaderBackground.DARK -> Spacer(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.radialGradient(0f to c.nightGlow, 1f to c.nightGround, radius = 900f)),
        )
    }
}

@Composable
private fun ReaderPage(
    state: ReaderState,
    onIntent: (ReaderIntent) -> Unit,
    listState: LazyListState,
) {
    val title = state.header?.title.orEmpty()
    val parts = state.parts
    val resume = state.reader.resume
    val headerCount = if (resume != null) 1 else 0
    val index = remember(parts) { ReaderIndex(parts.map { it.paragraphs.size }) }
    val eyebrows = if (parts.size >= 2) {
        parts.map { stringResource(Res.string.reader_part_eyebrow, it.index + 1, parts.size, title.uppercase()) }
    } else {
        parts.map { null }
    }
    val pageParts = remember(parts, eyebrows) {
        parts.map { part ->
            AppReaderPart(
                id = "part${part.index}",
                eyebrow = eyebrows[part.index],
                title = part.title,
                paragraphs = part.paragraphs.map { AnnotatedString(it) },
            )
        }
    }
    val latestHeaderCount by rememberUpdatedState(headerCount)
    val currentOnIntent by rememberUpdatedState(onIntent)
    val tag = LocalTag.current
    val currentPart by remember(listState, index) {
        derivedStateOf { listState.readingPosition(index, latestHeaderCount).partIndex }
    }
    val motionLevel = LocalMotionLevel.current
    val progressLabel = if (parts.size >= 2) {
        stringResource(Res.string.reader_part_progress, currentPart + 1, parts.size)
    } else {
        ""
    }

    LaunchedEffect(listState, index, headerCount) {
        snapshotFlow {
            if (listState.isScrollInProgress) null else listState.readingPosition(index, headerCount)
        }
            .filterNotNull()
            .distinctUntilChanged()
            .drop(1)
            .collectCatching(
                block = { currentOnIntent(ReaderIntent.Reader.ChangePosition(it)) },
                catch = { e -> log(tag).w(e) { "Reading position was not tracked" } },
            )
    }

    LaunchedEffect(state.reader.scrollTarget, index) {
        val target = state.reader.scrollTarget ?: return@LaunchedEffect
        val item = latestHeaderCount + index.itemIndexOf(target)
        if (target.isPartStart && motionLevel != MotionLevel.MINIMAL) {
            listState.animateScrollToItem(item)
        } else {
            listState.scrollToItem(item)
            val size = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == item }?.size ?: 0
            val offset = target.scrollOffset(size)
            if (offset > 0) listState.scrollToItem(item, offset)
        }
        currentOnIntent(ReaderIntent.Reader.ClearScrollTarget)
    }

    AppReaderPage(
        parts = pageParts,
        fontStep = state.reader.fontStep,
        lineSpacing = state.reader.lineSpacing,
        background = state.reader.background,
        progress = { index.progress(listState.readingPosition(index, latestHeaderCount)) },
        progressLabel = progressLabel,
        listState = listState,
        header = if (resume != null) {
            {
                ResumeCard(
                    resume = resume,
                    onReadFromStart = { onIntent(ReaderIntent.Reader.ReadFromStart) },
                    onContinue = { onIntent(ReaderIntent.Reader.ContinueReading) },
                )
            }
        } else {
            null
        },
    )
}

private fun LazyListState.readingPosition(index: ReaderIndex, headerCount: Int): ReadingPositionUiModel {
    val first = layoutInfo.visibleItemsInfo.firstOrNull() ?: return ReadingPositionUiModel.START
    return index.positionAt(first.index - headerCount, firstVisibleItemScrollOffset, first.size)
}

@Composable
private fun ResumeCard(
    resume: ResumeUiModel,
    onReadFromStart: () -> Unit,
    onContinue: () -> Unit,
) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = Modifier
            .padding(bottom = 18.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape18dp,
        tint = AppGlassTint.PRIMARY,
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 14.dp, bottom = 12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(
                    painter = painterResource(DesignRes.drawable.ic_bookmark_simple),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(22.dp)
                        .clearAndSetSemantics {},
                    colorFilter = ColorFilter.tint(c.primaryMain),
                )
                BasicText(
                    text = stringResource(Res.string.reader_resume_line, resume.position.partIndex + 1, resume.partTitle),
                    modifier = Modifier.weight(1f),
                    color = { c.textPrimary },
                    style = BodyMediumSemiBold,
                )
            }
            Row(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppTextButton(
                    text = stringResource(Res.string.reader_resume_from_start),
                    onClick = onReadFromStart,
                    color = c.textBody,
                )
                AppPrimaryButton(
                    text = stringResource(Res.string.reader_resume_continue),
                    onClick = onContinue,
                    modifier = Modifier.width(112.dp),
                    height = 40.dp,
                )
            }
        }
    }
}

@Composable
private fun LoadingPage() {
    val c = LocalAppColors.current
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(300)
        isVisible = true
    }

    if (isVisible) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp)
                .background(c.glass40, RoundedCornerTopShape22dp)
                .padding(22.dp)
                .clearAndSetSemantics {},
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(
                modifier = Modifier
                    .width(180.dp)
                    .height(26.dp)
                    .background(c.glass72, RoundedCornerShape18dp),
            )
            repeat(5) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .background(c.glass72, RoundedCornerShape18dp),
                )
            }
        }
    }
}

@Composable
private fun ErrorPage(onRetry: () -> Unit) {
    val c = LocalAppColors.current

    AppGlass(
        modifier = Modifier
            .padding(start = 16.dp, top = 26.dp, end = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape18dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                text = stringResource(Res.string.reader_load_failed),
                color = { c.textPrimary },
                style = BodyMediumSemiBold,
            )
            AppTextButton(text = stringResource(Res.string.reader_retry), onClick = onRetry)
        }
    }
}

@Composable
private fun ReaderSheets(
    state: ReaderState,
    onIntent: (ReaderIntent) -> Unit,
) {
    val header = state.header
    val excerpt = state.more.reportExcerpt

    AppReaderSettingsSheet(
        isVisible = state.reader.showSettingsSheet,
        fontStep = state.reader.fontStep,
        background = state.reader.background,
        lineSpacing = state.reader.lineSpacing,
        isKeepScreenOn = state.reader.isKeepScreenOn,
        onFontStepChange = { onIntent(ReaderIntent.Reader.ChangeFontStep(it)) },
        onBackgroundSelect = { onIntent(ReaderIntent.Reader.SelectBackground(it)) },
        onLineSpacingSelect = { onIntent(ReaderIntent.Reader.SelectLineSpacing(it)) },
        onKeepScreenOnChange = { onIntent(ReaderIntent.Reader.ToggleKeepScreenOn(it)) },
        onDismiss = { onIntent(ReaderIntent.Reader.DismissSettingsSheet) },
    )
    TocSheet(
        isVisible = state.toc.showToc,
        title = header?.title.orEmpty(),
        partTitles = remember(state.parts) { state.parts.map { it.title } },
        currentPartIndex = state.position.partIndex,
        onSelectPart = { onIntent(ReaderIntent.Toc.SelectPart(it)) },
        onDismiss = { onIntent(ReaderIntent.Toc.DismissToc) },
    )
    AppReaderMoreSheet(
        isVisible = state.more.showMoreSheet,
        shareLabel = stringResource(Res.string.reader_share_paragraph),
        onShare = { onIntent(ReaderIntent.More.ShareCurrentParagraph) },
        onReport = { onIntent(ReaderIntent.More.ShowReportSheet) },
        onDismiss = { onIntent(ReaderIntent.More.DismissMoreSheet) },
    )
    AppReportTypoSheet(
        isVisible = state.more.showReportSheet,
        excerpt = excerpt?.excerpt.orEmpty(),
        sourceLine = excerpt?.let { stringResource(Res.string.report_source_line, it.partTitle, it.paragraphNumber) }.orEmpty(),
        note = state.more.reportNote,
        onNoteChange = { onIntent(ReaderIntent.More.ChangeReportNote(it)) },
        codeLine = header?.let { stringResource(Res.string.report_code_line, it.code, it.contentVersion) }.orEmpty(),
        onSendEmail = { onIntent(ReaderIntent.More.OpenReportEmail) },
        onSendForm = { onIntent(ReaderIntent.More.OpenReportForm) },
        onDismiss = { onIntent(ReaderIntent.More.DismissReportSheet) },
    )
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun ReaderContentPreview() {
    Theme { ReaderContent(state = ReaderPreviewData.reading(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun ReaderContentIvoryPreview() {
    Theme { ReaderContent(state = ReaderPreviewData.reading(background = AppReaderBackground.IVORY), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun ReaderContentDarkPreview() {
    Theme { ReaderContent(state = ReaderPreviewData.reading(background = AppReaderBackground.DARK), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun ReaderContentResumePreview() {
    Theme { ReaderContent(state = ReaderPreviewData.resume(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun ReaderContentSettingsPreview() {
    Theme { ReaderContent(state = ReaderPreviewData.settings(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun ReaderContentTocPreview() {
    Theme { ReaderContent(state = ReaderPreviewData.toc(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun ReaderContentReportPreview() {
    Theme { ReaderContent(state = ReaderPreviewData.report(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun ReaderContentLargeFontPreview() {
    Theme { ReaderContent(state = ReaderPreviewData.reading(fontStep = 4), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun ReaderContentDarkThemePreview() {
    Theme(isDark = true) { ReaderContent(state = ReaderPreviewData.reading(), onIntent = {}) }
}
