package com.decoutkhanqindev.hoadang.core.platform.bell

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.time24
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.domain.model.BellPlan
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanBellsUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.reminder.IosNotifications
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import com.decoutkhanqindev.hoadang.core.platform.reminder.toDateComponents
import com.decoutkhanqindev.hoadang.core.platform.resources.Res
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_mindfulness_body
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_mindfulness_title
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_session_body
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_session_end_title
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_session_interval_title
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import kotlin.concurrent.Volatile
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalForeignApi::class)
class IosBellManager(
    private val planBells: PlanBellsUseCase,
    permissionManager: PermissionManager,
    private val clock: Clock = Clock.System,
) : BellManager, Tag {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()

    @Volatile
    var isSessionScreenVisible = false
        private set

    override val canScheduleExact: StateFlow<Boolean> = MutableStateFlow(true).asStateFlow()

    init {
        scope.launch {
            permissionManager.notification
                .drop(1)
                .filter { it == PermissionStatus.GRANTED }
                .collectCatching(
                    block = { reschedule() },
                    catch = { throwable -> log(tag).e(throwable) { "Bell permission watch failed" } },
                )
        }
    }

    override suspend fun reschedule() = withContextCatching(
        context = Dispatchers.Default,
        block = {
            val now = clock.now().toLocalDateTime(TimeZone.currentSystemDefault())
            planBells(now)
                .onSuccess { apply(it) }
                .onFailure { throwable -> log(tag).e(throwable) { "Bell planning failed" } }
            Unit
        },
        catch = { throwable -> log(tag).e(throwable) { "Bell reschedule failed" } },
    )

    override suspend fun apply(plan: BellPlan) = withContextCatching(
        context = Dispatchers.Default,
        block = {
            mutex.withLock {
                IosNotifications.removeAll(IosNotifications.PREFIX_BELL_DAILY)
                val marks = if (IosNotifications.canNotify()) plan.dailyMarks else emptyList()
                if (marks.isNotEmpty()) {
                    val sound = IosNotifications.soundOf(plan.bellId)
                    val body = getString(Res.string.bell_mindfulness_body)
                    marks.forEachIndexed { index, mark ->
                        val content = UNMutableNotificationContent().apply {
                            setTitle(getString(Res.string.bell_mindfulness_title, time24(mark.time)))
                            setBody(body)
                            setSound(sound)
                            setCategoryIdentifier(IosNotifications.CATEGORY_MINDFULNESS)
                            setUserInfo(mapOf(NotificationLink.EXTRA_KEY to NotificationLink.MindfulnessBell.encode()))
                        }
                        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(mark.toDateComponents(), repeats = true)
                        IosNotifications.add(IosNotifications.PREFIX_BELL_DAILY + index, content, trigger)
                    }
                }
                log(tag).i { "Mindfulness bells: ${marks.size} repeating marks" }
            }
        },
        catch = { throwable -> log(tag).e(throwable) { "Mindfulness bell apply failed" } },
    )

    override suspend fun scheduleSessionBells(
        endAt: Instant,
        durationMinutes: Int,
        intervalMinutes: Int?,
        intervalBellId: String,
        endBellId: String,
    ) = withContextCatching(
        context = Dispatchers.Default,
        block = {
            mutex.withLock {
                IosNotifications.removeAll(IosNotifications.PREFIX_BELL_SESSION, isDeliveredRemoved = true)
                val now = clock.now()
                val zone = TimeZone.currentSystemDefault()
                val body = getString(Res.string.bell_session_body)
                val marks = sessionBellMarks(now, endAt, durationMinutes, intervalMinutes)
                marks.forEachIndexed { index, mark ->
                    val title = if (mark.isEnd) Res.string.bell_session_end_title else Res.string.bell_session_interval_title
                    val content = UNMutableNotificationContent().apply {
                        setTitle(getString(title, time24(mark.at.toLocalDateTime(zone).time)))
                        setBody(body)
                        setSound(IosNotifications.soundOf(if (mark.isEnd) endBellId else intervalBellId))
                    }
                    val seconds = (mark.at - now).inWholeMilliseconds / MILLIS_PER_SECOND
                    val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(maxOf(seconds, MIN_SECONDS), repeats = false)
                    IosNotifications.add(IosNotifications.PREFIX_BELL_SESSION + index, content, trigger)
                }
                log(tag).i { "Session bells: ${marks.size} until $endAt" }
            }
        },
        catch = { throwable -> log(tag).e(throwable) { "Session bells failed" } },
    )

    override suspend fun cancelSessionBells() = withContextCatching(
        context = Dispatchers.Default,
        block = { mutex.withLock { IosNotifications.removeAll(IosNotifications.PREFIX_BELL_SESSION, isDeliveredRemoved = true) } },
        catch = { throwable -> log(tag).e(throwable) { "Session bell cancel failed" } },
    )

    override fun setSessionScreenVisible(isVisible: Boolean) {
        isSessionScreenVisible = isVisible
    }

    companion object {
        private const val MILLIS_PER_SECOND = 1000.0
        private const val MIN_SECONDS = 1.0
    }
}
