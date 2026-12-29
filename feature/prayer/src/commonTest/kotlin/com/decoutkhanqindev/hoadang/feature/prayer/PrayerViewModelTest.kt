package com.decoutkhanqindev.hoadang.feature.prayer

import com.decoutkhanqindev.hoadang.core.designsystem.components.AppReaderBackground
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderBackground
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerBlockUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerOfferingUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerParagraphUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.PrayerViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerIntent
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_added
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_removed
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class PrayerViewModelTest {
    private fun lunarFill(viewModel: PrayerViewModel) =
        viewModel.state.value.fill.paragraphs[1].blocks.filterIsInstance<PrayerBlockUiModel.Fill>().first().text

    @Test
    fun `the prayer opens on today with the header and the devotee fields marked missing`() {
        viewModelTest({ prayerViewModel() }) { viewModel, _ ->
            val state = viewModel.state.value
            assertFalse(state.isLoading)
            assertEquals("Văn khấn mùng 1", state.header?.title)
            assertEquals("Mùng 1 và rằm", state.header?.categoryName)
            assertEquals(CONTENT_VERSION, state.header?.contentVersion)
            assertEquals(listOf(PrayerOfferingUiModel("Lễ vật mẫu", "Ghi chú mẫu")), state.header?.offerings)
            assertEquals(LocalDate(2026, 12, 8), state.fill.date)
            assertEquals("8/12/2026", state.fill.dateText?.solar)
            assertEquals(
                listOf(
                    PrayerParagraphUiModel(listOf(PrayerBlockUiModel.Text("Mở đầu mẫu."))),
                    PrayerParagraphUiModel(
                        listOf(
                            PrayerBlockUiModel.Text("Ngày "),
                            PrayerBlockUiModel.Fill(lunarFill(viewModel)),
                            PrayerBlockUiModel.Text(", người "),
                            PrayerBlockUiModel.Missing,
                            PrayerBlockUiModel.Text(" ở "),
                            PrayerBlockUiModel.Missing,
                            PrayerBlockUiModel.Text("."),
                        ),
                    ),
                    PrayerParagraphUiModel(listOf(PrayerBlockUiModel.Text("Kết mẫu."))),
                ),
                state.fill.paragraphs,
            )
            assertTrue(state.fill.showDevoteeCard)
            assertNull(state.reader.resume)
        }
    }

    @Test
    fun `the page waits for the reader settings so it never opens on the wrong background`() {
        val settings = FakeReaderSettingsRepository(ReaderSettings(background = ReaderBackground.DARK), loadDelayMillis = 200)
        viewModelTest({ prayerViewModel(settings = settings) }) { viewModel, _ ->
            assertTrue(viewModel.state.value.isLoading)
            advanceTimeBy(200)
            runCurrent()
            assertFalse(viewModel.state.value.isLoading)
            assertEquals(AppReaderBackground.DARK, viewModel.state.value.reader.background)
        }
    }

    @Test
    fun `F07-10 changing the date to 23-12-2026 fills the lunar date of that day`() {
        viewModelTest({ prayerViewModel() }) { viewModel, _ ->
            viewModel.onIntent(PrayerIntent.Fill.ShowDatePicker)
            runCurrent()
            assertTrue(viewModel.state.value.fill.showDatePicker)
            advanceTimeBy(100)
            runCurrent()
            viewModel.onIntent(PrayerIntent.Fill.SelectPickerDate(LocalDate(2026, 12, 23)))
            viewModel.onIntent(PrayerIntent.Fill.ConfirmPickerDate)
            runCurrent()
            val fill = viewModel.state.value.fill
            assertFalse(fill.showDatePicker)
            assertEquals(LocalDate(2026, 12, 23), fill.date)
            assertEquals("23/12/2026", fill.dateText?.solar)
            assertEquals("rằm tháng 11", fill.dateText?.lunarDay)
            assertEquals("Bính Ngọ", fill.dateText?.lunarYear)
            assertEquals("rằm tháng 11 năm Bính Ngọ", lunarFill(viewModel))
        }
    }

    @Test
    fun `a date from the caller is used and an invalid or out of range date falls back to today`() {
        viewModelTest({ prayerViewModel(dateIso = "2026-12-23") }) { viewModel, _ ->
            assertEquals("rằm tháng 11 năm Bính Ngọ", lunarFill(viewModel))
        }
        listOf("hom-nay", "2200-01-01").forEach { iso ->
            viewModelTest({ prayerViewModel(dateIso = iso) }) { viewModel, _ ->
                assertEquals(LocalDate(2026, 12, 8), viewModel.state.value.fill.date)
            }
        }
    }

    @Test
    fun `F07-11 saving the devotee info refills the prayer and hides the devotee card`() {
        val devotee = FakeDevoteeSettingsRepository()
        viewModelTest({ prayerViewModel(devotee = devotee) }) { viewModel, _ ->
            assertTrue(viewModel.state.value.fill.showDevoteeCard)
            viewModel.onIntent(PrayerIntent.Fill.NavigateToDevoteeInfo)
            devotee.info.value = DevoteeInfo("Nguyễn Văn A", "Hà Nội")
            runCurrent()
            val fill = viewModel.state.value.fill
            assertFalse(fill.showDevoteeCard)
            assertEquals(
                listOf(PrayerBlockUiModel.Fill("Nguyễn Văn A"), PrayerBlockUiModel.Fill("Hà Nội")),
                fill.paragraphs[1].blocks.filterIsInstance<PrayerBlockUiModel.Fill>().drop(1),
            )
        }
    }

    @Test
    fun `F07-12 opening the prayer tracks prayer_view with its source and marks it as opened`() {
        val analytics = FakeAnalytics()
        val readingStates = FakeReadingStateRepository()
        viewModelTest({ prayerViewModel(readingStates = readingStates, analytics = analytics, source = "search") }) { viewModel, _ ->
            assertEquals(
                listOf(PrayerViewModel.EVENT_PRAYER_VIEW to mapOf<String, Any?>("prayer_id" to FILL_PRAYER_ID, "source" to "search")),
                analytics.events,
            )
            assertEquals(listOf(0 to 0), readingStates.saved)
            viewModel.onIntent(PrayerIntent.Retry)
            runCurrent()
            assertEquals(1, analytics.events.size)
        }
    }

    @Test
    fun `a missing prayer goes back with a message`() {
        viewModelTest({ prayerViewModel(prayerId = "khong_co") }) { _, effects ->
            assertEquals(listOf<PrayerEffect>(PrayerEffect.NavigateBack(isMissing = true)), effects)
        }
    }

    @Test
    fun `toggling the favorite flips the heart with a message each time`() {
        viewModelTest({ prayerViewModel() }) { viewModel, effects ->
            viewModel.onIntent(PrayerIntent.ToggleFavorite)
            runCurrent()
            assertTrue(viewModel.state.value.isFavorite)
            viewModel.onIntent(PrayerIntent.ToggleFavorite)
            runCurrent()
            assertFalse(viewModel.state.value.isFavorite)
            assertEquals(
                listOf<PrayerEffect>(
                    PrayerEffect.ShowMessage(Res.string.prayer_favorite_added),
                    PrayerEffect.ShowMessage(Res.string.prayer_favorite_removed),
                ),
                effects,
            )
        }
    }

    @Test
    fun `sharing sends the filled paragraphs and closes the more sheet`() {
        viewModelTest({ prayerViewModel() }) { viewModel, effects ->
            viewModel.onIntent(PrayerIntent.More.ShowMoreSheet)
            viewModel.onIntent(PrayerIntent.More.SharePrayerText)
            val state = viewModel.state.value
            assertFalse(state.more.showMoreSheet)
            assertEquals(
                listOf<PrayerEffect>(PrayerEffect.More.SharePrayerText("Văn khấn mùng 1", state.fill.paragraphs, null)),
                effects,
            )
        }
    }

    @Test
    fun `the typo report excerpt keeps the template without the devotee info`() {
        val devotee = FakeDevoteeSettingsRepository(DevoteeInfo("Nguyễn Văn A", "Hà Nội"))
        viewModelTest({ prayerViewModel(devotee = devotee) }) { viewModel, _ ->
            viewModel.onIntent(PrayerIntent.Reader.ChangePosition(ReadingPositionUiModel(0, 1, 0)))
            viewModel.onIntent(PrayerIntent.More.ShowReportSheet)
            val excerpt = viewModel.state.value.more.reportExcerpt
            assertEquals("Ngày …, người … ở ….", excerpt?.excerpt)
            assertEquals(2, excerpt?.paragraphNumber)
        }
    }

    @Test
    fun `a saved position offers to continue and the new position is saved after a pause`() {
        val readingStates = FakeReadingStateRepository().apply {
            states.value = mapOf(
                FILL_PRAYER_ID to ReadingState(ContentType.PRAYER, FILL_PRAYER_ID, 0, 2 * ReadingPositionUiModel.FRACTION_SCALE, isFavorite = false, lastOpenedAt = null),
            )
        }
        viewModelTest({ prayerViewModel(readingStates = readingStates) }) { viewModel, _ ->
            assertEquals(ReadingPositionUiModel(0, 2, 0), viewModel.state.value.reader.resume?.position)
            viewModel.onIntent(PrayerIntent.Reader.ContinueReading)
            assertEquals(ReadingPositionUiModel(0, 2, 0), viewModel.state.value.reader.scrollTarget)
            assertNull(viewModel.state.value.reader.resume)
            viewModel.onIntent(PrayerIntent.Reader.ChangePosition(ReadingPositionUiModel(0, 1, 0)))
            advanceTimeBy(PrayerViewModel.POSITION_SAVE_DELAY)
            runCurrent()
            assertEquals(0 to ReadingPositionUiModel.FRACTION_SCALE, readingStates.saved.last())
        }
    }

    @Test
    fun `selecting date while grid is pending does not change selected`() {
        val (viewModel, calendar) = prayerViewModelWithCalendar()
        calendar.lunarMonthGridDelay = 1000
        viewModelTest({ viewModel }) { viewModel, _ ->
            viewModel.onIntent(PrayerIntent.Fill.ShowDatePicker)
            runCurrent()
            viewModel.onIntent(PrayerIntent.Fill.ChangePickerMode(isLunar = true))
            viewModel.onIntent(PrayerIntent.Fill.ChangePickerMonth(1))
            val beforeSelected = viewModel.state.value.fill.picker.selected
            viewModel.onIntent(PrayerIntent.Fill.SelectPickerDate(LocalDate(2026, 11, 15)))
            assertEquals(beforeSelected, viewModel.state.value.fill.picker.selected)
        }
    }

    @Test
    fun `selecting date after grid is ready changes selected`() {
        viewModelTest({ prayerViewModel() }) { viewModel, _ ->
            viewModel.onIntent(PrayerIntent.Fill.ShowDatePicker)
            runCurrent()
            viewModel.onIntent(PrayerIntent.Fill.ChangePickerMode(isLunar = true))
            viewModel.onIntent(PrayerIntent.Fill.ChangePickerMonth(1))
            advanceTimeBy(100)
            runCurrent()
            viewModel.onIntent(PrayerIntent.Fill.SelectPickerDate(LocalDate(2026, 12, 23)))
            assertEquals(LocalDate(2026, 12, 23), viewModel.state.value.fill.picker.selected)
        }
    }

    @Test
    fun `SelectPickerToday works even when grid is not ready`() {
        val (viewModel, calendar) = prayerViewModelWithCalendar()
        calendar.lunarMonthGridDelay = 1000
        viewModelTest({ viewModel }) { viewModel, _ ->
            viewModel.onIntent(PrayerIntent.Fill.ShowDatePicker)
            runCurrent()
            viewModel.onIntent(PrayerIntent.Fill.ChangePickerMode(isLunar = true))
            viewModel.onIntent(PrayerIntent.Fill.SelectPickerToday)
            assertEquals(LocalDate(2026, 12, 8), viewModel.state.value.fill.picker.selected)
        }
    }

    @Test
    fun `reading settings and a report are sent without the note or the devotee`() {
        val analytics = FakeAnalytics()
        val devotee = FakeDevoteeSettingsRepository(DevoteeInfo("Nguyễn Văn A", "Hà Nội"))
        viewModelTest({ prayerViewModel(analytics = analytics, devotee = devotee) }) { viewModel, _ ->
            analytics.events.clear()
            viewModel.onIntent(PrayerIntent.Reader.ShowSettingsSheet)
            viewModel.onIntent(PrayerIntent.Reader.SelectBackground(AppReaderBackground.DARK))
            viewModel.onIntent(PrayerIntent.Reader.DismissSettingsSheet)
            viewModel.onIntent(PrayerIntent.More.ShowReportSheet)
            viewModel.onIntent(PrayerIntent.More.ChangeReportNote("ghi chú riêng"))
            viewModel.onIntent(PrayerIntent.More.ReportFormResult(isOpened = false))
            viewModel.onIntent(PrayerIntent.More.ReportEmailResult(isOpened = true))

            assertEquals(
                listOf(
                    "reading_settings_change" to mapOf<String, Any?>("setting" to "background", "value" to "dark"),
                    PrayerViewModel.EVENT_CONTENT_REPORT to
                        mapOf<String, Any?>("content_id" to FILL_PRAYER_ID, "content_version" to CONTENT_VERSION),
                ),
                analytics.events,
            )
        }
    }
}
