package com.decoutkhanqindev.hoadang.core.platform.reminder

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.domain.model.BellMark
import com.decoutkhanqindev.hoadang.core.platform.resources.Res
import com.decoutkhanqindev.hoadang.core.platform.resources.bell_action_skip_today
import com.decoutkhanqindev.hoadang.core.platform.resources.reminder_action_tung_kinh
import com.decoutkhanqindev.hoadang.core.platform.sound.IosSoundResources
import com.decoutkhanqindev.hoadang.core.platform.toNSData
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.getString
import platform.Foundation.NSData
import platform.Foundation.NSDateComponents
import platform.Foundation.NSFileManager
import platform.Foundation.NSLibraryDirectory
import platform.Foundation.NSUserDomainMask
import platform.Foundation.URLByAppendingPathComponent
import platform.Foundation.dataWithContentsOfURL
import platform.Foundation.writeToURL
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationAction
import platform.UserNotifications.UNNotificationActionOptionForeground
import platform.UserNotifications.UNNotificationActionOptionNone
import platform.UserNotifications.UNNotificationCategory
import platform.UserNotifications.UNNotificationCategoryOptionNone
import platform.UserNotifications.UNNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume

@OptIn(ExperimentalForeignApi::class)
object IosNotifications : Tag {
    const val PREFIX_REMINDER = "reminder:"
    const val PREFIX_BELL_DAILY = "bell:daily:"
    const val PREFIX_BELL_SESSION = "bell:session:"
    const val ACTION_SUTRAS = "open_sutras"
    const val ACTION_SKIP_TODAY = "skip_today"
    internal const val CATEGORY_SUTRAS = "sutras"
    internal const val CATEGORY_MINDFULNESS = "mindfulness"
    internal const val KEY_FINGERPRINT = "fingerprint"
    private const val SOUNDS_DIR = "Sounds"
    private val ALLOWED = setOf(
        UNAuthorizationStatusAuthorized,
        UNAuthorizationStatusProvisional,
        UNAuthorizationStatusEphemeral,
    )

    private val center: UNUserNotificationCenter
        get() = UNUserNotificationCenter.currentNotificationCenter()

    suspend fun registerCategories() {
        val sutrasTitle = getString(Res.string.reminder_action_tung_kinh)
        val skipTitle = getString(Res.string.bell_action_skip_today)
        val sutras = UNNotificationCategory.categoryWithIdentifier(
            identifier = CATEGORY_SUTRAS,
            actions = listOf(
                UNNotificationAction.actionWithIdentifier(
                    identifier = ACTION_SUTRAS,
                    title = sutrasTitle,
                    options = UNNotificationActionOptionForeground,
                ),
            ),
            intentIdentifiers = emptyList<String>(),
            options = UNNotificationCategoryOptionNone,
        )
        val mindfulness = UNNotificationCategory.categoryWithIdentifier(
            identifier = CATEGORY_MINDFULNESS,
            actions = listOf(
                UNNotificationAction.actionWithIdentifier(
                    identifier = ACTION_SKIP_TODAY,
                    title = skipTitle,
                    options = UNNotificationActionOptionNone,
                ),
            ),
            intentIdentifiers = emptyList<String>(),
            options = UNNotificationCategoryOptionNone,
        )
        center.setNotificationCategories(setOf(sutras, mindfulness))
    }

    internal suspend fun canNotify(): Boolean = suspendCancellableCoroutine { continuation ->
        center.getNotificationSettingsWithCompletionHandler { settings ->
            continuation.resume(settings?.authorizationStatus in ALLOWED)
        }
    }

    internal suspend fun pending(prefix: String): List<UNNotificationRequest> = suspendCancellableCoroutine { continuation ->
        center.getPendingNotificationRequestsWithCompletionHandler { requests ->
            continuation.resume(
                requests.orEmpty().filterIsInstance<UNNotificationRequest>().filter { it.identifier.startsWith(prefix) },
            )
        }
    }

    internal suspend fun add(identifier: String, content: UNNotificationContent, trigger: UNNotificationTrigger) =
        suspendCancellableCoroutine { continuation ->
            val request = UNNotificationRequest.requestWithIdentifier(identifier, content, trigger)
            center.addNotificationRequest(request) { error ->
                if (error != null) log(tag).w { "Notification $identifier not added: ${error.localizedDescription}" }
                continuation.resume(Unit)
            }
        }

    internal fun remove(identifiers: Collection<String>) {
        if (identifiers.isNotEmpty()) center.removePendingNotificationRequestsWithIdentifiers(identifiers.toList())
    }

    internal suspend fun removeAll(prefix: String, isDeliveredRemoved: Boolean = false) {
        remove(pending(prefix).map { it.identifier })
        if (!isDeliveredRemoved) return
        val delivered = suspendCancellableCoroutine { continuation ->
            center.getDeliveredNotificationsWithCompletionHandler { notifications ->
                continuation.resume(
                    notifications.orEmpty().filterIsInstance<UNNotification>().map { it.request.identifier }.filter { it.startsWith(prefix) },
                )
            }
        }
        if (delivered.isNotEmpty()) center.removeDeliveredNotificationsWithIdentifiers(delivered)
    }

    private val checkedSounds = mutableSetOf<String>()
    private val soundsLock = Mutex()

    @OptIn(ExperimentalResourceApi::class)
    internal suspend fun soundOf(soundId: String): UNNotificationSound = withContextCatching(
        context = Dispatchers.IO,
        block = {
            val fileName = IosSoundResources.fileNameOf(soundId)
            soundsLock.withLock {
                if (soundId !in checkedSounds) {
                    copySound(soundId, fileName)
                    checkedSounds += soundId
                }
            }
            UNNotificationSound.soundNamed(fileName)
        },
        catch = { throwable ->
            log(tag).w(throwable) { "Notification sound $soundId unavailable, default sound used" }
            UNNotificationSound.defaultSound
        },
    )

    @OptIn(ExperimentalResourceApi::class)
    private suspend fun copySound(soundId: String, fileName: String) {
        val path = IosSoundResources.pathOf(soundId) ?: error("Unknown sound $soundId")
        val sourceData = Res.readBytes(path).toNSData()
        val manager = NSFileManager.defaultManager
        val library = manager.URLForDirectory(
            directory = NSLibraryDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        ) ?: error("Library directory unavailable")
        val directory = library.URLByAppendingPathComponent(SOUNDS_DIR) ?: error("Sounds directory unavailable")
        val target = directory.URLByAppendingPathComponent(fileName) ?: error("Sound path unavailable")
        val isSame = manager.fileExistsAtPath(target.path.orEmpty()) && NSData.dataWithContentsOfURL(target) == sourceData
        if (isSame) return
        manager.createDirectoryAtURL(directory, withIntermediateDirectories = true, attributes = null, error = null)
        if (!sourceData.writeToURL(target, atomically = true)) error("Sound $soundId not copied")
    }
}

internal val DayOfWeek.appleWeekday: Int
    get() = isoDayNumber % 7 + 1

internal fun LocalDateTime.toDateComponents(): NSDateComponents = NSDateComponents().also {
    it.year = year.toLong()
    it.month = month.number.toLong()
    it.day = day.toLong()
    it.hour = hour.toLong()
    it.minute = minute.toLong()
}

internal fun BellMark.toDateComponents(): NSDateComponents = NSDateComponents().also {
    it.hour = time.hour.toLong()
    it.minute = time.minute.toLong()
    dayOfWeek?.let { day -> it.weekday = day.appleWeekday.toLong() }
}
