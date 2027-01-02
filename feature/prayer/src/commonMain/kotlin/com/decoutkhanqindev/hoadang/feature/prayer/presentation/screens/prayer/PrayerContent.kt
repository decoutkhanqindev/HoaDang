package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.decoutkhanqindev.hoadang.core.common.MotionLevel
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppFavoriteButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppFoldRow
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlass
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppGlassTint
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppIconButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppPaperBackdrop
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderError
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderLoading
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderMoreSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderPage
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderPart
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderResumeCard
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderSettingsSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReportTypoSheet
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTextButton
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastHost
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppTopBar
import com.decoutkhanqindev.hoadang.core.designsystem.components.animateReaderColor
import com.decoutkhanqindev.hoadang.core.designsystem.components.appBlurSource
import com.decoutkhanqindev.hoadang.core.designsystem.components.rememberAppToastState
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.bottomDivider
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.drawIcon
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.topDivider
import com.decoutkhanqindev.hoadang.core.designsystem.modifier.touchOutset
import com.decoutkhanqindev.hoadang.core.designsystem.motion.AppMotion
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_calendar_blank
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_dots_three_vertical
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_text_aa
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_user
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodyMedium
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmall
import com.decoutkhanqindev.hoadang.core.designsystem.theme.BodySmallSemiBold
import com.decoutkhanqindev.hoadang.core.designsystem.theme.CreamECE3CB
import com.decoutkhanqindev.hoadang.core.designsystem.theme.CreamECE3CBAlpha68
import com.decoutkhanqindev.hoadang.core.designsystem.theme.JadeA9C29A
import com.decoutkhanqindev.hoadang.core.designsystem.theme.HeadlineLarge
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LightAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.LocalMotionLevel
import com.decoutkhanqindev.hoadang.core.designsystem.theme.ReaderDarkAppColors
import com.decoutkhanqindev.hoadang.core.designsystem.theme.RoundedCornerShape16dp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.designsystem.theme.TitleLarge
import com.decoutkhanqindev.hoadang.core.ui.LocalTag
import com.decoutkhanqindev.hoadang.core.ui.datepicker.DatePickerSheet
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerBlockUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerParagraphUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.TypoReportUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerIntent
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerState
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_body
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_change_date
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_devotee_add
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_devotee_card
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_add
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_remove
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_fill_date
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_fill_lunar
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_missing_spoken
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_offering_item
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_offerings
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_resume_line
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_share
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_when_to_use
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_load_failed
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_more
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_retry
import com.decoutkhanqindev.hoadang.feature.prayer.resources.reader_settings
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_code_line
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_source_line
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res as DesignRes

@Composable
fun PrayerContent(
    state: PrayerState,
    onIntent: (PrayerIntent) -> Unit,
    modifier: Modifier = Modifier,
    toastState: AppToastState = rememberAppToastState(),
    listState: LazyListState = rememberLazyListState(),
) {
    val c = LocalAppColors.current
    val contentColor = c.textPrimary
    val header = state.header

    Box(modifier = modifier.fillMaxSize()) {
        AppPaperBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .appBlurSource(zIndex = 1f),
        ) {
            AppTopBar(
                title = "",
                onNavigateBack = { onIntent(PrayerIntent.NavigateBack) },
                contentColor = contentColor,
            ) {
                if (header != null) {
                    AppFavoriteButton(
                        isFavorite = state.isFavorite,
                        contentDescription = stringResource(
                            if (state.isFavorite) Res.string.prayer_favorite_remove else Res.string.prayer_favorite_add,
                            header.title,
                        ),
                        onToggle = { onIntent(PrayerIntent.ToggleFavorite) },
                        tint = contentColor,
                        iconSize = 24.dp,
                    )
                    AppIconButton(
                        icon = DesignRes.drawable.ic_text_aa,
                        contentDescription = stringResource(Res.string.reader_settings),
                        onClick = { onIntent(PrayerIntent.Reader.ShowSettingsSheet) },
                        tint = contentColor,
                    )
                    AppIconButton(
                        icon = DesignRes.drawable.ic_dots_three_vertical,
                        contentDescription = stringResource(Res.string.reader_more),
                        onClick = { onIntent(PrayerIntent.More.ShowMoreSheet) },
                        tint = contentColor,
                    )
                }
            }
            when {
                state.hasError -> AppReaderError(
                    text = stringResource(Res.string.reader_load_failed),
                    retryText = stringResource(Res.string.reader_retry),
                    onRetry = { onIntent(PrayerIntent.Retry) },
                )
                state.isLoading || header == null -> AppReaderLoading()
                else -> PrayerPage(state = state, header = header, onIntent = onIntent, listState = listState)
            }
        }
        PrayerSheets(state = state, onIntent = onIntent)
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
private fun PrayerPage(
    state: PrayerState,
    header: PrayerHeaderUiModel,
    onIntent: (PrayerIntent) -> Unit,
    listState: LazyListState,
) {
    val c = LocalAppColors.current
    val background = state.reader.background
    val fill = state.fill
    val textTarget = when (background) {
        AppReaderBackground.LIGHT -> c.textPrimary
        AppReaderBackground.IVORY -> c.readerText
        AppReaderBackground.DARK -> CreamECE3CB
    }
    val subTarget = when (background) {
        AppReaderBackground.LIGHT -> c.textMuted
        AppReaderBackground.IVORY -> c.readerSub
        AppReaderBackground.DARK -> CreamECE3CBAlpha68
    }
    val accentTarget = when (background) {
        AppReaderBackground.LIGHT, AppReaderBackground.IVORY -> c.primaryMain
        AppReaderBackground.DARK -> JadeA9C29A
    }
    val textColor by animateReaderColor(textTarget)
    val bodyColor by animateReaderColor(if (background == AppReaderBackground.LIGHT) c.textBody else textTarget)
    val subColor by animateReaderColor(subTarget)
    val accentColor by animateReaderColor(accentTarget)
    val deepColor = when (background) {
        AppReaderBackground.LIGHT, AppReaderBackground.IVORY -> c.primaryDeep
        AppReaderBackground.DARK -> CreamECE3CB
    }
    val relation = fill.relationLabel?.let { stringResource(it) }.orEmpty()
    val missingSpoken = stringResource(Res.string.prayer_missing_spoken)
    val parts = remember(fill.paragraphs, relation, missingSpoken) {
        listOf(
            AppReaderPart(
                id = "prayer",
                eyebrow = null,
                title = null,
                paragraphs = fill.paragraphs.map { it.toAnnotatedString(relation, missingSpoken) },
            ),
        )
    }
    val dateText = fill.dateText
    val solar = dateText?.solar.orEmpty()
    val dateLine = stringResource(Res.string.prayer_fill_date, solar)
    val dateLineStyled = remember(dateLine, solar, textTarget) {
        buildAnnotatedString {
            append(dateLine)
            val start = dateLine.lastIndexOf(solar)
            if (solar.isNotEmpty() && start >= 0) {
                addStyle(SpanStyle(color = textTarget, fontWeight = FontWeight.Bold), start, start + solar.length)
            }
        }
    }
    val lunarLine = dateText?.let { stringResource(Res.string.prayer_fill_lunar, it.lunarDay, it.lunarYear) }.orEmpty()
    val resume = state.reader.resume
    val resumeLine = resume?.let { stringResource(Res.string.prayer_resume_line, it.position.paragraphIndex + 1) }.orEmpty()
    val changeDateLabel = stringResource(Res.string.prayer_change_date)
    val devoteeCardLabel = stringResource(Res.string.prayer_devotee_card)
    val devoteeAddLabel = stringResource(Res.string.prayer_devotee_add)
    val whenToUseLabel = stringResource(Res.string.prayer_when_to_use)
    val offeringsLabel = stringResource(Res.string.prayer_offerings)
    val bodyLabel = stringResource(Res.string.prayer_body)
    val calendarIcon = painterResource(DesignRes.drawable.ic_calendar_blank)
    val userIcon = painterResource(DesignRes.drawable.ic_user)
    val paragraphCount = fill.paragraphs.size
    val currentOnIntent by rememberUpdatedState(onIntent)
    val tag = LocalTag.current
    val motionLevel = LocalMotionLevel.current
    val fade = remember { Animatable(1f) }
    val firstParagraphs = remember { fill.paragraphs }
    var isWhenExpanded by rememberSaveable { mutableStateOf(false) }
    var isOfferingsExpanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(listState, paragraphCount) {
        snapshotFlow { if (listState.isScrollInProgress) null else listState.prayerPosition(paragraphCount) }
            .filterNotNull()
            .distinctUntilChanged()
            .drop(1)
            .collectCatching(
                block = { currentOnIntent(PrayerIntent.Reader.ChangePosition(it)) },
                catch = { e -> log(tag).w(e) { "Prayer reading position was not tracked" } },
            )
    }

    LaunchedEffect(state.reader.scrollTarget, paragraphCount) {
        val target = state.reader.scrollTarget ?: return@LaunchedEffect
        if (target.isStart || paragraphCount == 0) {
            if (motionLevel == MotionLevel.MINIMAL) listState.scrollToItem(0) else listState.animateScrollToItem(0)
        } else {
            val item = 1 + target.paragraphIndex.coerceIn(0, paragraphCount - 1)
            listState.scrollToItem(item)
            val size = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == item }?.size ?: 0
            val offset = target.scrollOffset(size)
            if (offset > 0) listState.scrollToItem(item, offset)
        }
        currentOnIntent(PrayerIntent.Reader.ClearScrollTarget)
    }

    LaunchedEffect(fill.paragraphs) {
        if (fill.paragraphs === firstParagraphs || motionLevel == MotionLevel.MINIMAL) return@LaunchedEffect
        fade.snapTo(0.3f)
        fade.animateTo(1f, tween(AppMotion.DurationMillis.Quick))
    }

    AppReaderPage(
        parts = parts,
        fontStep = state.reader.fontStep,
        lineSpacing = state.reader.lineSpacing,
        background = background,
        progress = null,
        progressLabel = "",
        listState = listState,
        modifier = Modifier.graphicsLayer { alpha = fade.value },
        hasInnerFrame = true,
        header = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (resume != null) {
                    AppReaderResumeCard(
                        line = resumeLine,
                        onReadFromStart = { onIntent(PrayerIntent.Reader.ReadFromStart) },
                        onContinue = { onIntent(PrayerIntent.Reader.ContinueReading) },
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .touchOutset(horizontal = 4.dp),
                    )
                }
                BasicText(
                    text = header.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { heading() },
                    color = { textColor },
                    style = HeadlineLarge.copy(textAlign = TextAlign.Center),
                )
                if (header.categoryName.isNotEmpty()) {
                    BasicText(
                        text = header.categoryName,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .fillMaxWidth(),
                        color = { subColor },
                        style = BodySmallSemiBold.copy(textAlign = TextAlign.Center),
                    )
                }
                Row(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth()
                        .topDivider()
                        .bottomDivider(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(22.dp)
                            .drawIcon(calendarIcon) { accentColor },
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp, top = 11.dp, bottom = 11.dp),
                    ) {
                        BasicText(text = dateLineStyled, color = { bodyColor }, style = BodySmall)
                        BasicText(text = lunarLine, color = { bodyColor }, style = BodySmall)
                    }
                    AppTextButton(
                        text = changeDateLabel,
                        onClick = { onIntent(PrayerIntent.Fill.ShowDatePicker) },
                        color = accentTarget,
                    )
                }
                if (fill.showDevoteeCard) {
                    val devoteeCardColors = when (background) {
                        AppReaderBackground.LIGHT -> c
                        AppReaderBackground.IVORY -> LightAppColors
                        AppReaderBackground.DARK -> ReaderDarkAppColors
                    }
                    CompositionLocalProvider(LocalAppColors provides devoteeCardColors) {
                        AppGlass(
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape16dp,
                            tint = AppGlassTint.PRIMARY,
                            isBlurred = background != AppReaderBackground.DARK,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Spacer(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .drawIcon(userIcon) { accentColor },
                                )
                                BasicText(
                                    text = devoteeCardLabel,
                                    modifier = Modifier.weight(1f),
                                    color = { textColor },
                                    style = BodySmallSemiBold,
                                )
                                AppTextButton(
                                    text = devoteeAddLabel,
                                    onClick = { onIntent(PrayerIntent.Fill.NavigateToDevoteeInfo) },
                                    color = accentTarget,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (header.whenToUse.isNotBlank()) PrayerFold(
                    title = whenToUseLabel,
                    isExpanded = isWhenExpanded,
                    onToggle = { isWhenExpanded = !isWhenExpanded },
                    isAnimated = motionLevel != MotionLevel.MINIMAL,
                    textColor = textTarget,
                    subColor = subTarget,
                ) {
                    BasicText(
                        text = header.whenToUse,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                        color = { bodyColor },
                        style = BodyMedium,
                    )
                }
                if (header.offerings.isNotEmpty()) PrayerFold(
                    title = offeringsLabel,
                    isExpanded = isOfferingsExpanded,
                    onToggle = { isOfferingsExpanded = !isOfferingsExpanded },
                    isAnimated = motionLevel != MotionLevel.MINIMAL,
                    textColor = textTarget,
                    subColor = subTarget,
                ) {
                    Column(
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        header.offerings.forEach { offering ->
                            Column {
                                BasicText(text = stringResource(Res.string.prayer_offering_item, offering.text), color = { bodyColor }, style = BodyMedium)
                                if (offering.note != null) {
                                    BasicText(
                                        text = offering.note,
                                        modifier = Modifier.padding(start = 12.dp),
                                        color = { subColor },
                                        style = BodySmall,
                                    )
                                }
                            }
                        }
                    }
                }
                BasicText(
                    text = bodyLabel,
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 10.dp)
                        .fillMaxWidth()
                        .semantics { heading() },
                    color = { deepColor },
                    style = TitleLarge.copy(textAlign = TextAlign.Center),
                )
            }
        },
    )
}

@Composable
private fun PrayerFold(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    isAnimated: Boolean,
    textColor: Color,
    subColor: Color,
    content: @Composable () -> Unit,
) {
    val duration = if (isAnimated) AppMotion.DurationMillis.Base else 0

    Column(modifier = Modifier.fillMaxWidth()) {
        AppFoldRow(
            title = title,
            isExpanded = isExpanded,
            onToggle = onToggle,
            contentColor = textColor,
            mutedColor = subColor,
        )
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(tween(duration)) + fadeIn(tween(duration)),
            exit = shrinkVertically(tween(duration)) + fadeOut(tween(duration)),
        ) {
            content()
        }
    }
}

@Composable
private fun PrayerSheets(
    state: PrayerState,
    onIntent: (PrayerIntent) -> Unit,
) {
    val header = state.header
    val excerpt = state.more.reportExcerpt

    AppReaderSettingsSheet(
        isVisible = state.reader.showSettingsSheet,
        fontStep = state.reader.fontStep,
        background = state.reader.background,
        lineSpacing = state.reader.lineSpacing,
        isKeepScreenOn = state.reader.isKeepScreenOn,
        onFontStepChange = { onIntent(PrayerIntent.Reader.ChangeFontStep(it)) },
        onBackgroundSelect = { onIntent(PrayerIntent.Reader.SelectBackground(it)) },
        onLineSpacingSelect = { onIntent(PrayerIntent.Reader.SelectLineSpacing(it)) },
        onKeepScreenOnChange = { onIntent(PrayerIntent.Reader.ToggleKeepScreenOn(it)) },
        onDismiss = { onIntent(PrayerIntent.Reader.DismissSettingsSheet) },
    )
    DatePickerSheet(
        isVisible = state.fill.showDatePicker,
        picker = state.fill.picker,
        onModeChange = { onIntent(PrayerIntent.Fill.ChangePickerMode(it)) },
        onSelectDate = { onIntent(PrayerIntent.Fill.SelectPickerDate(it)) },
        onChangeMonth = { onIntent(PrayerIntent.Fill.ChangePickerMonth(it)) },
        onSelectToday = { onIntent(PrayerIntent.Fill.SelectPickerToday) },
        onConfirm = { onIntent(PrayerIntent.Fill.ConfirmPickerDate) },
        onDismiss = { onIntent(PrayerIntent.Fill.DismissDatePicker) },
    )
    AppReaderMoreSheet(
        isVisible = state.more.showMoreSheet,
        shareLabel = stringResource(Res.string.prayer_share),
        onShare = { onIntent(PrayerIntent.More.SharePrayerText) },
        onReport = { onIntent(PrayerIntent.More.ShowReportSheet) },
        onDismiss = { onIntent(PrayerIntent.More.DismissMoreSheet) },
    )
    AppReportTypoSheet(
        isVisible = state.more.showReportSheet,
        excerpt = excerpt?.excerpt.orEmpty(),
        sourceLine = excerpt?.let { stringResource(Res.string.report_source_line, it.partTitle, it.paragraphNumber) }.orEmpty(),
        note = state.more.reportNote,
        onNoteChange = { onIntent(PrayerIntent.More.ChangeReportNote(it)) },
        codeLine = header?.let { stringResource(Res.string.report_code_line, it.code, it.contentVersion) }.orEmpty(),
        onSendEmail = { onIntent(PrayerIntent.More.OpenReportEmail) },
        onSendForm = { onIntent(PrayerIntent.More.OpenReportForm) }.takeIf { TypoReportUiModel.HAS_FORM },
        onDismiss = { onIntent(PrayerIntent.More.DismissReportSheet) },
    )
}

private fun PrayerParagraphUiModel.toAnnotatedString(relation: String, missingSpoken: String): AnnotatedString =
    buildAnnotatedString {
        blocks.forEach { block ->
            when (block) {
                is PrayerBlockUiModel.Text -> append(block.text)
                is PrayerBlockUiModel.Fill -> mark("", block.text)
                PrayerBlockUiModel.Relation ->
                    if (relation.isEmpty()) mark(missingSpoken, PrayerParagraphUiModel.MISSING) else mark("", relation)
                PrayerBlockUiModel.Missing -> mark(missingSpoken, PrayerParagraphUiModel.MISSING)
            }
        }
    }

private fun AnnotatedString.Builder.mark(spoken: String, text: String) {
    pushStringAnnotation(AppReaderPart.MARK, spoken)
    append(text)
    pop()
}

private fun LazyListState.prayerPosition(paragraphCount: Int): ReadingPositionUiModel {
    val first = layoutInfo.visibleItemsInfo.firstOrNull { it.index == firstVisibleItemIndex }
        ?: return ReadingPositionUiModel.START
    val paragraphIndex = first.index - 1
    if (paragraphIndex < 0 || paragraphCount == 0) return ReadingPositionUiModel.START
    val fraction = if (first.size > 0) {
        (firstVisibleItemScrollOffset.toLong() * ReadingPositionUiModel.FRACTION_SCALE / first.size).toInt()
    } else {
        0
    }
    return ReadingPositionUiModel(
        partIndex = 0,
        paragraphIndex = paragraphIndex.coerceAtMost(paragraphCount - 1),
        fraction = fraction.coerceIn(0, ReadingPositionUiModel.FRACTION_SCALE - 1),
    )
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PrayerContentPreview() {
    Theme { PrayerContent(state = PrayerPreviewData.filled(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PrayerContentNoDevoteePreview() {
    Theme { PrayerContent(state = PrayerPreviewData.noDevotee(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PrayerContentIvoryPreview() {
    Theme { PrayerContent(state = PrayerPreviewData.filled(background = AppReaderBackground.IVORY), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PrayerContentDarkReaderPreview() {
    Theme { PrayerContent(state = PrayerPreviewData.filled(background = AppReaderBackground.DARK), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun PrayerContentResumePreview() {
    Theme { PrayerContent(state = PrayerPreviewData.resume(), onIntent = {}) }
}

@Preview(widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun PrayerContentLargeFontPreview() {
    Theme { PrayerContent(state = PrayerPreviewData.filled(fontStep = 4), onIntent = {}) }
}
