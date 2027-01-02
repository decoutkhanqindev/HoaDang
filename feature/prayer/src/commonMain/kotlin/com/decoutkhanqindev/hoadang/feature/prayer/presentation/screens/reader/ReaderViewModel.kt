package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.launchNonCancellable
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.GetReadableUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReadingStateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.SaveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.SaveReadingPositionUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.core.ui.trackReadingSettingsChange
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadableHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReportExcerptUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ResumeUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.TypoReportUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.toUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderChromeState
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderIntent
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

class ReaderViewModel(
    contentType: String,
    private val contentId: String,
    private val getReadableUseCase: GetReadableUseCase,
    private val observeReadingStateUseCase: ObserveReadingStateUseCase,
    private val saveReadingPositionUseCase: SaveReadingPositionUseCase,
    private val observeReaderSettingsUseCase: ObserveReaderSettingsUseCase,
    private val saveReaderSettingsUseCase: SaveReaderSettingsUseCase,
    private val analytics: Analytics,
) : BaseViewModel<ReaderState, ReaderIntent, ReaderEffect>(ReaderState()) {
    private val type = ContentType.entries.firstOrNull { it.name.equals(contentType, ignoreCase = true) } ?: ContentType.SUTRA
    private var settingsJob: Job? = null
    private var loadJob: Job? = null
    private var saveJob: Job? = null
    private var pendingPosition: ReadingPositionUiModel? = null
    private var hasChangedSettings = false
    private var untrackedSettings: ReaderSettings? = null

    init {
        loadSettings()
        load()
    }

    override fun onIntent(intent: ReaderIntent) {
        when (intent) {
            is ReaderIntent.Reader -> onReaderIntent(intent)
            is ReaderIntent.Toc -> onTocIntent(intent)
            is ReaderIntent.More -> onMoreIntent(intent)
            ReaderIntent.Retry -> load()
            ReaderIntent.NavigateBack -> navigateBack()
        }
    }

    private fun onReaderIntent(intent: ReaderIntent.Reader) {
        when (intent) {
            ReaderIntent.Reader.ShowSettingsSheet -> updateReader { copy(showSettingsSheet = true) }
            ReaderIntent.Reader.DismissSettingsSheet -> dismissSettingsSheet()
            is ReaderIntent.Reader.ChangeFontStep -> changeSettings { copy(fontStep = intent.step.coerceIn(0, ReaderSettings.MAX_FONT_STEP)) }
            is ReaderIntent.Reader.SelectBackground -> changeSettings { copy(background = intent.background) }
            is ReaderIntent.Reader.SelectLineSpacing -> changeSettings { copy(lineSpacing = intent.lineSpacing) }
            is ReaderIntent.Reader.ToggleKeepScreenOn -> changeSettings { copy(isKeepScreenOn = intent.isEnabled) }
            is ReaderIntent.Reader.ChangePosition -> changePosition(intent.position)
            ReaderIntent.Reader.ContinueReading -> continueReading()
            ReaderIntent.Reader.ReadFromStart -> readFromStart()
            ReaderIntent.Reader.ClearScrollTarget -> updateReader { copy(scrollTarget = null) }
            ReaderIntent.Reader.PauseForBackground -> flushPosition()
        }
    }

    private fun onTocIntent(intent: ReaderIntent.Toc) {
        when (intent) {
            ReaderIntent.Toc.ShowToc -> updateState { copy(toc = toc.copy(showToc = true)) }
            ReaderIntent.Toc.DismissToc -> updateState { copy(toc = toc.copy(showToc = false)) }
            is ReaderIntent.Toc.SelectPart -> selectPart(intent.partIndex)
        }
    }

    private fun onMoreIntent(intent: ReaderIntent.More) {
        when (intent) {
            ReaderIntent.More.ShowMoreSheet -> updateState { copy(more = more.copy(showMoreSheet = true)) }
            ReaderIntent.More.DismissMoreSheet -> updateState { copy(more = more.copy(showMoreSheet = false)) }
            ReaderIntent.More.ShareCurrentParagraph -> shareCurrentParagraph()
            ReaderIntent.More.ShowReportSheet -> showReportSheet()
            ReaderIntent.More.DismissReportSheet -> updateState { copy(more = more.copy(showReportSheet = false)) }
            is ReaderIntent.More.ChangeReportNote -> updateState {
                copy(more = more.copy(reportNote = intent.text.take(TypoReportUiModel.MAX_NOTE_LENGTH)))
            }
            ReaderIntent.More.OpenReportEmail -> openReportEmail()
            ReaderIntent.More.OpenReportForm -> openReportForm()
            is ReaderIntent.More.ReportEmailResult -> reportResult(intent.isOpened, ReaderEffect.More.Message.NO_EMAIL_APP)
            is ReaderIntent.More.ReportFormResult -> reportResult(intent.isOpened, ReaderEffect.More.Message.FORM_UNAVAILABLE)
        }
    }

    private fun loadSettings() {
        settingsJob = viewModelScope.launch {
            val settings = observeReaderSettingsUseCase().first()
            if (!hasChangedSettings) updateReader { withSettings(settings) }
        }
    }

    private fun load() {
        loadJob?.cancel()
        updateState { copy(isLoading = true, hasError = false) }
        loadJob = viewModelScope.launch {
            getReadableUseCase(type, contentId)
                .onSuccess { readable ->
                    val parts = readable?.parts.orEmpty().mapIndexed { index, part -> part.toUiModel(index) }
                    if (readable == null || parts.isEmpty()) {
                        sendEffect(ReaderEffect.NavigateBack(isMissing = true))
                        return@onSuccess
                    }
                    if (type == ContentType.SUTRA) analytics.track(EVENT_SUTRA_OPEN, mapOf("sutra_id" to contentId))
                    val saved = observeReadingStateUseCase(type, contentId).first()
                    val resume = saved
                        ?.let { ReadingPositionUiModel.of(it.partIndex, it.offset) }
                        ?.takeUnless { it.isStart }
                        ?.let { position -> parts.getOrNull(position.partIndex)?.let { ResumeUiModel(position, it.title) } }
                    settingsJob?.join()
                    updateState {
                        copy(
                            isLoading = false,
                            header = ReadableHeaderUiModel(readable.title, readable.code, readable.contentVersion),
                            parts = parts,
                            reader = reader.copy(resume = resume),
                        )
                    }
                }
                .onFailure { e ->
                    log(tag).w(e) { "Readable $contentId could not be loaded" }
                    updateState { copy(isLoading = false, hasError = true) }
                }
        }
    }

    private fun changeSettings(transform: ReaderChromeState.() -> ReaderChromeState) {
        val before = state.value.reader
        val after = before.transform()
        if (after == before) return
        hasChangedSettings = true
        if (untrackedSettings == null) untrackedSettings = before.toSettings()
        updateReader { after }
        val settings = after.toSettings()
        viewModelScope.launch {
            saveReaderSettingsUseCase(settings).onFailure { e -> log(tag).w(e) { "Reader settings were not saved" } }
        }
    }

    private fun dismissSettingsSheet() {
        updateReader { copy(showSettingsSheet = false) }
        trackSettingsChange()
    }

    private fun trackSettingsChange() {
        val before = untrackedSettings ?: return
        untrackedSettings = null
        analytics.trackReadingSettingsChange(before, state.value.reader.toSettings())
    }

    private fun changePosition(position: ReadingPositionUiModel) {
        updateState { copy(position = position, reader = reader.copy(resume = null)) }
        pendingPosition = position
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(POSITION_SAVE_DELAY)
            flushPosition()
        }
    }

    private fun continueReading() {
        val resume = state.value.reader.resume ?: return
        updateReader { copy(resume = null, scrollTarget = resume.position) }
    }

    private fun readFromStart() {
        updateState {
            copy(
                position = ReadingPositionUiModel.START,
                reader = reader.copy(resume = null, scrollTarget = ReadingPositionUiModel.START),
            )
        }
        pendingPosition = ReadingPositionUiModel.START
        flushPosition()
    }

    private fun selectPart(partIndex: Int) {
        if (partIndex !in state.value.parts.indices) return
        updateState {
            copy(
                toc = toc.copy(showToc = false),
                reader = reader.copy(resume = null, scrollTarget = ReadingPositionUiModel.partStart(partIndex)),
            )
        }
    }

    private fun flushPosition() {
        saveJob?.cancel()
        saveJob = null
        val position = pendingPosition ?: return
        pendingPosition = null
        viewModelScope.launchNonCancellable {
            saveReadingPositionUseCase(type, contentId, position.partIndex, position.offset)
                .onFailure { e -> log(tag).w(e) { "Reading position was not saved" } }
        }
    }

    private fun shareCurrentParagraph() {
        updateState { copy(more = more.copy(showMoreSheet = false)) }
        val header = state.value.header ?: return
        val paragraph = currentParagraph() ?: return
        sendEffect(ReaderEffect.More.ShareCurrentParagraph(header.title, paragraph))
    }

    private fun showReportSheet() {
        val current = state.value
        val part = current.parts.getOrNull(current.position.partIndex)
        val excerpt = currentParagraph()?.let { paragraph ->
            ReportExcerptUiModel.of(part?.title.orEmpty(), current.position.paragraphIndex, paragraph)
        }
        updateState { copy(more = more.copy(showMoreSheet = false, showReportSheet = true, reportExcerpt = excerpt)) }
    }

    private fun openReportEmail() {
        report()?.let { sendEffect(ReaderEffect.More.OpenReportEmail(it)) }
    }

    private fun openReportForm() {
        report()?.formUrl?.let { sendEffect(ReaderEffect.More.OpenReportForm(it)) }
    }

    private fun report(): TypoReportUiModel? {
        val current = state.value
        val header = current.header ?: return null
        return TypoReportUiModel(
            code = header.code,
            contentVersion = header.contentVersion,
            excerpt = current.more.reportExcerpt,
            note = current.more.reportNote.trim(),
        )
    }

    private fun reportResult(isOpened: Boolean, failure: ReaderEffect.More.Message) {
        updateState { copy(more = more.copy(showReportSheet = false, reportNote = if (isOpened) "" else more.reportNote)) }
        if (isOpened) trackReport() else sendEffect(ReaderEffect.More.ShowMessage(failure))
    }

    private fun trackReport() {
        val contentVersion = state.value.header?.contentVersion ?: return
        analytics.track(EVENT_CONTENT_REPORT, mapOf("content_id" to contentId, "content_version" to contentVersion))
    }

    private fun currentParagraph(): String? {
        val current = state.value
        return current.parts.getOrNull(current.position.partIndex)?.paragraphs?.getOrNull(current.position.paragraphIndex)
    }

    private fun navigateBack() {
        flushPosition()
        sendEffect(ReaderEffect.NavigateBack(isMissing = false))
    }

    private fun updateReader(transform: ReaderChromeState.() -> ReaderChromeState) {
        updateState { copy(reader = reader.transform()) }
    }

    override fun onCleared() {
        flushPosition()
        trackSettingsChange()
        super.onCleared()
    }

    companion object {
        const val AWAKE_OWNER = "reader"
        const val EVENT_SUTRA_OPEN = "sutra_open"
        const val EVENT_CONTENT_REPORT = "content_report"
        val POSITION_SAVE_DELAY = 1.seconds
    }
}
