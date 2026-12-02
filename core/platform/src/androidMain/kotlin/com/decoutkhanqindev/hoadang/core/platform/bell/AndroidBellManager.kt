package com.decoutkhanqindev.hoadang.core.platform.bell

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.time24
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.domain.model.BellPlan
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.PlanBellsUseCase
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import com.decoutkhanqindev.hoadang.core.platform.reminder.canPostNotifications
import com.decoutkhanqindev.hoadang.core.platform.reminder.openAppIntent
import com.decoutkhanqindev.hoadang.core.platform.resources.Res
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_action_skip_today
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_channel_mindfulness
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_channel_session
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_channel_session_silent
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_mindfulness_body
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_mindfulness_title
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_session_body
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_session_end_title
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_session_interval_title
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_sound_bell_family
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_sound_bell_small
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_sound_bell_temple
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_sound_khanh
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_sound_mo_three
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundResources
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import kotlin.time.Clock
import kotlin.time.Instant

class AndroidBellManager(
    private val context: Context,
    private val planBells: PlanBellsUseCase,
    private val notificationIcon: Int,
    permissionManager: PermissionManager,
    private val clock: Clock = Clock.System,
) : BellManager, Tag {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val notificationManager = context.getSystemService(NotificationManager::class.java)
    private val store = context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)
    private val sessionMutex = Mutex()

    @Volatile
    private var isSessionScreenVisible = false

    override val canScheduleExact: StateFlow<Boolean> = permissionManager.exactAlarm

    init {
        scope.launch {
            combine(permissionManager.notification, permissionManager.exactAlarm) { notification, exact -> notification to exact }
                .distinctUntilChanged()
                .drop(1)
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
            val nextAt = plan.nextAt
            if (nextAt == null || !context.canPostNotifications(notificationManager)) {
                cancelAlarm(bellIntent(SEGMENT_MINDFULNESS))
                log(tag).i { "Mindfulness bell off" }
            } else {
                val atMillis = nextAt.toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()
                val alarm = bellIntent(SEGMENT_MINDFULNESS).putExtra(EXTRA_SOUND, plan.bellId).putExtra(EXTRA_AT, atMillis)
                setAlarm(atMillis, broadcast(alarm))
                log(tag).i { "Mindfulness bell at $nextAt" }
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
            sessionMutex.withLock {
                cancelSession()
                val marks = sessionBellMarks(clock.now(), endAt, durationMinutes, intervalMinutes)
                marks.forEachIndexed { index, mark ->
                    val atMillis = mark.at.toEpochMilliseconds()
                    val alarm = bellIntent(SEGMENT_SESSION, index.toString())
                        .putExtra(EXTRA_SOUND, if (mark.isEnd) endBellId else intervalBellId)
                        .putExtra(EXTRA_AT, atMillis)
                        .putExtra(EXTRA_IS_END, mark.isEnd)
                    setAlarm(atMillis, broadcast(alarm))
                }
                store.edit().putInt(KEY_SESSION_COUNT, marks.size).apply()
                log(tag).i { "Session bells: ${marks.size} until $endAt" }
            }
        },
        catch = { throwable -> log(tag).e(throwable) { "Session bells failed" } },
    )

    override suspend fun cancelSessionBells() = withContextCatching(
        context = Dispatchers.Default,
        block = { sessionMutex.withLock { cancelSession() } },
        catch = { throwable -> log(tag).e(throwable) { "Session bell cancel failed" } },
    )

    override fun setSessionScreenVisible(isVisible: Boolean) {
        isSessionScreenVisible = isVisible
    }

    fun isSkipToday(intent: Intent): Boolean = intent.data?.pathSegments?.firstOrNull() == SEGMENT_SKIP_TODAY

    fun dismissMindfulness() {
        notificationManager.cancel(NOTIFICATION_MINDFULNESS)
    }

    suspend fun ring(intent: Intent) = withContextCatching(
        context = Dispatchers.Default,
        block = {
            val sound = intent.getStringExtra(EXTRA_SOUND)?.takeIf { it in BELL_SOUNDS } ?: DEFAULT_BELL
            val atMillis = intent.getLongExtra(EXTRA_AT, clock.now().toEpochMilliseconds())
            when (intent.data?.pathSegments?.firstOrNull()) {
                SEGMENT_MINDFULNESS -> try {
                    notifyMindfulness(sound, atMillis)
                } finally {
                    reschedule()
                }
                SEGMENT_SESSION -> notifySession(sound, atMillis, intent.getBooleanExtra(EXTRA_IS_END, false))
                else -> log(tag).w { "Unknown bell alarm ${intent.data}" }
            }
        },
        catch = { throwable -> log(tag).e(throwable) { "Bell notification failed" } },
    )

    private suspend fun notifyMindfulness(sound: String, atMillis: Long) {
        if (!context.canPostNotifications(notificationManager)) {
            log(tag).w { "Notifications are off, mindfulness bell dropped" }
            return
        }
        val notification = Notification.Builder(context, mindfulnessChannel(sound))
            .setSmallIcon(notificationIcon)
            .setContentTitle(getString(Res.string.bell_mindfulness_title, timeOf(atMillis)))
            .setContentText(getString(Res.string.bell_mindfulness_body))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setWhen(atMillis)
            .setShowWhen(true)
            .setAutoCancel(true)
            .setContentIntent(context.openAppIntent(REQUEST_OPEN_MINDFULNESS, NotificationLink.MindfulnessBell))
            .addAction(
                Notification.Action.Builder(
                    null,
                    getString(Res.string.bell_action_skip_today),
                    broadcast(bellIntent(SEGMENT_SKIP_TODAY)),
                ).build(),
            )
            .build()
        notificationManager.notify(NOTIFICATION_MINDFULNESS, notification)
    }

    private suspend fun notifySession(sound: String, atMillis: Long, isEnd: Boolean) {
        if (!context.canPostNotifications(notificationManager)) {
            log(tag).w { "Notifications are off, session bell dropped" }
            return
        }
        val channel = if (isSessionScreenVisible) sessionSilentChannel() else sessionChannel(sound)
        val title = if (isEnd) Res.string.bell_session_end_title else Res.string.bell_session_interval_title
        val notification = Notification.Builder(context, channel)
            .setSmallIcon(notificationIcon)
            .setContentTitle(getString(title, timeOf(atMillis)))
            .setContentText(getString(Res.string.bell_session_body))
            .setCategory(Notification.CATEGORY_ALARM)
            .setWhen(atMillis)
            .setShowWhen(true)
            .setAutoCancel(true)
            .setContentIntent(context.openAppIntent(REQUEST_OPEN_SESSION, null))
            .build()
        notificationManager.notify(NOTIFICATION_SESSION, notification)
    }

    private suspend fun mindfulnessChannel(sound: String): String = soundChannel(
        id = "$CHANNEL_MINDFULNESS_PREFIX$sound",
        name = getString(Res.string.bell_channel_mindfulness, soundName(sound)),
        importance = NotificationManager.IMPORTANCE_DEFAULT,
        sound = sound,
        usage = AudioAttributes.USAGE_NOTIFICATION_EVENT,
    )

    private suspend fun sessionChannel(sound: String): String = soundChannel(
        id = "$CHANNEL_SESSION_PREFIX$sound",
        name = getString(Res.string.bell_channel_session, soundName(sound)),
        importance = NotificationManager.IMPORTANCE_HIGH,
        sound = sound,
        usage = AudioAttributes.USAGE_ALARM,
    )

    private suspend fun sessionSilentChannel(): String {
        if (notificationManager.getNotificationChannel(CHANNEL_SESSION_SILENT) == null) {
            val channel = NotificationChannel(
                CHANNEL_SESSION_SILENT,
                getString(Res.string.bell_channel_session_silent),
                NotificationManager.IMPORTANCE_LOW,
            ).apply { setSound(null, null) }
            notificationManager.createNotificationChannel(channel)
        }
        return CHANNEL_SESSION_SILENT
    }

    private fun soundChannel(id: String, name: String, importance: Int, sound: String, usage: Int): String {
        if (notificationManager.getNotificationChannel(id) == null) {
            val uri = SoundResources.of(sound)?.let { Uri.parse("${SCHEME_RESOURCE}://${context.packageName}/$it") }
            val attributes = AudioAttributes.Builder()
                .setUsage(usage)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            notificationManager.createNotificationChannel(
                NotificationChannel(id, name, importance).apply { setSound(uri, attributes) },
            )
        }
        return id
    }

    private suspend fun soundName(sound: String): String = getString(SOUND_NAMES[sound] ?: Res.string.bell_sound_bell_small)

    private fun timeOf(atMillis: Long): String =
        time24(Instant.fromEpochMilliseconds(atMillis).toLocalDateTime(TimeZone.currentSystemDefault()).time)

    private fun setAlarm(atMillis: Long, operation: PendingIntent) {
        val canBeExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canBeExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, operation)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, operation)
        }
    }

    private fun cancelSession() {
        repeat(store.getInt(KEY_SESSION_COUNT, 0)) { index -> cancelAlarm(bellIntent(SEGMENT_SESSION, index.toString())) }
        store.edit().putInt(KEY_SESSION_COUNT, 0).apply()
    }

    private fun cancelAlarm(intent: Intent) {
        PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)?.let { pending ->
            alarmManager.cancel(pending)
            pending.cancel()
        }
    }

    private fun broadcast(intent: Intent): PendingIntent =
        PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun bellIntent(vararg segments: String): Intent = Intent(ACTION_BELL)
        .setPackage(context.packageName)
        .setData(
            Uri.Builder().scheme(SCHEME).authority(AUTHORITY_BELL)
                .apply { segments.forEach(::appendPath) }
                .build(),
        )

    companion object {
        const val ACTION_BELL = "com.decoutkhanqindev.hoadang.action.BELL"
        private const val SCHEME = "hoadang"
        private const val SCHEME_RESOURCE = "android.resource"
        private const val AUTHORITY_BELL = "bell"
        private const val SEGMENT_MINDFULNESS = "mindfulness"
        private const val SEGMENT_SESSION = "session"
        private const val SEGMENT_SKIP_TODAY = "skip_today"
        private const val STORE_NAME = "platform_bells"
        private const val KEY_SESSION_COUNT = "session_count"
        private const val EXTRA_SOUND = "bell_sound"
        private const val EXTRA_AT = "bell_at"
        private const val EXTRA_IS_END = "bell_is_end"
        private const val CHANNEL_MINDFULNESS_PREFIX = "bell_mindfulness_"
        private const val CHANNEL_SESSION_PREFIX = "bell_session_"
        private const val CHANNEL_SESSION_SILENT = "bell_session_silent"
        private const val NOTIFICATION_MINDFULNESS = 7_001
        private const val NOTIFICATION_SESSION = 7_002
        private const val REQUEST_OPEN_MINDFULNESS = 7_101
        private const val REQUEST_OPEN_SESSION = 7_102
        private const val DEFAULT_BELL = "bell_small"

        private val SOUND_NAMES: Map<String, StringResource> = mapOf(
            "bell_family" to Res.string.bell_sound_bell_family,
            "bell_temple" to Res.string.bell_sound_bell_temple,
            "bell_small" to Res.string.bell_sound_bell_small,
            "khanh" to Res.string.bell_sound_khanh,
            "mo_three" to Res.string.bell_sound_mo_three,
        )
        private val BELL_SOUNDS = SOUND_NAMES.keys
    }
}
