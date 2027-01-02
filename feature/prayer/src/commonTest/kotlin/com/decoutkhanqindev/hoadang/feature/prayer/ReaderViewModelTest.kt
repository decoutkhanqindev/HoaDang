package com.decoutkhanqindev.hoadang.feature.prayer

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderLineSpacing
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderBackground
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderLineSpacing
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReportExcerptUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ResumeUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.TypoReportUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.ReaderViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderIntent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ReaderViewModelTest {
    private fun readerTest(
        readingStates: FakeReadingStateRepository = FakeReadingStateRepository(),
        settings: FakeReaderSettingsRepository = FakeReaderSettingsRepository(),
        contentId: String = SUTRA_ID,
        analytics: FakeAnalytics = FakeAnalytics(),
        block: suspend TestScope.(ReaderViewModel, List<ReaderEffect>) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val viewModel = readerViewModel(readingStates = readingStates, settings = settings, contentId = contentId, analytics = analytics)
            val effects = mutableListOf<ReaderEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.toList(effects) }
            try {
                runCurrent()
                block(viewModel, effects)
            } finally {
                viewModel.viewModelScope.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun savedAt(partIndex: Int, offset: Int) = FakeReadingStateRepository().apply {
        states.value = mapOf(SUTRA_ID to ReadingState(ContentType.SUTRA, SUTRA_ID, partIndex, offset, isFavorite = false, lastOpenedAt = null))
    }

    @Test
    fun `an unread sutra opens at the start with its parts and no resume card`() = readerTest { viewModel, _ ->
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals("Kinh A Di Đà", state.header?.title)
        assertEquals(SUTRA_CODE, state.header?.code)
        assertEquals(CONTENT_VERSION, state.header?.contentVersion)
        assertEquals(listOf("Đoạn một", "Đoạn hai"), state.parts[0].paragraphs)
        assertEquals(listOf("Đoạn ba", LONG_PARAGRAPH, "Đoạn năm"), state.parts[1].paragraphs)
        assertEquals(ReadingPositionUiModel.START, state.position)
        assertNull(state.reader.resume)
    }

    @Test
    fun `the page waits for the reader settings so it never opens on the wrong background`() {
        val settings = FakeReaderSettingsRepository(ReaderSettings(background = ReaderBackground.DARK), loadDelayMillis = 200)
        readerTest(settings = settings) { viewModel, _ ->
            assertTrue(viewModel.state.value.isLoading)
            advanceTimeBy(200)
            runCurrent()
            assertFalse(viewModel.state.value.isLoading)
            assertEquals(AppReaderBackground.DARK, viewModel.state.value.reader.background)
        }
    }

    @Test
    fun `a missing sutra goes back with a message`() = readerTest(contentId = "khong_co") { _, effects ->
        assertEquals(listOf<ReaderEffect>(ReaderEffect.NavigateBack(isMissing = true)), effects)
    }

    @Test
    fun `F08-3 reader settings apply at once and are saved and open the next sutra the same way`() {
        val settings = FakeReaderSettingsRepository()
        readerTest(settings = settings) { viewModel, _ ->
            viewModel.onIntent(ReaderIntent.Reader.ChangeFontStep(4))
            viewModel.onIntent(ReaderIntent.Reader.SelectBackground(AppReaderBackground.DARK))
            viewModel.onIntent(ReaderIntent.Reader.SelectLineSpacing(AppReaderLineSpacing.EXTRA_WIDE))
            viewModel.onIntent(ReaderIntent.Reader.ToggleKeepScreenOn(isEnabled = false))
            val reader = viewModel.state.value.reader
            assertEquals(4, reader.fontStep)
            assertEquals(AppReaderBackground.DARK, reader.background)
            assertEquals(AppReaderLineSpacing.EXTRA_WIDE, reader.lineSpacing)
            assertFalse(reader.isKeepScreenOn)
            runCurrent()
        }
        val expected = ReaderSettings(fontStep = 4, background = ReaderBackground.DARK, lineSpacing = ReaderLineSpacing.EXTRA_WIDE, isKeepScreenOn = false)
        assertEquals(expected, settings.settings.value)
        readerTest(settings = settings) { viewModel, _ ->
            assertEquals(expected, viewModel.state.value.reader.toSettings())
        }
    }

    @Test
    fun `font steps beyond the range stop at the ends`() = readerTest { viewModel, _ ->
        viewModel.onIntent(ReaderIntent.Reader.ChangeFontStep(9))
        assertEquals(ReaderSettings.MAX_FONT_STEP, viewModel.state.value.reader.fontStep)
        viewModel.onIntent(ReaderIntent.Reader.ChangeFontStep(-1))
        assertEquals(0, viewModel.state.value.reader.fontStep)
    }

    @Test
    fun `F08-4 a sutra read halfway offers to continue at the saved paragraph`() = readerTest(readingStates = savedAt(1, 12_500)) { viewModel, _ ->
        val saved = ReadingPositionUiModel(partIndex = 1, paragraphIndex = 1, fraction = 2_500)
        assertEquals(ResumeUiModel(saved, "Chánh kinh"), viewModel.state.value.reader.resume)
        viewModel.onIntent(ReaderIntent.Reader.ContinueReading)
        assertNull(viewModel.state.value.reader.resume)
        assertEquals(saved, viewModel.state.value.reader.scrollTarget)
        viewModel.onIntent(ReaderIntent.Reader.ClearScrollTarget)
        assertNull(viewModel.state.value.reader.scrollTarget)
    }

    @Test
    fun `F08-4 reading from the start clears the saved position at once`() {
        val readingStates = savedAt(1, 12_500)
        readerTest(readingStates = readingStates) { viewModel, _ ->
            viewModel.onIntent(ReaderIntent.Reader.ReadFromStart)
            runCurrent()
            assertNull(viewModel.state.value.reader.resume)
            assertEquals(ReadingPositionUiModel.START, viewModel.state.value.reader.scrollTarget)
            assertEquals(listOf(0 to 0), readingStates.saved)
        }
    }

    @Test
    fun `F08-4 scrolling while the card shows hides it and saves the new place after a pause`() {
        val readingStates = savedAt(1, 12_500)
        readerTest(readingStates = readingStates) { viewModel, _ ->
            val first = ReadingPositionUiModel(partIndex = 0, paragraphIndex = 1, fraction = 300)
            val last = ReadingPositionUiModel(partIndex = 2, paragraphIndex = 0, fraction = 4_000)
            viewModel.onIntent(ReaderIntent.Reader.ChangePosition(first))
            assertNull(viewModel.state.value.reader.resume)
            advanceTimeBy(ReaderViewModel.POSITION_SAVE_DELAY / 2)
            viewModel.onIntent(ReaderIntent.Reader.ChangePosition(last))
            advanceTimeBy(ReaderViewModel.POSITION_SAVE_DELAY / 2)
            runCurrent()
            assertTrue(readingStates.saved.isEmpty())
            advanceTimeBy(ReaderViewModel.POSITION_SAVE_DELAY)
            runCurrent()
            assertEquals(listOf(2 to 4_000), readingStates.saved)
            assertEquals(last, viewModel.state.value.position)
        }
    }

    @Test
    fun `leaving or pausing saves the pending place without waiting`() {
        val readingStates = FakeReadingStateRepository()
        readerTest(readingStates = readingStates) { viewModel, effects ->
            viewModel.onIntent(ReaderIntent.Reader.ChangePosition(ReadingPositionUiModel(1, 2, 0)))
            viewModel.onIntent(ReaderIntent.Reader.PauseForBackground)
            runCurrent()
            assertEquals(listOf(1 to 20_000), readingStates.saved)
            viewModel.onIntent(ReaderIntent.Reader.ChangePosition(ReadingPositionUiModel(2, 0, 100)))
            viewModel.onIntent(ReaderIntent.NavigateBack)
            runCurrent()
            assertEquals(listOf(1 to 20_000, 2 to 100), readingStates.saved)
            assertEquals(listOf<ReaderEffect>(ReaderEffect.NavigateBack(isMissing = false)), effects)
        }
    }

    @Test
    fun `picking a part in the contents scrolls to its start and closes the sheet`() = readerTest { viewModel, _ ->
        viewModel.onIntent(ReaderIntent.Toc.ShowToc)
        viewModel.onIntent(ReaderIntent.Toc.SelectPart(2))
        assertFalse(viewModel.state.value.toc.showToc)
        assertEquals(ReadingPositionUiModel.partStart(2), viewModel.state.value.reader.scrollTarget)
        viewModel.onIntent(ReaderIntent.Toc.SelectPart(7))
        assertEquals(ReadingPositionUiModel.partStart(2), viewModel.state.value.reader.scrollTarget)
    }

    @Test
    fun `sharing sends the paragraph at the top of the view`() = readerTest { viewModel, effects ->
        viewModel.onIntent(ReaderIntent.Reader.ChangePosition(ReadingPositionUiModel(1, 2, 0)))
        viewModel.onIntent(ReaderIntent.More.ShowMoreSheet)
        viewModel.onIntent(ReaderIntent.More.ShareCurrentParagraph)
        assertFalse(viewModel.state.value.more.showMoreSheet)
        assertEquals(listOf<ReaderEffect>(ReaderEffect.More.ShareCurrentParagraph("Kinh A Di Đà", "Đoạn năm")), effects)
    }

    @Test
    fun `F08-5 a typo report by email carries the code and content version and excerpt and note`() = readerTest { viewModel, effects ->
        viewModel.onIntent(ReaderIntent.Reader.ChangePosition(ReadingPositionUiModel(1, 1, 5_000)))
        viewModel.onIntent(ReaderIntent.More.ShowReportSheet)
        viewModel.onIntent(ReaderIntent.More.ChangeReportNote("  Sai chữ Phật  "))
        viewModel.onIntent(ReaderIntent.More.OpenReportEmail)
        val excerpt = ReportExcerptUiModel.of("Chánh kinh", 1, LONG_PARAGRAPH)
        assertEquals(2, excerpt.paragraphNumber)
        assertTrue(excerpt.excerpt.length <= ReportExcerptUiModel.MAX_LENGTH)
        assertTrue(LONG_PARAGRAPH.endsWith(excerpt.excerpt.removePrefix("…")))
        assertTrue(excerpt.excerpt.startsWith("…"))
        assertEquals(
            listOf<ReaderEffect>(ReaderEffect.More.OpenReportEmail(TypoReportUiModel(SUTRA_CODE, CONTENT_VERSION, excerpt, "Sai chữ Phật"))),
            effects,
        )
        viewModel.onIntent(ReaderIntent.More.ReportEmailResult(isOpened = true))
        assertFalse(viewModel.state.value.more.showReportSheet)
        assertEquals("", viewModel.state.value.more.reportNote)
    }

    @Test
    fun `F08-5 the report form link carries only the code and content version`() = readerTest { viewModel, effects ->
        viewModel.onIntent(ReaderIntent.More.ShowReportSheet)
        viewModel.onIntent(ReaderIntent.More.ChangeReportNote("ghi chú riêng"))
        viewModel.onIntent(ReaderIntent.More.OpenReportForm)
        val expected = "${TypoReportUiModel.FORM_URL}?code=$SUTRA_CODE&version=$CONTENT_VERSION".takeIf { TypoReportUiModel.HAS_FORM }
        assertEquals(listOfNotNull(expected), effects.map { (it as ReaderEffect.More.OpenReportForm).url })
    }

    @Test
    fun `a report that cannot be opened closes the sheet and keeps the note and shows a message`() = readerTest { viewModel, effects ->
        viewModel.onIntent(ReaderIntent.More.ShowReportSheet)
        viewModel.onIntent(ReaderIntent.More.ChangeReportNote("x".repeat(600)))
        assertEquals(TypoReportUiModel.MAX_NOTE_LENGTH, viewModel.state.value.more.reportNote.length)
        viewModel.onIntent(ReaderIntent.More.ReportEmailResult(isOpened = false))
        viewModel.onIntent(ReaderIntent.More.ReportFormResult(isOpened = false))
        assertFalse(viewModel.state.value.more.showReportSheet)
        assertEquals(TypoReportUiModel.MAX_NOTE_LENGTH, viewModel.state.value.more.reportNote.length)
        assertEquals(
            listOf<ReaderEffect>(
                ReaderEffect.More.ShowMessage(ReaderEffect.More.Message.NO_EMAIL_APP),
                ReaderEffect.More.ShowMessage(ReaderEffect.More.Message.FORM_UNAVAILABLE),
            ),
            effects,
        )
    }

    @Test
    fun `opening a sutra is sent once with its id and a missing one is not`() {
        val analytics = FakeAnalytics()
        readerTest(analytics = analytics) { _, _ -> }
        readerTest(contentId = "khong_co", analytics = analytics) { _, _ -> }

        assertEquals(listOf(ReaderViewModel.EVENT_SUTRA_OPEN to mapOf<String, Any?>("sutra_id" to SUTRA_ID)), analytics.events)
    }

    @Test
    fun `closing the settings sheet sends only what ended up different`() {
        val analytics = FakeAnalytics()
        readerTest(analytics = analytics) { viewModel, _ ->
            analytics.events.clear()
            viewModel.onIntent(ReaderIntent.Reader.ShowSettingsSheet)
            viewModel.onIntent(ReaderIntent.Reader.ChangeFontStep(3))
            viewModel.onIntent(ReaderIntent.Reader.ChangeFontStep(4))
            viewModel.onIntent(ReaderIntent.Reader.ToggleKeepScreenOn(isEnabled = false))
            viewModel.onIntent(ReaderIntent.Reader.ToggleKeepScreenOn(isEnabled = true))
            assertTrue(analytics.events.isEmpty())
            viewModel.onIntent(ReaderIntent.Reader.DismissSettingsSheet)
            viewModel.onIntent(ReaderIntent.Reader.DismissSettingsSheet)

            assertEquals(
                listOf("reading_settings_change" to mapOf<String, Any?>("setting" to "font_step", "value" to 4)),
                analytics.events,
            )
        }
    }

    @Test
    fun `a report is sent without the note and only when the mail app or form opened`() {
        val analytics = FakeAnalytics()
        readerTest(analytics = analytics) { viewModel, _ ->
            analytics.events.clear()
            viewModel.onIntent(ReaderIntent.More.ShowReportSheet)
            viewModel.onIntent(ReaderIntent.More.ChangeReportNote("ghi chú riêng"))
            viewModel.onIntent(ReaderIntent.More.ReportFormResult(isOpened = false))
            assertTrue(analytics.events.isEmpty())
            viewModel.onIntent(ReaderIntent.More.ReportEmailResult(isOpened = true))

            assertEquals(
                listOf(
                    ReaderViewModel.EVENT_CONTENT_REPORT to mapOf<String, Any?>("content_id" to SUTRA_ID, "content_version" to CONTENT_VERSION),
                ),
                analytics.events,
            )
        }
    }
}
