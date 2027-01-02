package com.decoutkhanqindev.hoadang.feature.settings

import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DisplaySettings
import com.decoutkhanqindev.hoadang.core.domain.model.ReminderSettings
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveMindfulnessSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveAppShellSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDevoteeInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDisplaySettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ToggleAnalyticsUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.settings.WidgetTypeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.SettingsViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.state.SettingsEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.state.SettingsIntent
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SettingsViewModelTest {
    private class Subject(
        val viewModel: SettingsViewModel,
        val appShell: FakeAppShellSettingsRepository,
        val widgets: FakeWidgetManager,
        val effects: List<SettingsEffect>,
    )

    private fun settingsTest(
        reminders: ReminderSettings = defaultReminderSettings(isMoonDaysEnabled = true, isOccasionsEnabled = true),
        isBellEnabled: Boolean = true,
        permission: PermissionStatus = PermissionStatus.GRANTED,
        devotee: DevoteeInfo = DevoteeInfo(fullName = "Nguyễn Văn An", address = "Hà Nội"),
        content: ContentInfo? = ContentInfo(3, "1.0.3", LocalDate(2026, 12, 1), LocalDate(2026, 12, 1), emptyList()),
        widgetTypes: Set<String> = emptySet(),
        isAnalyticsRemote: Boolean = false,
        block: suspend TestScope.(Subject) -> Unit,
    ) {
        val appShell = FakeAppShellSettingsRepository(defaultAppShellSettings().copy(lastExportedAt = LocalDate(2026, 12, 1)))
        val widgets = FakeWidgetManager(widgetTypes)
        viewModelTest(
            create = {
                SettingsViewModel(
                    observeDisplaySettingsUseCase = ObserveDisplaySettingsUseCase(
                        FakeDisplaySettingsRepository(DisplaySettings(fontLevel = "large", interest = "both")),
                    ),
                    observeAppShellSettingsUseCase = ObserveAppShellSettingsUseCase(appShell),
                    observeReminderSettingsUseCase = ObserveReminderSettingsUseCase(FakeReminderSettingsRepository(reminders)),
                    observeMindfulnessSettingsUseCase = ObserveMindfulnessSettingsUseCase(FakeMindfulnessSettingsRepository(isBellEnabled)),
                    observeDevoteeInfoUseCase = ObserveDevoteeInfoUseCase(FakeDevoteeSettingsRepository(devotee)),
                    getContentInfoUseCase = GetContentInfoUseCase(FakeContentRepository(content)),
                    toggleAnalyticsUseCase = ToggleAnalyticsUseCase(appShell),
                    permissionManager = FakePermissionManager(permission),
                    widgetManager = widgets,
                    appInfoManager = FakeAppInfoManager(versionName = "1.0.0"),
                    analytics = FakeAnalytics(isRemote = isAnalyticsRemote),
                )
            },
            effects = { it.effect },
        ) { viewModel, effects -> block(Subject(viewModel, appShell, widgets, effects)) }
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `every row summary comes from the saved settings`() = settingsTest { subject ->
        assertEquals(FontLevelValue.LARGE, subject.state.fontLevel)
        assertFalse(subject.state.isNotificationBlocked)
        assertTrue(subject.state.isMoonDaysEnabled)
        assertTrue(subject.state.isOccasionsEnabled)
        assertFalse(subject.state.isAnniversariesEnabled)
        assertTrue(subject.state.isBellEnabled)
        assertEquals("Nguyễn Văn An", subject.state.devoteeName)
        assertEquals(LocalDate(2026, 12, 1), subject.state.lastExportedAt)
        assertEquals("1.0.3", subject.state.contentVersion)
        assertEquals(LocalDate(2026, 12, 1), subject.state.contentDate)
        assertTrue(subject.state.isAnalyticsEnabled)
        assertEquals("1.0.0", subject.state.appVersion)
    }

    @Test
    fun `a permission that is not granted marks notifications as blocked`() = settingsTest(permission = PermissionStatus.DENIED) { subject ->
        assertTrue(subject.state.isNotificationBlocked)
    }

    @Test
    fun `a blank devotee name shows as not entered`() = settingsTest(devotee = DevoteeInfo(fullName = "  ", address = "")) { subject ->
        assertNull(subject.state.devoteeName)
    }

    @Test
    fun `content info that cannot be read leaves no content line`() = settingsTest(content = null) { subject ->
        assertNull(subject.state.contentVersion)
        assertNull(subject.state.contentDate)
    }

    @Test
    fun `showing the screen reads the placed widgets again in a fixed order`() = settingsTest(
        widgetTypes = setOf("month", "unknown", "day_wide"),
    ) { subject ->
        subject.viewModel.onIntent(SettingsIntent.SettingsShown)
        runCurrent()
        assertEquals(listOf(WidgetTypeValue.DAY_WIDE, WidgetTypeValue.MONTH), subject.state.widgetTypes)

        subject.widgets.types = emptySet()
        subject.viewModel.onIntent(SettingsIntent.SettingsShown)
        runCurrent()
        assertEquals(emptyList(), subject.state.widgetTypes)
    }

    @Test
    fun `the anonymous data switch shows only when events leave the device`() {
        settingsTest { subject -> assertFalse(subject.state.hasAnalyticsSwitch) }
        settingsTest(isAnalyticsRemote = true) { subject -> assertTrue(subject.state.hasAnalyticsSwitch) }
    }

    @Test
    fun `F12-7 turning anonymous data off saves the flag`() = settingsTest { subject ->
        subject.viewModel.onIntent(SettingsIntent.ToggleAnalytics(false))
        runCurrent()

        assertFalse(subject.appShell.state.value.isAnalyticsEnabled)
        assertFalse(subject.state.isAnalyticsEnabled)
    }

    @Test
    fun `each row opens its screen`() = settingsTest { subject ->
        val expected = listOf(
            SettingsIntent.NavigateToDisplaySettings to SettingsEffect.NavigateToDisplaySettings,
            SettingsIntent.NavigateToNotificationSettings to SettingsEffect.NavigateToNotificationSettings,
            SettingsIntent.NavigateToWidgetSettings to SettingsEffect.NavigateToWidgetSettings,
            SettingsIntent.NavigateToDevoteeInfo to SettingsEffect.NavigateToDevoteeInfo,
            SettingsIntent.NavigateToBackup to SettingsEffect.NavigateToBackup,
            SettingsIntent.NavigateToContentInfo to SettingsEffect.NavigateToContentInfo,
            SettingsIntent.NavigateToAbout to SettingsEffect.NavigateToAbout,
            SettingsIntent.NavigateBack to SettingsEffect.NavigateBack,
        )
        expected.forEach { (intent, _) ->
            subject.viewModel.onIntent(intent)
            runCurrent()
        }

        assertEquals(expected.map { it.second }, subject.effects)
    }

    @Test
    fun `toggle analytics error reverts to previous value and shows message`() = settingsTest { subject ->
        subject.appShell.changeAnalyticsShouldFail = true
        runCurrent()

        subject.viewModel.onIntent(SettingsIntent.ToggleAnalytics(false))
        runCurrent()

        assertTrue(subject.appShell.state.value.isAnalyticsEnabled)
        assertTrue(subject.state.isAnalyticsEnabled)
        assertIs<SettingsEffect.ShowMessage>(subject.effects.last())
    }
}
