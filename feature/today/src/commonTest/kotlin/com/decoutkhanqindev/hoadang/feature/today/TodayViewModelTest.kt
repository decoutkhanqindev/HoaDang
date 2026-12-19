package com.decoutkhanqindev.hoadang.feature.today

import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetCalendarDayUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.GetLunarMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveDayItemsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveMonthGridUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.calendar.ObserveUpcomingUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.ObserveReminderSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.HideReminderCardUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveAppShellSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.DatePickerModeValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.ShareKindValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.UpcomingKindValue
import com.decoutkhanqindev.hoadang.feature.today.presentation.model.today.UpcomingUiModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.TodayViewModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayEffect
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayIntent
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.today.state.TodayShareState
import com.decoutkhanqindev.hoadang.feature.today.resources.Res
import com.decoutkhanqindev.hoadang.feature.today.resources.today_image_save_failed
import com.decoutkhanqindev.hoadang.feature.today.resources.today_image_saved
import com.decoutkhanqindev.hoadang.feature.today.resources.today_image_share_failed
import com.decoutkhanqindev.hoadang.feature.today.resources.today_reminders_enabled
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {
    private class SchedulerClock(private val start: Instant, private val scheduler: TestCoroutineScheduler) : Clock {
        override fun now(): Instant = start + scheduler.currentTime.milliseconds
    }

    private class Subject(
        val viewModel: TodayViewModel,
        val analytics: FakeAnalytics,
        val calendar: FakeCalendarRepository,
        val permission: FakePermissionManager,
        val appShell: FakeAppShellSettingsRepository,
    )

    private fun todayTest(
        start: String,
        interest: String = "both",
        permission: PermissionStatus = PermissionStatus.GRANTED,
        isCalendarFailing: Boolean = false,
        reminderCardHiddenUntil: String? = null,
        isMoonDaysEnabled: Boolean = true,
        block: suspend TestScope.(Subject) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val analytics = FakeAnalytics()
            val calendar = FakeCalendarRepository().apply { isFailing = isCalendarFailing }
            val content = FakeContentRepository(
                quotes = mapOf(LocalDate(2026, 12, 8) to DailyQuote("q1", "Lời hay", "Ca dao", "ca_dao")),
            )
            val deceased = FakeDeceasedRepository()
            val events = FakePersonalEventRepository()
            val occasions = FakeOccasionRepository()
            val permissionManager = FakePermissionManager(permission)
            val appShell = FakeAppShellSettingsRepository(
                isPracticeFirst = interest == "practice",
                reminderCardHiddenUntil = reminderCardHiddenUntil?.let(LocalDate::parse),
            )
            val reminders = FakeReminderSettingsRepository(isMoonDaysEnabled = isMoonDaysEnabled)
            val viewModel = TodayViewModel(
                getCalendarDayUseCase = GetCalendarDayUseCase(calendar, content),
                observeUpcomingUseCase = ObserveUpcomingUseCase(deceased, events, occasions, content),
                observeDayItemsUseCase = ObserveDayItemsUseCase(deceased, events, occasions, content),
                observeMonthGridUseCase = ObserveMonthGridUseCase(calendar, deceased, occasions, content),
                getLunarMonthGridUseCase = GetLunarMonthGridUseCase(calendar),
                observeAppShellSettingsUseCase = ObserveAppShellSettingsUseCase(appShell),
                hideReminderCardUseCase = HideReminderCardUseCase(appShell),
                observeReminderSettingsUseCase = ObserveReminderSettingsUseCase(reminders),
                permissionManager = permissionManager,
                analytics = analytics,
                clock = SchedulerClock(LocalDateTime.parse(start).toInstant(TimeZone.UTC), testScheduler),
                timeZone = { TimeZone.UTC },
            )
            try {
                runCurrent()
                block(Subject(viewModel, analytics, calendar, permissionManager, appShell))
            } finally {
                viewModel.viewModelScope.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.send(subject: Subject, intent: TodayIntent) {
        subject.viewModel.onIntent(intent)
        runCurrent()
    }

    private fun item(kind: UpcomingKindValue, date: LocalDate, targetId: String) = UpcomingUiModel(
        kind = kind,
        date = date,
        targetId = targetId,
        weekday = "",
        day = date.day,
        month = 12,
        name = "",
        lunarText = "",
        daysLeft = 1,
        reminderTime = null,
    )

    @Test
    fun `F01-3 the next day stops at 2100-12-31`() = todayTest(start = "2100-12-30T08:00") { subject ->
        send(subject, TodayIntent.Day.SelectNextDay)
        send(subject, TodayIntent.Day.SelectNextDay)

        val day = subject.viewModel.state.value.day
        assertEquals(LocalDate(2100, 12, 31), day.selectedDate)
        assertEquals(LocalDate(2100, 12, 31), day.leaf?.date)
    }

    @Test
    fun `F01-3 the previous day stops at 1900-01-31`() = todayTest(start = "1900-02-01T08:00") { subject ->
        send(subject, TodayIntent.Day.SelectPreviousDay)
        send(subject, TodayIntent.Day.SelectPreviousDay)

        val day = subject.viewModel.state.value.day
        assertEquals(LocalDate(1900, 1, 31), day.selectedDate)
        assertEquals(LocalDate(1900, 1, 31), day.leaf?.date)
    }

    @Test
    fun `F01-4 viewing today follows the new day after midnight`() = todayTest(start = "2026-12-08T23:30") { subject ->
        advanceTimeBy(31.minutes)
        runCurrent()

        val day = subject.viewModel.state.value.day
        assertEquals(LocalDate(2026, 12, 9), day.today)
        assertEquals(LocalDate(2026, 12, 9), day.selectedDate)
        assertEquals(LocalDate(2026, 12, 9), day.leaf?.date)
        assertEquals(Chi.RAT.ordinal, day.leaf?.currentHourIndex)
    }

    @Test
    fun `F01-4 viewing another day keeps it after midnight`() = todayTest(start = "2026-12-08T23:30") { subject ->
        send(subject, TodayIntent.Day.SelectPreviousDay)

        advanceTimeBy(31.minutes)
        runCurrent()

        val day = subject.viewModel.state.value.day
        assertEquals(LocalDate(2026, 12, 9), day.today)
        assertEquals(LocalDate(2026, 12, 7), day.selectedDate)
        assertEquals(LocalDate(2026, 12, 7), day.leaf?.date)
        assertNull(day.leaf?.currentHourIndex)
    }

    @Test
    fun `F01-5 passing 5 00 moves the current hour from Dan to Mao`() = todayTest(start = "2026-12-08T04:59") { subject ->
        assertEquals(Chi.TIGER.ordinal, subject.viewModel.state.value.day.leaf?.currentHourIndex)

        advanceTimeBy(2.minutes)
        runCurrent()

        assertEquals(Chi.CAT.ordinal, subject.viewModel.state.value.day.leaf?.currentHourIndex)
    }

    @Test
    fun `F01-9 the practice interest puts practice first`() = todayTest(start = "2026-12-08T08:00", interest = "practice") { subject ->
        assertTrue(subject.viewModel.state.value.isPracticeFirst)
    }

    @Test
    fun `today loads its leaf and quote`() = todayTest(start = "2026-12-08T08:00") { subject ->
        val state = subject.viewModel.state.value

        assertFalse(state.isLoading)
        assertFalse(state.isPracticeFirst)
        assertEquals("Lời hay", state.quote?.text)
        assertEquals(LocalDate(2026, 12, 8), state.day.leaf?.date)
        assertEquals(Chi.DRAGON.ordinal, state.day.leaf?.currentHourIndex)
    }

    @Test
    fun `changing the day sends one day_view with its source and offset`() = todayTest(start = "2026-12-08T08:00") { subject ->
        send(subject, TodayIntent.Day.SelectNextDay)
        send(subject, TodayIntent.Day.SelectNextDay)
        send(subject, TodayIntent.Day.SelectToday)
        send(subject, TodayIntent.Day.SelectToday)

        assertEquals(
            listOf(
                "day_view" to mapOf<String, Any?>("source" to "swipe", "offset_days" to 1),
                "day_view" to mapOf<String, Any?>("source" to "swipe", "offset_days" to 2),
                "day_view" to mapOf<String, Any?>("source" to "today", "offset_days" to 0),
            ),
            subject.analytics.events,
        )
    }

    @Test
    fun `tomorrow mung 1 shows the reminder time when notifications are allowed`() =
        todayTest(start = "2026-12-08T08:00") { subject ->
            val first = subject.viewModel.state.value.upcoming.items.first()

            assertEquals(UpcomingKindValue.MUNG1, first.kind)
            assertEquals(LocalDate(2026, 12, 9), first.date)
            assertEquals("18:00", first.reminderTime)
        }

    @Test
    fun `tomorrow mung 1 has no reminder time when notifications are denied`() =
        todayTest(start = "2026-12-08T08:00", permission = PermissionStatus.DENIED) { subject ->
            assertNull(subject.viewModel.state.value.upcoming.items.first().reminderTime)
        }

    @Test
    fun `another day lists its own ram`() = todayTest(start = "2026-12-22T08:00") { subject ->
        send(subject, TodayIntent.Day.SelectNextDay)

        val day = subject.viewModel.state.value.day
        assertTrue(day.isOtherDay)
        assertEquals(listOf(UpcomingKindValue.RAM), day.dayItems.map { it.kind })
        assertEquals("p_ram", day.dayItems.single().targetId)
        assertEquals(1, day.dayItems.single().daysLeft)
    }

    @Test
    fun `a failed read shows the error and reload recovers`() =
        todayTest(start = "2026-12-08T08:00", isCalendarFailing = true) { subject ->
            assertTrue(subject.viewModel.state.value.hasError)
            assertNull(subject.viewModel.state.value.day.leaf)

            subject.calendar.isFailing = false
            send(subject, TodayIntent.Day.ReloadDay)

            assertFalse(subject.viewModel.state.value.hasError)
            assertNotNull(subject.viewModel.state.value.day.leaf)
        }

    @Test
    fun `F01-8 the leap month 6 of 2025 shows as leap in lunar mode`() = todayTest(start = "2025-08-01T08:00") { subject ->
        send(subject, TodayIntent.Picker.ShowDatePicker)
        send(subject, TodayIntent.Picker.ChangePickerMode(isLunar = true))

        val picker = subject.viewModel.state.value.picker.picker
        assertEquals(DatePickerModeValue.LUNAR, picker.mode)
        assertEquals(6, picker.displayMonth)
        assertTrue(picker.isLeapMonth)
        assertEquals("Ất Tỵ", picker.lunarYearName)
    }

    @Test
    fun `F01-8 the lunar month 12 of 2026 has 29 days`() = todayTest(start = "2026-12-08T08:00") { subject ->
        send(subject, TodayIntent.Picker.ShowDatePicker)
        send(subject, TodayIntent.Picker.ChangePickerMode(isLunar = true))
        send(subject, TodayIntent.Picker.ChangePickerMonth(1))
        send(subject, TodayIntent.Picker.ChangePickerMonth(1))

        val picker = subject.viewModel.state.value.picker.picker
        assertEquals(12, picker.displayMonth)
        assertEquals(29, picker.cells.count { it.isInMonth })
    }

    @Test
    fun `F01-8 month buttons stop at 2100-12`() = todayTest(start = "2100-12-30T08:00") { subject ->
        send(subject, TodayIntent.Picker.ShowDatePicker)
        assertFalse(subject.viewModel.state.value.picker.picker.isNextEnabled)

        send(subject, TodayIntent.Picker.ChangePickerMonth(1))
        assertEquals(12, subject.viewModel.state.value.picker.picker.displayMonth)
        assertEquals(2100, subject.viewModel.state.value.picker.picker.displayYear)

        send(subject, TodayIntent.Picker.ChangePickerMode(isLunar = true))
        send(subject, TodayIntent.Picker.ChangePickerMonth(1))
        assertFalse(subject.viewModel.state.value.picker.picker.isNextEnabled)
    }

    @Test
    fun `F01-8 month buttons stop at 1900-01`() = todayTest(start = "1900-02-01T08:00") { subject ->
        send(subject, TodayIntent.Picker.ShowDatePicker)
        send(subject, TodayIntent.Picker.ChangePickerMonth(-1))

        val solar = subject.viewModel.state.value.picker.picker
        assertEquals(1, solar.displayMonth)
        assertFalse(solar.isPreviousEnabled)

        send(subject, TodayIntent.Picker.ChangePickerMode(isLunar = true))
        assertFalse(subject.viewModel.state.value.picker.picker.isPreviousEnabled)
    }

    @Test
    fun `the solar grid of 12 2026 starts on Monday and marks the moon days`() =
        todayTest(start = "2026-12-08T08:00") { subject ->
            send(subject, TodayIntent.Picker.ShowDatePicker)

            val picker = subject.viewModel.state.value.picker.picker
            assertEquals(35, picker.cells.size)
            assertEquals(LocalDate(2026, 11, 30), picker.cells.first().date)
            val mung1 = picker.cells.single { it.date == LocalDate(2026, 12, 9) }
            assertEquals("1/11", mung1.secondary)
            assertTrue(mung1.isNewMoon)
            assertTrue(picker.cells.single { it.date == LocalDate(2026, 12, 23) }.isFullMoon)
            assertEquals(listOf(10, 11), picker.lunarMonths.map { it.month })
            assertEquals("Thứ Ba, 8/12/2026", picker.selectedSolar)
            assertEquals("30 tháng 10", picker.selectedLunar)
        }

    @Test
    fun `confirming a picked day shows it with a fade and one picker day_view`() =
        todayTest(start = "2026-12-08T08:00") { subject ->
            send(subject, TodayIntent.Picker.ShowDatePicker)
            send(subject, TodayIntent.Picker.SelectPickerDate(LocalDate(2026, 12, 23)))
            send(subject, TodayIntent.Picker.ConfirmPickerDate)

            val state = subject.viewModel.state.value
            assertFalse(state.picker.showDatePicker)
            assertEquals(LocalDate(2026, 12, 23), state.day.selectedDate)
            assertEquals(LocalDate(2026, 12, 23), state.day.leaf?.date)
            assertTrue(state.day.isLeafFading)
            assertEquals(
                listOf("day_view" to mapOf<String, Any?>("source" to "picker", "offset_days" to 15)),
                subject.analytics.events,
            )
        }

    @Test
    fun `dismissing the picker keeps the day`() = todayTest(start = "2026-12-08T08:00") { subject ->
        send(subject, TodayIntent.Picker.ShowDatePicker)
        send(subject, TodayIntent.Picker.SelectPickerDate(LocalDate(2026, 12, 23)))
        send(subject, TodayIntent.Picker.DismissDatePicker)

        assertEquals(LocalDate(2026, 12, 8), subject.viewModel.state.value.day.selectedDate)
        assertTrue(subject.analytics.events.isEmpty())
    }

    @Test
    fun `picking a day outside the month moves the grid and today brings it back`() =
        todayTest(start = "2026-12-08T08:00") { subject ->
            send(subject, TodayIntent.Picker.ShowDatePicker)
            send(subject, TodayIntent.Picker.SelectPickerDate(LocalDate(2027, 1, 2)))

            val moved = subject.viewModel.state.value.picker.picker
            assertEquals(2027, moved.displayYear)
            assertEquals(1, moved.displayMonth)
            assertEquals(LocalDate(2027, 1, 2), moved.selected)

            send(subject, TodayIntent.Picker.SelectPickerToday)

            val back = subject.viewModel.state.value.picker.picker
            assertEquals(12, back.displayMonth)
            assertEquals(LocalDate(2026, 12, 8), back.selected)
        }

    @Test
    fun `sharing the day image asks the screen once and reports share_day`() = todayTest(start = "2026-12-08T08:00") { subject ->
        val effects = mutableListOf<TodayEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { subject.viewModel.effect.toList(effects) }

        send(subject, TodayIntent.Share.ShowShareDay)
        send(subject, TodayIntent.Share.ShareImage)
        send(subject, TodayIntent.Share.ShareImage)

        assertTrue(subject.viewModel.state.value.share.showShareDay)
        assertTrue(subject.viewModel.state.value.share.isPreparingImage)
        assertEquals(listOf<TodayEffect>(TodayEffect.Share.ShareImage(ShareKindValue.DAY)), effects)
        assertEquals(
            listOf("share_day" to mapOf<String, Any?>("kind" to "day", "action" to "share")),
            subject.analytics.events,
        )

        send(subject, TodayIntent.Share.ShareImageResult(isSuccess = true))

        assertFalse(subject.viewModel.state.value.share.isPreparingImage)
        assertTrue(subject.viewModel.state.value.share.showShareDay)
        assertEquals(1, effects.size)
    }

    @Test
    fun `saving the quote image closes the sheet and shows the result`() = todayTest(start = "2026-12-08T08:00") { subject ->
        val effects = mutableListOf<TodayEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { subject.viewModel.effect.toList(effects) }

        send(subject, TodayIntent.Share.ShowShareQuote)
        send(subject, TodayIntent.Share.SaveImage)
        send(subject, TodayIntent.Share.SaveImageResult(isSuccess = true))
        send(subject, TodayIntent.Share.ShowShareQuote)
        send(subject, TodayIntent.Share.SaveImage)
        send(subject, TodayIntent.Share.SaveImageResult(isSuccess = false))

        assertEquals(TodayShareState(), subject.viewModel.state.value.share)
        assertEquals(
            listOf(
                TodayEffect.Share.SaveImage(ShareKindValue.QUOTE),
                TodayEffect.ShowMessage(Res.string.today_image_saved),
                TodayEffect.Share.SaveImage(ShareKindValue.QUOTE),
                TodayEffect.ShowMessage(Res.string.today_image_save_failed),
            ),
            effects,
        )
        assertEquals("quote", subject.analytics.events.first().second["kind"])
        assertEquals("save", subject.analytics.events.first().second["action"])
    }

    @Test
    fun `a failed share shows a message and closing drops the busy state`() = todayTest(start = "2026-12-08T08:00") { subject ->
        val effects = mutableListOf<TodayEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { subject.viewModel.effect.toList(effects) }

        send(subject, TodayIntent.Share.ShowShareDay)
        send(subject, TodayIntent.Share.ShareImage)
        send(subject, TodayIntent.Share.ShareImageResult(isSuccess = false))

        assertEquals(TodayShareState(), subject.viewModel.state.value.share)
        assertEquals(TodayEffect.ShowMessage(Res.string.today_image_share_failed), effects.last())
    }

    @Test
    fun `sharing without an open sheet does nothing`() = todayTest(start = "2026-12-08T08:00") { subject ->
        send(subject, TodayIntent.Share.ShareImage)

        assertFalse(subject.viewModel.state.value.share.isPreparingImage)
        assertTrue(subject.analytics.events.isEmpty())
    }

    @Test
    fun `opening items and shortcuts sends the matching navigation`() = todayTest(start = "2026-12-08T08:00") { subject ->
        val effects = mutableListOf<TodayEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { subject.viewModel.effect.toList(effects) }
        val date = LocalDate(2026, 12, 9)

        send(subject, TodayIntent.Upcoming.OpenUpcomingItem(item(UpcomingKindValue.MUNG1, date, "p_mung1")))
        send(subject, TodayIntent.Upcoming.OpenUpcomingItem(item(UpcomingKindValue.OCCASION, date, "tet")))
        send(subject, TodayIntent.Upcoming.OpenUpcomingItem(item(UpcomingKindValue.ANNIVERSARY, date, "4")))
        send(subject, TodayIntent.Upcoming.OpenUpcomingItem(item(UpcomingKindValue.EVENT, date, "7")))
        send(subject, TodayIntent.Upcoming.NavigateToEventForm)
        send(subject, TodayIntent.Day.NavigateToDayDetail)
        send(subject, TodayIntent.Upcoming.NavigateToSettings)

        assertEquals(
            listOf(
                TodayEffect.Upcoming.NavigateToPrayer("p_mung1", "2026-12-09"),
                TodayEffect.Upcoming.NavigateToFestival("tet"),
                TodayEffect.Upcoming.NavigateToMemorial(4),
                TodayEffect.Upcoming.NavigateToEventForm(eventId = 7, dateIso = null),
                TodayEffect.Upcoming.NavigateToEventForm(eventId = null, dateIso = "2026-12-08"),
                TodayEffect.Day.NavigateToDayDetail("2026-12-08"),
                TodayEffect.Upcoming.NavigateToSettings,
            ),
            effects,
        )
    }

    @Test
    fun `F01-6 the reminder card shows when notifications are denied and moon day reminders are on`() =
        todayTest(start = "2026-12-08T08:00", permission = PermissionStatus.DENIED) { subject ->
            assertTrue(subject.viewModel.state.value.reminder.showReminderCard)
        }

    @Test
    fun `F01-6 the reminder card stays hidden 10 days after it was hidden`() =
        todayTest(start = "2026-12-08T08:00", permission = PermissionStatus.DENIED, reminderCardHiddenUntil = "2026-12-28") { subject ->
            assertFalse(subject.viewModel.state.value.reminder.showReminderCard)
        }

    @Test
    fun `F01-6 the reminder card comes back 31 days after it was hidden`() =
        todayTest(start = "2026-12-08T08:00", permission = PermissionStatus.DENIED, reminderCardHiddenUntil = "2026-12-07") { subject ->
            assertTrue(subject.viewModel.state.value.reminder.showReminderCard)
        }

    @Test
    fun `F01-6 the reminder card is hidden when notifications are granted`() =
        todayTest(start = "2026-12-08T08:00", permission = PermissionStatus.GRANTED) { subject ->
            assertFalse(subject.viewModel.state.value.reminder.showReminderCard)
        }

    @Test
    fun `the reminder card is hidden when moon day reminders are turned off`() =
        todayTest(start = "2026-12-08T08:00", permission = PermissionStatus.BLOCKED, isMoonDaysEnabled = false) { subject ->
            assertFalse(subject.viewModel.state.value.reminder.showReminderCard)
        }

    @Test
    fun `F01-7 enabling reminders asks for the permission while it can still be asked`() =
        todayTest(start = "2026-12-08T08:00", permission = PermissionStatus.DENIED) { subject ->
            val effects = mutableListOf<TodayEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { subject.viewModel.effect.toList(effects) }

            send(subject, TodayIntent.Reminder.ConfirmEnableReminders)

            assertEquals(listOf<TodayEffect>(TodayEffect.Reminder.RequestNotificationPermission), effects)
        }

    @Test
    fun `F01-7 enabling reminders opens the notification settings once the permission is blocked`() =
        todayTest(start = "2026-12-08T08:00", permission = PermissionStatus.BLOCKED) { subject ->
            val effects = mutableListOf<TodayEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { subject.viewModel.effect.toList(effects) }

            send(subject, TodayIntent.Reminder.ConfirmEnableReminders)

            assertEquals(listOf<TodayEffect>(TodayEffect.Reminder.OpenNotificationSettings), effects)
        }

    @Test
    fun `hiding the reminder card keeps it away for 30 days`() =
        todayTest(start = "2026-12-08T08:00", permission = PermissionStatus.DENIED) { subject ->
            send(subject, TodayIntent.Reminder.DismissReminderCard)

            assertFalse(subject.viewModel.state.value.reminder.showReminderCard)
            assertEquals(LocalDate(2027, 1, 7), subject.appShell.settings.value.reminderCardHiddenUntil)

            advanceTimeBy(29.days)
            runCurrent()
            assertFalse(subject.viewModel.state.value.reminder.showReminderCard)

            advanceTimeBy(1.days)
            runCurrent()
            assertTrue(subject.viewModel.state.value.reminder.showReminderCard)
        }

    @Test
    fun `granting the permission shows the enabled message and hides the card`() =
        todayTest(start = "2026-12-08T08:00", permission = PermissionStatus.DENIED) { subject ->
            val effects = mutableListOf<TodayEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { subject.viewModel.effect.toList(effects) }

            subject.permission.notification.value = PermissionStatus.GRANTED
            send(subject, TodayIntent.Reminder.NotificationPermissionResult(isGranted = true))

            assertFalse(subject.viewModel.state.value.reminder.showReminderCard)
            assertEquals(listOf<TodayEffect>(TodayEffect.ShowMessage(Res.string.today_reminders_enabled)), effects)
        }

    @Test
    fun `a refused permission shows no message and keeps the card`() =
        todayTest(start = "2026-12-08T08:00", permission = PermissionStatus.DENIED) { subject ->
            val effects = mutableListOf<TodayEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { subject.viewModel.effect.toList(effects) }

            subject.permission.notification.value = PermissionStatus.BLOCKED
            send(subject, TodayIntent.Reminder.NotificationPermissionResult(isGranted = false))

            assertTrue(subject.viewModel.state.value.reminder.showReminderCard)
            assertTrue(effects.isEmpty())
        }

    @Test
    fun `selecting date while grid is pending does not change selected`() = todayTest(start = "2026-12-08T08:00") { subject ->
        subject.calendar.lunarMonthGridDelay = 1000
        send(subject, TodayIntent.Picker.ShowDatePicker)
        send(subject, TodayIntent.Picker.ChangePickerMode(isLunar = true))
        send(subject, TodayIntent.Picker.ChangePickerMonth(1))
        val beforeSelected = subject.viewModel.state.value.picker.picker.selected
        send(subject, TodayIntent.Picker.SelectPickerDate(LocalDate(2026, 11, 15)))
        assertEquals(beforeSelected, subject.viewModel.state.value.picker.picker.selected)
    }

    @Test
    fun `selecting date after grid is ready changes selected`() = todayTest(start = "2026-12-08T08:00") { subject ->
        send(subject, TodayIntent.Picker.ShowDatePicker)
        send(subject, TodayIntent.Picker.ChangePickerMode(isLunar = true))
        send(subject, TodayIntent.Picker.ChangePickerMonth(1))
        advanceTimeBy(100)
        runCurrent()
        send(subject, TodayIntent.Picker.SelectPickerDate(LocalDate(2026, 12, 23)))
        assertEquals(LocalDate(2026, 12, 23), subject.viewModel.state.value.picker.picker.selected)
    }

    @Test
    fun `SelectPickerToday works even when grid is not ready`() = todayTest(start = "2026-12-08T08:00") { subject ->
        subject.calendar.lunarMonthGridDelay = 1000
        send(subject, TodayIntent.Picker.ShowDatePicker)
        send(subject, TodayIntent.Picker.ChangePickerMode(isLunar = true))
        send(subject, TodayIntent.Picker.SelectPickerToday)
        assertEquals(LocalDate(2026, 12, 8), subject.viewModel.state.value.picker.picker.selected)
    }
}
