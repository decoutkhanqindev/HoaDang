package com.decoutkhanqindev.hoadang.core.platform.reminder

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.domain.model.PlannedNotification
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanRemindersUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationSound
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalForeignApi::class)
class IosReminderManager(
    private val planReminders: PlanRemindersUseCase,
    permissionManager: PermissionManager,
    private val clock: Clock = Clock.System,
) : ReminderManager, Tag {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()

    init {
        scope.launch {
            permissionManager.notification
                .drop(1)
                .filter { it == PermissionStatus.GRANTED }
                .collectCatching(
                    block = { reschedule() },
                    catch = { throwable -> log(tag).e(throwable) { "Permission watch failed" } },
                )
        }
    }

    override suspend fun reschedule() = withContextCatching(
        context = Dispatchers.Default,
        block = {
            val now = clock.now().toLocalDateTime(TimeZone.currentSystemDefault())
            planReminders(now)
                .onSuccess { apply(it) }
                .onFailure { throwable -> log(tag).e(throwable) { "Reminder planning failed" } }
            Unit
        },
        catch = { throwable -> log(tag).e(throwable) { "Reminder reschedule failed" } },
    )

    override suspend fun apply(plan: List<PlannedNotification>) = withContextCatching(
        context = Dispatchers.Default,
        block = {
            val zone = TimeZone.currentSystemDefault()
            val strings = ReminderStrings.load()
            val contents = if (IosNotifications.canNotify()) plan.map { strings.contentOf(it, zone) } else emptyList()
            mutex.withLock {
                val scheduled = IosNotifications.pending(IosNotifications.PREFIX_REMINDER).associate { request ->
                    request.identifier.removePrefix(IosNotifications.PREFIX_REMINDER) to
                        (request.content.userInfo[IosNotifications.KEY_FINGERPRINT] as? String).orEmpty()
                }
                val diff = ReminderDiff.of(scheduled, contents.associate { it.id to it.fingerprint })
                IosNotifications.remove(diff.toCancel.map { IosNotifications.PREFIX_REMINDER + it })
                contents.filter { it.id in diff.toSchedule }.forEach { schedule(it, zone) }
                log(tag).i { "Reminders: ${diff.toSchedule.size} set, ${diff.toCancel.size} cancelled, ${contents.size} total" }
            }
        },
        catch = { throwable -> log(tag).e(throwable) { "Reminder apply failed" } },
    )

    override suspend fun cancelAll() = withContextCatching(
        context = Dispatchers.Default,
        block = {
            mutex.withLock { IosNotifications.removeAll(IosNotifications.PREFIX_REMINDER) }
        },
        catch = { throwable -> log(tag).e(throwable) { "Reminder cancel failed" } },
    )

    private suspend fun schedule(content: ReminderContent, zone: TimeZone) {
        val notification = UNMutableNotificationContent().apply {
            setTitle(content.title)
            setBody(content.body)
            setSound(UNNotificationSound.defaultSound)
            setThreadIdentifier(content.channel.id)
            setUserInfo(
                mapOf(
                    IosNotifications.KEY_FINGERPRINT to content.fingerprint,
                    NotificationLink.EXTRA_KEY to content.link.encode(),
                ),
            )
            if (content.hasSutraAction) setCategoryIdentifier(IosNotifications.CATEGORY_SUTRAS)
        }
        val at = Instant.fromEpochMilliseconds(content.atEpochMillis).toLocalDateTime(zone)
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(at.toDateComponents(), repeats = false)
        IosNotifications.add(IosNotifications.PREFIX_REMINDER + content.id, notification, trigger)
    }
}
