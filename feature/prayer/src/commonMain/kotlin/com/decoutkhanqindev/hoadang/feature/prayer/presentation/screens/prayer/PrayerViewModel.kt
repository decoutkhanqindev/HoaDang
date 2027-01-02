package com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer

import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.launchNonCancellable
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarMonth
import com.decoutkhanqindev.hoadang.core.domain.calendar.canChiName
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerFillContext
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetLunarMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayerCategoriesUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayerUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.prayer.GetPrayersByIdsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReadingStateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.SaveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.SaveReadingPositionUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ToggleFavoriteUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDevoteeInfoUseCase
import com.decoutkhanqindev.hoadang.core.ui.BaseViewModel
import com.decoutkhanqindev.hoadang.core.ui.datepicker.DatePickerModeValue
import com.decoutkhanqindev.hoadang.core.ui.datepicker.DatePickerUiModel
import com.decoutkhanqindev.hoadang.core.ui.datepicker.firstDayText
import com.decoutkhanqindev.hoadang.core.ui.datepicker.lastDay
import com.decoutkhanqindev.hoadang.core.ui.datepicker.lastDayText
import com.decoutkhanqindev.hoadang.core.ui.datepicker.toPickerCells
import com.decoutkhanqindev.hoadang.core.ui.datepicker.toPickerLunarMonths
import com.decoutkhanqindev.hoadang.core.ui.datepicker.withSelected
import com.decoutkhanqindev.hoadang.core.ui.trackReadingSettingsChange
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerArgs
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.relationLabel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.toHeaderUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.toParagraphs
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.toPrayerDateUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReportExcerptUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ResumeUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.TypoReportUiModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerEffect
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerFillState
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerIntent
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.state.PrayerState
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.state.ReaderChromeState
import com.decoutkhanqindev.hoadang.feature.prayer.resources.Res
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_added
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_failed
import com.decoutkhanqindev.hoadang.feature.prayer.resources.prayer_favorite_removed
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_form_unavailable
import com.decoutkhanqindev.hoadang.feature.prayer.resources.report_no_email_app
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

class PrayerViewModel(
    args: PrayerArgs,
    private val getPrayersByIdsUseCase: GetPrayersByIdsUseCase,
    private val getPrayerUseCase: GetPrayerUseCase,
    private val getPrayerCategoriesUseCase: GetPrayerCategoriesUseCase,
    private val getContentInfoUseCase: GetContentInfoUseCase,
    private val observeDevoteeInfoUseCase: ObserveDevoteeInfoUseCase,
    private val observeReadingStateUseCase: ObserveReadingStateUseCase,
    private val saveReadingPositionUseCase: SaveReadingPositionUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val observeReaderSettingsUseCase: ObserveReaderSettingsUseCase,
    private val saveReaderSettingsUseCase: SaveReaderSettingsUseCase,
    private val observeMonthGridUseCase: ObserveMonthGridUseCase,
    private val getLunarMonthGridUseCase: GetLunarMonthGridUseCase,
    private val analytics: Analytics,
    private val clock: Clock,
    private val timeZone: () -> TimeZone,
) : BaseViewModel<PrayerState, PrayerIntent, PrayerEffect>(PrayerState()) {
    private val prayerId = args.prayerId
    private val deceasedId = args.deceasedId
    private val source = args.source
    private var settingsJob: Job? = null
    private var loadJob: Job? = null
    private var fillJob: Job? = null
    private var saveJob: Job? = null
    private var pickerJob: Job? = null
    private var pickerLunarMonth: LunarMonth? = null
    private var isPickerGridReady = false
    private var devotee: DevoteeInfo? = null
    private var savedPosition: ReadingPositionUiModel? = null
    private var pendingPosition: ReadingPositionUiModel? = null
    private var hasOpened = false
    private var hasChangedSettings = false
    private var untrackedSettings: ReaderSettings? = null
    private var isTogglingFavorite = false

    init {
        val date = args.dateIso
            ?.let { iso -> runCatching { LocalDate.parse(iso) }.getOrNull() }
            ?.takeIf { it in MIN_DATE..MAX_DATE }
            ?: today()
        updateState { copy(fill = fill.copy(date = date, dateText = date.toPrayerDateUiModel())) }
        loadSettings()
        observeFavorite()
        load()
    }

    override fun onIntent(intent: PrayerIntent) {
        when (intent) {
            is PrayerIntent.Fill -> onFillIntent(intent)
            is PrayerIntent.Reader -> onReaderIntent(intent)
            is PrayerIntent.More -> onMoreIntent(intent)
            PrayerIntent.ToggleFavorite -> toggleFavorite()
            PrayerIntent.Retry -> load()
            PrayerIntent.NavigateBack -> navigateBack()
        }
    }

    private fun onFillIntent(intent: PrayerIntent.Fill) {
        when (intent) {
            PrayerIntent.Fill.ShowDatePicker -> showDatePicker()
            PrayerIntent.Fill.DismissDatePicker -> updateFill { copy(showDatePicker = false) }
            is PrayerIntent.Fill.ChangePickerMode -> changePickerMode(intent.isLunar)
            is PrayerIntent.Fill.ChangePickerMonth -> changePickerMonth(intent.offset)
            is PrayerIntent.Fill.SelectPickerDate -> if (isPickerGridReady) selectPickerDate(intent.date)
            PrayerIntent.Fill.SelectPickerToday -> selectPickerDate(today())
            PrayerIntent.Fill.ConfirmPickerDate -> confirmPickerDate()
            PrayerIntent.Fill.NavigateToDevoteeInfo -> sendEffect(PrayerEffect.Fill.NavigateToDevoteeInfo)
        }
    }

    private fun onReaderIntent(intent: PrayerIntent.Reader) {
        when (intent) {
            PrayerIntent.Reader.ShowSettingsSheet -> updateReader { copy(showSettingsSheet = true) }
            PrayerIntent.Reader.DismissSettingsSheet -> dismissSettingsSheet()
            is PrayerIntent.Reader.ChangeFontStep -> changeSettings { copy(fontStep = intent.step.coerceIn(0, ReaderSettings.MAX_FONT_STEP)) }
            is PrayerIntent.Reader.SelectBackground -> changeSettings { copy(background = intent.background) }
            is PrayerIntent.Reader.SelectLineSpacing -> changeSettings { copy(lineSpacing = intent.lineSpacing) }
            is PrayerIntent.Reader.ToggleKeepScreenOn -> changeSettings { copy(isKeepScreenOn = intent.isEnabled) }
            is PrayerIntent.Reader.ChangePosition -> changePosition(intent.position)
            PrayerIntent.Reader.ContinueReading -> continueReading()
            PrayerIntent.Reader.ReadFromStart -> readFromStart()
            PrayerIntent.Reader.ClearScrollTarget -> updateReader { copy(scrollTarget = null) }
            PrayerIntent.Reader.PauseForBackground -> flushPosition()
        }
    }

    private fun onMoreIntent(intent: PrayerIntent.More) {
        when (intent) {
            PrayerIntent.More.ShowMoreSheet -> updateState { copy(more = more.copy(showMoreSheet = true)) }
            PrayerIntent.More.DismissMoreSheet -> updateState { copy(more = more.copy(showMoreSheet = false)) }
            PrayerIntent.More.SharePrayerText -> sharePrayerText()
            PrayerIntent.More.ShowReportSheet -> showReportSheet()
            PrayerIntent.More.DismissReportSheet -> updateState { copy(more = more.copy(showReportSheet = false)) }
            is PrayerIntent.More.ChangeReportNote -> updateState {
                copy(more = more.copy(reportNote = intent.text.take(TypoReportUiModel.MAX_NOTE_LENGTH)))
            }
            PrayerIntent.More.OpenReportEmail -> report()?.let { sendEffect(PrayerEffect.More.OpenReportEmail(it)) }
            PrayerIntent.More.OpenReportForm -> report()?.formUrl?.let { sendEffect(PrayerEffect.More.OpenReportForm(it)) }
            is PrayerIntent.More.ReportEmailResult -> reportResult(intent.isOpened, Res.string.report_no_email_app)
            is PrayerIntent.More.ReportFormResult -> reportResult(intent.isOpened, Res.string.report_form_unavailable)
        }
    }

    private fun loadSettings() {
        settingsJob = viewModelScope.launch {
            suspendRunCatching { observeReaderSettingsUseCase().first() }
                .onSuccess { settings -> if (!hasChangedSettings) updateReader { withSettings(settings) } }
                .onFailure { e -> log(tag).w(e) { "Reader settings could not be read" } }
        }
    }

    private fun observeFavorite() {
        viewModelScope.launch {
            observeReadingStateUseCase(ContentType.PRAYER, prayerId)
                .map { it?.isFavorite == true }
                .distinctUntilChanged()
                .collectCatching(
                    block = { isFavorite -> if (!isTogglingFavorite) updateState { copy(isFavorite = isFavorite) } },
                    catch = { e -> log(tag).w(e) { "Favorite of $prayerId could not be observed" } },
                )
        }
    }

    private fun load() {
        loadJob?.cancel()
        fillJob?.cancel()
        updateState { copy(isLoading = true, hasError = false) }
        loadJob = viewModelScope.launch {
            val prayer = getPrayersByIdsUseCase(listOf(prayerId))
                .onFailure { e -> log(tag).w(e) { "Prayer $prayerId could not be loaded" } }
                .getOrElse {
                    updateState { copy(isLoading = false, hasError = true) }
                    return@launch
                }
                .firstOrNull()
            if (prayer == null) {
                sendEffect(PrayerEffect.NavigateBack(isMissing = true))
                return@launch
            }
            val categoryName = getPrayerCategoriesUseCase()
                .onFailure { e -> log(tag).w(e) { "Prayer categories could not be loaded" } }
                .getOrNull()
                ?.firstOrNull { it.id == prayer.categoryId }
                ?.name
                .orEmpty()
            val contentVersion = getContentInfoUseCase()
                .onFailure { e -> log(tag).w(e) { "Content info could not be loaded" } }
                .getOrNull()
                ?.contentVersion
                .orEmpty()
            updateState { copy(header = prayer.toHeaderUiModel(categoryName, contentVersion)) }
            if (!hasOpened) open()
            settingsJob?.join()
            observeDevoteeInfoUseCase().collectCatching(
                block = { info ->
                    devotee = info
                    fill()
                },
                catch = { e ->
                    log(tag).w(e) { "Devotee info could not be observed" }
                    fill()
                },
            )
        }
    }

    private suspend fun open() {
        val saved = suspendRunCatching { observeReadingStateUseCase(ContentType.PRAYER, prayerId).first() }
            .onFailure { e -> log(tag).w(e) { "Reading state of $prayerId could not be read" } }
            .getOrNull()
        savedPosition = saved?.let { ReadingPositionUiModel.of(it.partIndex, it.offset) }
        saveReadingPositionUseCase(ContentType.PRAYER, prayerId, saved?.partIndex ?: 0, saved?.offset ?: 0)
            .onFailure { e -> log(tag).w(e) { "Prayer $prayerId was not marked as opened" } }
        analytics.track(EVENT_PRAYER_VIEW, mapOf("prayer_id" to prayerId, "source" to source))
        hasOpened = true
    }

    private fun fill() {
        val date = state.value.fill.date ?: return
        val info = devotee
        fillJob?.cancel()
        fillJob = viewModelScope.launch {
            getPrayerUseCase(prayerId, PrayerFillContext(date, info?.fullName, info?.address, deceasedId))
                .onSuccess { filled ->
                    val paragraphs = filled.blocks.toParagraphs()
                    val resume = savedPosition
                        ?.takeUnless { it.isStart || it.paragraphIndex !in paragraphs.indices }
                        ?.let { ResumeUiModel(it, state.value.header?.title.orEmpty()) }
                    savedPosition = null
                    updateState {
                        copy(
                            isLoading = false,
                            fill = fill.copy(
                                paragraphs = paragraphs,
                                relationLabel = filled.blocks.relationLabel(),
                                showDevoteeCard = info?.fullName.isNullOrBlank(),
                            ),
                            reader = if (resume != null) reader.copy(resume = resume) else reader,
                        )
                    }
                }
                .onFailure { e ->
                    log(tag).w(e) { "Prayer $prayerId could not be filled" }
                    updateState { copy(isLoading = false, hasError = true) }
                }
        }
    }

    private fun toggleFavorite() {
        if (isTogglingFavorite || state.value.header == null) return
        val wasFavorite = state.value.isFavorite
        isTogglingFavorite = true
        updateState { copy(isFavorite = !wasFavorite) }
        viewModelScope.launch {
            toggleFavoriteUseCase(ContentType.PRAYER, prayerId)
                .onSuccess {
                    sendEffect(
                        PrayerEffect.ShowMessage(
                            if (wasFavorite) Res.string.prayer_favorite_removed else Res.string.prayer_favorite_added,
                        ),
                    )
                }
                .onFailure { e ->
                    log(tag).w(e) { "Favorite of $prayerId could not be toggled" }
                    updateState { copy(isFavorite = wasFavorite) }
                    sendEffect(PrayerEffect.ShowMessage(Res.string.prayer_favorite_failed))
                }
            isTogglingFavorite = false
        }
    }

    private fun showDatePicker() {
        val date = state.value.fill.date ?: return
        updateFill { copy(showDatePicker = true, picker = DatePickerUiModel().withSelected(date)) }
        displaySolarMonth(date.year, date.month.number)
    }

    private fun changePickerMode(isLunar: Boolean) {
        val selected = state.value.fill.picker.selected ?: return
        if (isLunar) displayLunarMonth(selected) else displaySolarMonth(selected.year, selected.month.number)
    }

    private fun changePickerMonth(offset: Int) {
        val picker = state.value.fill.picker
        if (offset < 0 && !picker.isPreviousEnabled || offset > 0 && !picker.isNextEnabled) return
        when (picker.mode) {
            DatePickerModeValue.SOLAR -> {
                val month = LocalDate(picker.displayYear, picker.displayMonth, 1).plus(offset, DateTimeUnit.MONTH)
                displaySolarMonth(month.year, month.month.number)
            }
            DatePickerModeValue.LUNAR -> {
                val current = pickerLunarMonth ?: return
                val date = if (offset > 0) {
                    current.lastDay().plus(1, DateTimeUnit.DAY)
                } else {
                    current.firstDay.minus(1, DateTimeUnit.DAY)
                }
                displayLunarMonth(date)
            }
        }
    }

    private fun selectPickerDate(date: LocalDate) {
        if (date !in MIN_DATE..MAX_DATE) return
        val picker = state.value.fill.picker
        updateFill { copy(picker = this.picker.withSelected(date)) }
        if (picker.cells.any { it.date == date && it.isInMonth }) return
        when (picker.mode) {
            DatePickerModeValue.SOLAR -> displaySolarMonth(date.year, date.month.number)
            DatePickerModeValue.LUNAR -> displayLunarMonth(date)
        }
    }

    private fun confirmPickerDate() {
        val selected = state.value.fill.picker.selected
        updateFill { copy(showDatePicker = false) }
        if (selected == null || selected == state.value.fill.date) return
        updateFill { copy(date = selected, dateText = selected.toPrayerDateUiModel()) }
        if (state.value.header != null) fill()
    }

    private fun displaySolarMonth(year: Int, month: Int) {
        pickerJob?.cancel()
        isPickerGridReady = false
        val first = LocalDate(year, month, 1)
        updateFill {
            copy(
                picker = picker.copy(
                    mode = DatePickerModeValue.SOLAR,
                    displayYear = year,
                    displayMonth = month,
                    isLeapMonth = false,
                    isPreviousEnabled = first > MIN_DATE,
                    isNextEnabled = first.plus(1, DateTimeUnit.MONTH) <= MAX_DATE,
                ),
            )
        }
        pickerJob = viewModelScope.launch {
            observeMonthGridUseCase(year, month, today()).collectCatching(
                block = { grid ->
                    isPickerGridReady = true
                    updateFill { copy(picker = picker.copy(cells = grid.toPickerCells(), lunarMonths = grid.toPickerLunarMonths())) }
                },
                catch = { e -> log(tag).w(e) { "Observe month $year-$month failed" } },
            )
        }
    }

    private fun displayLunarMonth(date: LocalDate) {
        pickerJob?.cancel()
        isPickerGridReady = false
        pickerLunarMonth = null
        updateFill { copy(picker = picker.copy(mode = DatePickerModeValue.LUNAR)) }
        pickerJob = viewModelScope.launch {
            getLunarMonthGridUseCase(date)
                .onSuccess { grid ->
                    isPickerGridReady = true
                    val month = grid.month
                    pickerLunarMonth = month
                    updateFill {
                        copy(
                            picker = picker.copy(
                                mode = DatePickerModeValue.LUNAR,
                                displayYear = month.year,
                                displayMonth = month.month,
                                isLeapMonth = month.isLeapMonth,
                                lunarYearName = canChiName(LunarCalendar.yearCanChi(month.year)),
                                firstDayText = month.firstDayText(),
                                lastDayText = month.lastDayText(),
                                cells = grid.toPickerCells(),
                                isPreviousEnabled = month.firstDay > MIN_DATE,
                                isNextEnabled = month.lastDay() < MAX_DATE,
                            ),
                        )
                    }
                }
                .onFailure { e -> log(tag).w(e) { "Read lunar month of $date failed" } }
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

    private fun flushPosition() {
        saveJob?.cancel()
        saveJob = null
        val position = pendingPosition ?: return
        pendingPosition = null
        viewModelScope.launchNonCancellable {
            saveReadingPositionUseCase(ContentType.PRAYER, prayerId, position.partIndex, position.offset)
                .onFailure { e -> log(tag).w(e) { "Reading position was not saved" } }
        }
    }

    private fun sharePrayerText() {
        updateState { copy(more = more.copy(showMoreSheet = false)) }
        val current = state.value
        val header = current.header ?: return
        if (current.fill.paragraphs.isEmpty()) return
        sendEffect(PrayerEffect.More.SharePrayerText(header.title, current.fill.paragraphs, current.fill.relationLabel))
    }

    private fun showReportSheet() {
        val current = state.value
        val index = current.position.paragraphIndex
        val excerpt = current.fill.paragraphs.getOrNull(index)?.let { paragraph ->
            ReportExcerptUiModel.of(current.header?.title.orEmpty(), index, paragraph.templateText())
        }
        updateState { copy(more = more.copy(showMoreSheet = false, showReportSheet = true, reportExcerpt = excerpt)) }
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

    private fun reportResult(isOpened: Boolean, failure: StringResource) {
        updateState { copy(more = more.copy(showReportSheet = false, reportNote = if (isOpened) "" else more.reportNote)) }
        if (isOpened) trackReport() else sendEffect(PrayerEffect.ShowMessage(failure))
    }

    private fun trackReport() {
        val contentVersion = state.value.header?.contentVersion ?: return
        analytics.track(EVENT_CONTENT_REPORT, mapOf("content_id" to prayerId, "content_version" to contentVersion))
    }

    private fun navigateBack() {
        flushPosition()
        sendEffect(PrayerEffect.NavigateBack(isMissing = false))
    }

    private fun today(): LocalDate = clock.now().toLocalDateTime(timeZone()).date

    private fun updateFill(transform: PrayerFillState.() -> PrayerFillState) {
        updateState { copy(fill = fill.transform()) }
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
        const val AWAKE_OWNER = "prayer"
        const val EVENT_PRAYER_VIEW = "prayer_view"
        const val EVENT_CONTENT_REPORT = "content_report"
        val POSITION_SAVE_DELAY = 1.seconds
        val MIN_DATE = LocalDate(1900, 1, 31)
        val MAX_DATE = LocalDate(2100, 12, 31)
    }
}
