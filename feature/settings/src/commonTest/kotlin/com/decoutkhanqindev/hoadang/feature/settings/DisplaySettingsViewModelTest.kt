package com.decoutkhanqindev.hoadang.feature.settings

import com.decoutkhanqindev.hoadang.core.domain.model.DisplaySettings
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderBackground
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderLineSpacing
import com.decoutkhanqindev.hoadang.core.domain.model.ReaderSettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.ObserveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reading.SaveReaderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDisplaySettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.SaveDisplaySettingsUseCase
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.InterestValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.MiniLeafUiModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.ReaderBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.ThemeModeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.DisplaySettingsViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state.DisplaySettingsEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.displaysettings.state.DisplaySettingsIntent
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Clock
import kotlin.time.Instant

class DisplaySettingsViewModelTest {
    private class Subject(
        val viewModel: DisplaySettingsViewModel,
        val display: FakeDisplaySettingsRepository,
        val reader: FakeReaderSettingsRepository,
        val effects: List<DisplaySettingsEffect>,
    )

    private fun displayTest(
        settings: DisplaySettings = DisplaySettings(fontLevel = "large", themeMode = "dark", interest = "practice"),
        reader: ReaderSettings = ReaderSettings(),
        block: suspend TestScope.(Subject) -> Unit,
    ) {
        val display = FakeDisplaySettingsRepository(settings)
        val readerRepository = FakeReaderSettingsRepository(reader)
        viewModelTest(
            create = {
                DisplaySettingsViewModel(
                    observeDisplaySettingsUseCase = ObserveDisplaySettingsUseCase(display),
                    saveDisplaySettingsUseCase = SaveDisplaySettingsUseCase(display),
                    observeReaderSettingsUseCase = ObserveReaderSettingsUseCase(readerRepository),
                    saveReaderSettingsUseCase = SaveReaderSettingsUseCase(readerRepository),
                    getCalendarDayUseCase = GetCalendarDayUseCase(FakeCalendarRepository(), FakeContentRepository()),
                    clock = FixedClock(LocalDateTime.parse("2026-12-08T10:00").toInstant(TimeZone.UTC)),
                    timeZone = { TimeZone.UTC },
                )
            },
            effects = { it.effect },
        ) { viewModel, effects -> block(Subject(viewModel, display, readerRepository, effects)) }
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `stored ids map to the selected options`() = displayTest { subject ->
        assertEquals(FontLevelValue.LARGE, subject.state.fontLevel)
        assertEquals(ThemeModeValue.DARK, subject.state.themeMode)
        assertEquals(InterestValue.PRACTICE, subject.state.interest)
        assertEquals(ReaderBackgroundValue.LIGHT, subject.state.readerBackground)
    }

    @Test
    fun `unknown ids fall back to the defaults`() = displayTest(
        settings = DisplaySettings(fontLevel = "huge", themeMode = "neon", interest = "all"),
    ) { subject ->
        assertEquals(FontLevelValue.NORMAL, subject.state.fontLevel)
        assertEquals(ThemeModeValue.SYSTEM, subject.state.themeMode)
        assertEquals(InterestValue.BOTH, subject.state.interest)
    }

    @Test
    fun `F12-3 picking very large saves xlarge and keeps theme and interest`() = displayTest { subject ->
        subject.viewModel.onIntent(DisplaySettingsIntent.SelectFontLevel(FontLevelValue.XLARGE))
        runCurrent()

        assertEquals(DisplaySettings(fontLevel = "xlarge", themeMode = "dark", interest = "practice"), subject.display.state.value)
        assertEquals(FontLevelValue.XLARGE, subject.state.fontLevel)
    }

    @Test
    fun `F12-3 picking dark then calendar first saves each choice`() = displayTest(
        settings = DisplaySettings(fontLevel = "normal", themeMode = "system", interest = "both"),
    ) { subject ->
        subject.viewModel.onIntent(DisplaySettingsIntent.SelectThemeMode(ThemeModeValue.DARK))
        runCurrent()
        subject.viewModel.onIntent(DisplaySettingsIntent.SelectInterest(InterestValue.CALENDAR))
        runCurrent()

        assertEquals(DisplaySettings(fontLevel = "normal", themeMode = "dark", interest = "calendar"), subject.display.state.value)
    }

    @Test
    fun `changing the reader background keeps the other reader settings`() = displayTest(
        reader = ReaderSettings(fontStep = 4, lineSpacing = ReaderLineSpacing.NORMAL, isKeepScreenOn = false),
    ) { subject ->
        subject.viewModel.onIntent(DisplaySettingsIntent.SelectReaderBackground(ReaderBackgroundValue.IVORY))
        runCurrent()

        assertEquals(
            ReaderSettings(fontStep = 4, background = ReaderBackground.IVORY, lineSpacing = ReaderLineSpacing.NORMAL, isKeepScreenOn = false),
            subject.reader.state.value,
        )
        assertEquals(ReaderBackgroundValue.IVORY, subject.state.readerBackground)
    }

    @Test
    fun `the preview leaf shows today from the clock`() = displayTest { subject ->
        assertEquals(
            MiniLeafUiModel(
                weekday = "THỨ BA",
                monthYear = "12 · 2026",
                solarDay = "8",
                lunarDate = "30 tháng 10",
                lunarYear = "Bính Ngọ",
            ),
            subject.state.preview,
        )
    }

    @Test
    fun `back emits navigate back`() = displayTest { subject ->
        subject.viewModel.onIntent(DisplaySettingsIntent.NavigateBack)
        runCurrent()

        assertEquals(listOf<DisplaySettingsEffect>(DisplaySettingsEffect.NavigateBack), subject.effects)
    }

    private class FixedClock(private val instant: Instant) : Clock {
        override fun now(): Instant = instant
    }

    @Test
    fun `selecting font level before flow emits keeps saved theme and interest`() = displayTest(
        settings = DisplaySettings(fontLevel = "normal", themeMode = "dark", interest = "practice"),
    ) { subject ->
        subject.display.flowNeverEmits = true
        runCurrent()

        subject.viewModel.onIntent(DisplaySettingsIntent.SelectFontLevel(FontLevelValue.XLARGE))
        runCurrent()

        val saved = subject.display.state.value
        assertEquals("xlarge", saved.fontLevel)
        assertEquals("dark", saved.themeMode)
        assertEquals("practice", saved.interest)
        assertEquals(FontLevelValue.XLARGE, subject.state.fontLevel)
        assertEquals(ThemeModeValue.DARK, subject.state.themeMode)
        assertEquals(InterestValue.PRACTICE, subject.state.interest)
    }

    @Test
    fun `save error reverts to previous value and shows message`() = displayTest(
        settings = DisplaySettings(fontLevel = "normal", themeMode = "dark", interest = "practice"),
    ) { subject ->
        subject.display.saveShouldFail = true
        runCurrent()

        subject.viewModel.onIntent(DisplaySettingsIntent.SelectFontLevel(FontLevelValue.XLARGE))
        runCurrent()

        assertEquals(FontLevelValue.NORMAL, subject.state.fontLevel)
        assertIs<DisplaySettingsEffect.ShowMessage>(subject.effects.last())
    }

    @Test
    fun `selecting reader background before flow emits saves correctly`() = displayTest(
        reader = ReaderSettings(fontStep = 3, background = ReaderBackground.LIGHT),
    ) { subject ->
        subject.reader.flowNeverEmits = true
        runCurrent()

        subject.viewModel.onIntent(DisplaySettingsIntent.SelectReaderBackground(ReaderBackgroundValue.IVORY))
        runCurrent()

        assertEquals(ReaderBackground.IVORY, subject.reader.state.value.background)
        assertEquals(3, subject.reader.state.value.fontStep)
        assertEquals(ReaderBackgroundValue.IVORY, subject.state.readerBackground)
    }

    @Test
    fun `save reader background error reverts to previous value and shows message`() = displayTest(
        reader = ReaderSettings(fontStep = 3, background = ReaderBackground.LIGHT),
    ) { subject ->
        subject.reader.saveShouldFail = true
        runCurrent()

        subject.viewModel.onIntent(DisplaySettingsIntent.SelectReaderBackground(ReaderBackgroundValue.IVORY))
        runCurrent()

        assertEquals(ReaderBackground.LIGHT, subject.reader.state.value.background)
        assertEquals(ReaderBackgroundValue.LIGHT, subject.state.readerBackground)
        assertIs<DisplaySettingsEffect.ShowMessage>(subject.effects.last())
    }
}
