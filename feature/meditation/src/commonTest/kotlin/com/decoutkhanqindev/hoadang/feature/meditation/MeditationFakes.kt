package com.decoutkhanqindev.hoadang.feature.meditation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.domain.model.BellPlan
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSession
import com.decoutkhanqindev.hoadang.core.domain.model.MeditationSettings
import com.decoutkhanqindev.hoadang.core.domain.model.MindfulnessSettings
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeStats
import com.decoutkhanqindev.hoadang.core.domain.repository.MeditationSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.MindfulnessSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeRepository
import com.decoutkhanqindev.hoadang.core.platform.bell.BellManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

fun defaultMeditationSettings(
    durationMinutes: Int = 20,
    isIntervalEnabled: Boolean = false,
    intervalMinutes: Int = 5,
    isPrepareEnabled: Boolean = true,
) = MeditationSettings(
    durationMinutes = durationMinutes,
    startBellId = "bell_family",
    isIntervalEnabled = isIntervalEnabled,
    intervalMinutes = intervalMinutes,
    intervalBellId = "bell_small",
    endBellId = "khanh",
    isPrepareEnabled = isPrepareEnabled,
)

fun defaultMindfulnessSettings(
    isEnabled: Boolean = true,
    days: Set<DayOfWeek> = DayOfWeek.entries.toSet() - DayOfWeek.SUNDAY,
) = MindfulnessSettings(
    isEnabled = isEnabled,
    intervalMinutes = 30,
    windowStart = LocalTime(7, 0),
    windowEnd = LocalTime(21, 0),
    days = days,
    bellId = "bell_small",
    skipUntil = null,
)

fun instantAt(dateTime: String): Instant = LocalDateTime.parse(dateTime).toInstant(TimeZone.UTC)

class SchedulerClock(private val start: Instant, private val scheduler: TestCoroutineScheduler) : Clock {
    override fun now(): Instant = start + scheduler.currentTime.milliseconds
}

class FakeMeditationSettingsRepository(
    settings: MeditationSettings = defaultMeditationSettings(),
    active: MeditationSession? = null,
) : MeditationSettingsRepository {
    val state = MutableStateFlow(settings)
    val saved = MutableStateFlow(active)

    override fun observeHasActiveSession(): Flow<Boolean> = saved.map { it != null }

    override fun observeMeditationSettings(): Flow<MeditationSettings> = state

    override suspend fun saveMeditationSettings(settings: MeditationSettings) {
        state.value = settings
    }

    override suspend fun activeSession(): MeditationSession? = saved.value

    override suspend fun saveActiveSession(session: MeditationSession?) {
        saved.value = session
    }
}

class FakeMindfulnessSettingsRepository(settings: MindfulnessSettings = defaultMindfulnessSettings()) : MindfulnessSettingsRepository {
    val state = MutableStateFlow(settings)
    var saveDelayMillis = 0L

    override suspend fun mindfulnessSettings(): MindfulnessSettings = state.value

    override fun observeMindfulnessSettings(): Flow<MindfulnessSettings> = state

    override suspend fun saveMindfulnessSettings(settings: MindfulnessSettings) {
        if (saveDelayMillis > 0) delay(saveDelayMillis)
        state.value = settings
    }

    override suspend fun skipMindfulnessUntil(date: LocalDate) {
        state.value = state.value.copy(skipUntil = date)
    }
}

class FakePracticeRepository(private val stats: PracticeStats = PracticeStats(0, 0, 0, 0, 0)) : PracticeRepository {
    val sessions = mutableListOf<PracticeSession>()

    override suspend fun record(session: PracticeSession) {
        sessions += session
    }

    override fun observeToday(today: LocalDate): Flow<PracticeStats> = flowOf(stats)
}

class FakeSoundManager : SoundManager {
    val played = mutableListOf<String>()
    val preloaded = mutableListOf<String>()

    override fun preload(ids: Collection<String>) {
        preloaded += ids
    }

    override fun play(id: String, volume: Float) {
        played += id
    }

    override fun stopAll() = Unit

    override fun setPlayInSilentMode(isEnabled: Boolean) = Unit
}

data class SessionBells(val endAt: Instant, val durationMinutes: Int, val intervalMinutes: Int?)

class FakeBellManager(canScheduleExact: Boolean = true) : BellManager {
    override val canScheduleExact = MutableStateFlow(canScheduleExact)
    val scheduled = mutableListOf<SessionBells>()
    val visibility = mutableListOf<Boolean>()
    var cancelCount = 0
    var rescheduleCount = 0

    override suspend fun apply(plan: BellPlan) = Unit

    override suspend fun scheduleSessionBells(
        endAt: Instant,
        durationMinutes: Int,
        intervalMinutes: Int?,
        intervalBellId: String,
        endBellId: String,
    ) {
        scheduled += SessionBells(endAt, durationMinutes, intervalMinutes)
    }

    override suspend fun cancelSessionBells() {
        cancelCount++
    }

    override fun setSessionScreenVisible(isVisible: Boolean) {
        visibility += isVisible
    }

    override suspend fun reschedule() {
        rescheduleCount++
    }
}

class FakePermissionManager(status: PermissionStatus = PermissionStatus.GRANTED) : PermissionManager {
    override val notification = MutableStateFlow(status)
    override val exactAlarm = MutableStateFlow(true)

    override suspend fun requestNotification(): PermissionStatus = notification.value
}

@OptIn(ExperimentalCoroutinesApi::class)
fun <V : ViewModel, E> viewModelTest(
    create: TestScope.() -> V,
    effects: (V) -> Flow<E>,
    block: suspend TestScope.(V, List<E>) -> Unit,
) = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    try {
        val viewModel = create()
        val collected = mutableListOf<E>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { effects(viewModel).toList(collected) }
        try {
            runCurrent()
            block(viewModel, collected)
        } finally {
            viewModel.viewModelScope.cancel()
            runCurrent()
        }
    } finally {
        Dispatchers.resetMain()
    }
}

class FakeAnalytics : Analytics {
    val events = mutableListOf<Pair<String, Map<String, Any?>>>()

    override fun track(event: String, params: Map<String, Any?>) {
        events += event to params
    }
}
