package com.decoutkhanqindev.hoadang.feature.settings

import com.decoutkhanqindev.hoadang.core.domain.calendar.Almanac
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.calendar.CalendarDay
import com.decoutkhanqindev.hoadang.core.domain.calendar.Can
import com.decoutkhanqindev.hoadang.core.domain.calendar.CanChi
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarCalendar
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.SolarTerm
import com.decoutkhanqindev.hoadang.core.domain.model.CountdownTarget
import com.decoutkhanqindev.hoadang.core.domain.model.CountdownTargetKind
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.LunarMonthGrid
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetDay
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSettings
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetStyle
import com.decoutkhanqindev.hoadang.core.domain.repository.CalendarRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.WidgetSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveDayItemsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.BuildWidgetSnapshotUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.GetCountdownTargetsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.ObserveWidgetSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.widget.SaveWidgetSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.widget.WidgetManager
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.settings.WidgetTypeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetBackgroundValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.widget.WidgetWideModeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.WidgetSettingsViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.state.WidgetSettingsEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.widgetsettings.state.WidgetSettingsIntent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Clock

class WidgetSettingsViewModelTest {
    private class Subject(
        val viewModel: WidgetSettingsViewModel,
        val widgetSettings: FakeWidgetSettingsRepository,
        val widgetUpdater: FakeWidgetUpdater,
        val widgetManager: FakeWidgetManager?,
        val effects: List<WidgetSettingsEffect>,
    )

    private fun widgetTest(
        installedTypes: Set<String>? = emptySet(),
        isIos: Boolean = false,
        settings: WidgetSettings = WidgetSettings(emptyMap(), "hours", "auto"),
        block: suspend TestScope.(Subject) -> Unit,
    ) {
        val widgetSettingsRepo = FakeWidgetSettingsRepository(settings)
        val widgetUpdater = FakeWidgetUpdater()
        val widgetManager = installedTypes?.let { FakeWidgetManager(it) }
        val appInfoManager = FakeAppInfoManager(isIos = isIos)
        val calendarRepo = FakeCalendarRepository()
        val deceasedRepo = FakeDeceasedRepository()
        val occasionRepo = FakeOccasionRepository()
        val personalEventRepo = FakePersonalEventRepository()
        val contentRepo = FakeContentRepository()
        viewModelTest(
            create = {
                WidgetSettingsViewModel(
                    observeWidgetSettingsUseCase = ObserveWidgetSettingsUseCase(widgetSettingsRepo),
                    saveWidgetSettingsUseCase = SaveWidgetSettingsUseCase(widgetSettingsRepo, widgetUpdater),
                    buildWidgetSnapshotUseCase = BuildWidgetSnapshotUseCase(
                        calendarRepository = calendarRepo,
                        deceasedRepository = deceasedRepo,
                        occasionRepository = occasionRepo,
                        contentRepository = contentRepo,
                        widgetSettingsRepository = widgetSettingsRepo,
                        observeDayItems = ObserveDayItemsUseCase(deceasedRepo, personalEventRepo, occasionRepo, contentRepo),
                        observeMonthGrid = ObserveMonthGridUseCase(calendarRepo, deceasedRepo, occasionRepo, contentRepo),
                    ),
                    getCountdownTargetsUseCase = GetCountdownTargetsUseCase(deceasedRepo, occasionRepo),
                    widgetManager = widgetManager,
                    appInfoManager = appInfoManager,
                    clock = Clock.System,
                    timeZone = { TimeZone.UTC },
                )
            },
            effects = { it.effect },
        ) { viewModel, effects ->
            block(Subject(viewModel, widgetSettingsRepo, widgetUpdater, widgetManager, effects))
        }
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `no installed widget opens DAY_WIDE`() = widgetTest(
        installedTypes = emptySet(),
    ) { subject ->
        assertEquals(WidgetTypeValue.DAY_WIDE, subject.state.type)
    }

    @Test
    fun `null WidgetManager opens DAY_WIDE`() = widgetTest(
        installedTypes = null,
    ) { subject ->
        assertEquals(WidgetTypeValue.DAY_WIDE, subject.state.type)
    }

    @Test
    fun `month and countdown installed opens MONTH`() = widgetTest(
        installedTypes = setOf("month", "countdown"),
    ) { subject ->
        assertEquals(WidgetTypeValue.MONTH, subject.state.type)
    }

    @Test
    fun `state reads saved style for selected type`() = widgetTest(
        settings = WidgetSettings(
            styles = mapOf(
                "day_wide" to WidgetStyle(
                    background = "dark",
                    opacity = 0.8f,
                    textColor = "light",
                    textSize = "xlarge",
                    isEventLineVisible = false,
                ),
            ),
            wideMode = "hours",
            countdownTarget = "auto",
        ),
    ) { subject ->
        assertEquals(WidgetBackgroundValue.DARK, subject.state.background)
        assertEquals(80, subject.state.opacityPercent)
        assertFalse(subject.state.isEventLineVisible)
    }

    @Test
    fun `type without saved style uses DEFAULT_STYLE`() = widgetTest(
        settings = WidgetSettings(
            styles = emptyMap(),
            wideMode = "hours",
            countdownTarget = "auto",
        ),
    ) { subject ->
        assertEquals(WidgetBackgroundValue.GLASS, subject.state.background)
        assertEquals(60, subject.state.opacityPercent)
        assertTrue(subject.state.isEventLineVisible)
    }

    @Test
    fun `SelectBackground saves style and calls refresh`() = widgetTest { subject ->
        subject.viewModel.onIntent(WidgetSettingsIntent.SelectBackground(WidgetBackgroundValue.DARK))
        runCurrent()

        assertEquals("dark", subject.widgetSettings.state.value.styles["day_wide"]?.background)
        assertEquals(1, subject.widgetUpdater.refreshCount)
    }

    @Test
    fun `SelectBackground keeps other type styles`() = widgetTest(
        settings = WidgetSettings(
            styles = mapOf(
                "month" to WidgetStyle("white", 0.5f, "dark", "large", true),
            ),
            wideMode = "hours",
            countdownTarget = "auto",
        ),
    ) { subject ->
        subject.viewModel.onIntent(WidgetSettingsIntent.SelectBackground(WidgetBackgroundValue.DARK))
        runCurrent()

        assertEquals("dark", subject.widgetSettings.state.value.styles["day_wide"]?.background)
        assertEquals("white", subject.widgetSettings.state.value.styles["month"]?.background)
    }

    @Test
    fun `ChangeOpacity saves after 300ms`() = widgetTest { subject ->
        subject.viewModel.onIntent(WidgetSettingsIntent.ChangeOpacity(30))
        advanceTimeBy(300)
        runCurrent()

        assertEquals(0.3f, subject.widgetSettings.state.value.styles["day_wide"]?.opacity)
    }

    @Test
    fun `two ChangeOpacity in succession only saves final value`() = widgetTest { subject ->
        subject.viewModel.onIntent(WidgetSettingsIntent.ChangeOpacity(30))
        advanceTimeBy(150)
        subject.viewModel.onIntent(WidgetSettingsIntent.ChangeOpacity(50))
        advanceTimeBy(350)
        runCurrent()

        assertEquals(0.5f, subject.widgetSettings.state.value.styles["day_wide"]?.opacity)
    }

    @Test
    fun `SelectWideMode saves wideMode`() = widgetTest { subject ->
        subject.viewModel.onIntent(WidgetSettingsIntent.SelectWideMode(WidgetWideModeValue.QUOTE))
        runCurrent()

        assertEquals("quote", subject.widgetSettings.state.value.wideMode)
    }

    @Test
    fun `SelectCountdownTarget saves countdownTarget`() = widgetTest { subject ->
        subject.viewModel.onIntent(WidgetSettingsIntent.SelectCountdownTarget("occasion:tet"))
        runCurrent()

        assertEquals("occasion:tet", subject.widgetSettings.state.value.countdownTarget)
    }

    @Test
    fun `countdownTargets contains targets from useCase`() = widgetTest { subject ->
        assertTrue(subject.state.countdownTargets.isNotEmpty())
    }

    @Test
    fun `isIos true sets state isIos true`() = widgetTest(isIos = true) { subject ->
        assertTrue(subject.state.isIos)
    }

    @Test
    fun `ShowHowTo sets showHowTo true`() = widgetTest { subject ->
        subject.viewModel.onIntent(WidgetSettingsIntent.ShowHowTo)
        runCurrent()

        assertTrue(subject.state.showHowTo)
    }

    @Test
    fun `DismissHowTo sets showHowTo false`() = widgetTest { subject ->
        subject.viewModel.onIntent(WidgetSettingsIntent.ShowHowTo)
        subject.viewModel.onIntent(WidgetSettingsIntent.DismissHowTo)
        runCurrent()

        assertFalse(subject.state.showHowTo)
    }

    @Test
    fun `NavigateBack sends effect`() = widgetTest { subject ->
        subject.viewModel.onIntent(WidgetSettingsIntent.NavigateBack)
        runCurrent()

        assertEquals(listOf(WidgetSettingsEffect.NavigateBack), subject.effects)
    }

    @Test
    fun `save error reverts to previous value and shows message`() = widgetTest { subject ->
        subject.widgetSettings.saveShouldFail = true

        subject.viewModel.onIntent(WidgetSettingsIntent.SelectBackground(WidgetBackgroundValue.DARK))
        runCurrent()

        assertEquals(WidgetBackgroundValue.GLASS, subject.state.background)
        assertIs<WidgetSettingsEffect.ShowMessage>(subject.effects.last())
    }
}
