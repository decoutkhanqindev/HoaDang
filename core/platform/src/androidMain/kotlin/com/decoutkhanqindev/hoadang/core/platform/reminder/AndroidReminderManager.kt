package com.decoutkhanqindev.hoadang.core.platform.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.domain.model.PlannedNotification
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanRemindersUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.core.platform.resources.Res
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_action_tung_kinh
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_channel_anniversaries
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_channel_moon_days
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_channel_occasions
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
import org.jetbrains.compose.resources.getString
import kotlin.time.Clock

class AndroidReminderManager(
    private val context: Context,
    private val planReminders: PlanRemindersUseCase,
    private val notificationIcon: Int,
    permissionManager: PermissionManager,
    private val clock: Clock = Clock.System,
) : ReminderManager, Tag {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val notificationManager = context.getSystemService(NotificationManager::class.java)
    private val store = context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)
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
            val contents = if (canNotify()) plan.map { strings.contentOf(it, zone) } else emptyList()
            mutex.withLock {
                val scheduled = scheduledFingerprints().filterKeys(::isPending)
                val diff = ReminderDiff.of(scheduled, contents.associate { it.id to it.fingerprint })
                diff.toCancel.forEach(::cancel)
                contents.filter { it.id in diff.toSchedule }.forEach(::schedule)
                saveFingerprints(contents.associate { it.id to it.fingerprint })
                log(tag).i { "Reminders: ${diff.toSchedule.size} set, ${diff.toCancel.size} cancelled, ${contents.size} total" }
            }
        },
        catch = { throwable -> log(tag).e(throwable) { "Reminder apply failed" } },
    )

    override suspend fun cancelAll() = withContextCatching(
        context = Dispatchers.Default,
        block = {
            mutex.withLock {
                scheduledFingerprints().keys.forEach(::cancel)
                saveFingerprints(emptyMap())
            }
        },
        catch = { throwable -> log(tag).e(throwable) { "Reminder cancel failed" } },
    )

    suspend fun show(intent: Intent) {
        val content = contentOf(intent)
        if (content == null) {
            log(tag).w { "Reminder alarm without content dropped" }
            return
        }
        show(content)
    }

    suspend fun show(content: ReminderContent) = withContextCatching(
        context = Dispatchers.Default,
        block = {
            if (!canNotify()) {
                log(tag).w { "Notifications are off, reminder ${content.id} dropped" }
                return@withContextCatching
            }
            ensureChannels()
            val notificationId = content.id.hashCode()
            val openRequestCode = "${content.id}$REQUEST_OPEN".hashCode()
            val sutrasRequestCode = "${content.id}$REQUEST_SUTRAS".hashCode()
            val notification = Notification.Builder(context, content.channel.id)
                .setSmallIcon(notificationIcon)
                .setContentTitle(content.title)
                .setContentText(content.body)
                .setStyle(Notification.BigTextStyle().bigText(content.body))
                .setAutoCancel(true)
                .setContentIntent(openIntent(openRequestCode, content.link))
                .apply {
                    if (content.hasSutraAction) {
                        addAction(
                            Notification.Action.Builder(
                                null,
                                getString(Res.string.reminder_action_tung_kinh),
                                openIntent(sutrasRequestCode, NotificationLink.Sutras),
                            ).build()
                        )
                    }
                }
                .build()
            notificationManager.notify(notificationId, notification)
        },
        catch = { throwable -> log(tag).e(throwable) { "Reminder notification failed" } },
    )

    private fun contentOf(intent: Intent): ReminderContent? {
        val id = intent.getStringExtra(EXTRA_ID) ?: return null
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return null
        val channel = ReminderChannel.entries.firstOrNull { it.id == intent.getStringExtra(EXTRA_CHANNEL) } ?: return null
        val link = intent.getStringExtra(EXTRA_LINK)?.let(NotificationLink::decode) ?: return null
        return ReminderContent(
            id = id,
            atEpochMillis = intent.getLongExtra(EXTRA_AT, 0L),
            title = title,
            body = intent.getStringExtra(EXTRA_BODY).orEmpty(),
            channel = channel,
            link = link,
            hasSutraAction = intent.getBooleanExtra(EXTRA_SUTRA_ACTION, false),
        )
    }

    private fun schedule(content: ReminderContent) {
        val alarm = alarmIntent(content.id)
            .putExtra(EXTRA_AT, content.atEpochMillis)
            .putExtra(EXTRA_TITLE, content.title)
            .putExtra(EXTRA_BODY, content.body)
            .putExtra(EXTRA_CHANNEL, content.channel.id)
            .putExtra(EXTRA_LINK, content.link.encode())
            .putExtra(EXTRA_SUTRA_ACTION, content.hasSutraAction)
        val pending = PendingIntent.getBroadcast(context, 0, alarm, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, content.atEpochMillis, pending)
    }

    private fun cancel(id: String) {
        existingAlarm(id)?.let { pending ->
            alarmManager.cancel(pending)
            pending.cancel()
        }
    }

    private fun isPending(id: String): Boolean = existingAlarm(id) != null

    private fun existingAlarm(id: String): PendingIntent? =
        PendingIntent.getBroadcast(context, 0, alarmIntent(id), PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)

    private fun alarmIntent(id: String): Intent = Intent(ACTION_REMINDER)
        .setPackage(context.packageName)
        .setData(Uri.Builder().scheme(SCHEME).authority(AUTHORITY_REMINDER).appendPath(id).build())
        .putExtra(EXTRA_ID, id)

    private fun openIntent(requestCode: Int, link: NotificationLink): PendingIntent {
        val open = (context.packageManager.getLaunchIntentForPackage(context.packageName) ?: Intent())
            .setPackage(context.packageName)
            .putExtra(NotificationLink.EXTRA_KEY, link.encode())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        return PendingIntent.getActivity(context, requestCode, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun canNotify(): Boolean {
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return hasPermission && notificationManager.areNotificationsEnabled()
    }

    private suspend fun ensureChannels() {
        notificationManager.createNotificationChannels(
            listOf(
                NotificationChannel(
                    ReminderChannel.MOON_DAYS.id,
                    getString(Res.string.reminder_channel_moon_days),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
                NotificationChannel(
                    ReminderChannel.OCCASIONS.id,
                    getString(Res.string.reminder_channel_occasions),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
                NotificationChannel(
                    ReminderChannel.ANNIVERSARIES.id,
                    getString(Res.string.reminder_channel_anniversaries),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            )
        )
    }

    private fun scheduledFingerprints(): Map<String, String> =
        store.getStringSet(KEY_SCHEDULED, emptySet()).orEmpty().mapNotNull { entry ->
            val split = entry.indexOf(FINGERPRINT_SEPARATOR)
            if (split < 0) null else entry.substring(0, split) to entry.substring(split + 1)
        }.toMap()

    private fun saveFingerprints(fingerprints: Map<String, String>) {
        store.edit()
            .putStringSet(KEY_SCHEDULED, fingerprints.map { (id, fingerprint) -> "$id$FINGERPRINT_SEPARATOR$fingerprint" }.toSet())
            .apply()
    }

    companion object {
        const val ACTION_REMINDER = "com.decoutkhanqindev.hoadang.action.REMINDER"
        private const val SCHEME = "hoadang"
        private const val AUTHORITY_REMINDER = "reminder"
        private const val REQUEST_OPEN = ":open"
        private const val REQUEST_SUTRAS = ":sutras"
        private const val STORE_NAME = "platform_reminders"
        private const val KEY_SCHEDULED = "scheduled"
        private const val FINGERPRINT_SEPARATOR = '\u0002'
        private const val EXTRA_ID = "reminder_id"
        private const val EXTRA_AT = "reminder_at"
        private const val EXTRA_TITLE = "reminder_title"
        private const val EXTRA_BODY = "reminder_body"
        private const val EXTRA_CHANNEL = "reminder_channel"
        private const val EXTRA_LINK = "reminder_link"
        private const val EXTRA_SUTRA_ACTION = "reminder_sutra_action"
    }
}
