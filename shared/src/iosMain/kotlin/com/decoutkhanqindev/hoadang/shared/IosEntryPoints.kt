package com.decoutkhanqindev.hoadang.shared

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.domain.scheduler.BellScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.PurgeOldOfferingChecksUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SkipMindfulnessBellsUseCase
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import com.decoutkhanqindev.hoadang.core.platform.bell.IosBellManager
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.platform.reminder.IosNotifications
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink
import com.decoutkhanqindev.hoadang.core.platform.screen.SystemBarsManager
import com.decoutkhanqindev.hoadang.shared.navigation.allowedFromOutside
import com.decoutkhanqindev.hoadang.shared.navigation.toLaunchTarget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.koin.mp.KoinPlatform
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSSystemTimeZoneDidChangeNotification
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UIKit.UIApplicationSignificantTimeChangeNotification
import platform.UIKit.UIApplicationWillEnterForegroundNotification
import platform.UIKit.UIContentSizeCategoryDidChangeNotification
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationPresentationOptionBanner
import platform.UserNotifications.UNNotificationPresentationOptionList
import platform.UserNotifications.UNNotificationPresentationOptionSound
import platform.UserNotifications.UNNotificationPresentationOptions
import platform.UserNotifications.UNNotificationResponse
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.darwin.NSObject
import kotlin.time.Clock

internal object IosEntryPoints : Tag {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val launchTargets = MutableStateFlow<LaunchTarget?>(null)
    val systemFontScale = MutableStateFlow(fontScaleOf(UIApplication.sharedApplication.preferredContentSizeCategory))
    private val notificationDelegate = NotificationDelegate()
    private var observers: List<Any> = emptyList()
    private var isLaunchTracked = false
    private const val ICON_LAUNCH_GRACE_MILLIS = 1_500L

    private inline fun <reified T : Any> get(): T = KoinPlatform.getKoin().get()

    fun onAppLaunched() {
        UNUserNotificationCenter.currentNotificationCenter().delegate = notificationDelegate
        scope.launch {
            withContextCatching(
                block = { IosNotifications.registerCategories() },
                catch = { throwable -> log(tag).e(throwable) { "Notification categories not registered" } },
            )
        }
        rescheduleAll()
        scope.launch { get<PortraitManager>().cleanTemp() }
        scope.launch {
            get<PurgeOldOfferingChecksUseCase>()(Clock.System.todayIn(TimeZone.currentSystemDefault()))
                .onFailure { throwable -> log(tag).w(throwable) { "Purge old offering checks failed" } }
        }
        val center = NSNotificationCenter.defaultCenter
        observers.forEach(center::removeObserver)
        observers = listOf(
            UIApplicationWillEnterForegroundNotification,
            UIApplicationSignificantTimeChangeNotification,
            NSSystemTimeZoneDidChangeNotification,
        ).map { name -> center.addObserverForName(name, null, null) { rescheduleAll() } } +
            center.addObserverForName(UIApplicationDidBecomeActiveNotification, null, null) { trackLaunch(link = null, widgetType = null, target = null) } +
            center.addObserverForName(UIContentSizeCategoryDidChangeNotification, null, null) {
                systemFontScale.value = fontScaleOf(UIApplication.sharedApplication.preferredContentSizeCategory)
            }
    }

    private fun rescheduleAll() {
        scope.launch {
            get<ReminderScheduler>().reschedule()
            get<BellScheduler>().reschedule()
            get<WidgetUpdater>().refresh()
        }
    }

    private fun presentationOf(notification: UNNotification): UNNotificationPresentationOptions {
        val isSessionBell = notification.request.identifier.startsWith(IosNotifications.PREFIX_BELL_SESSION)
        return if (isSessionBell && get<IosBellManager>().isSessionScreenVisible) {
            UNNotificationPresentationOptionList
        } else {
            UNNotificationPresentationOptionBanner or UNNotificationPresentationOptionList or UNNotificationPresentationOptionSound
        }
    }

    private fun onResponse(center: UNUserNotificationCenter, response: UNNotificationResponse, completion: () -> Unit) {
        val request = response.notification.request
        when (response.actionIdentifier) {
            IosNotifications.ACTION_SKIP_TODAY -> {
                scope.launch(Dispatchers.Main) {
                    get<SkipMindfulnessBellsUseCase>()(Clock.System.todayIn(TimeZone.currentSystemDefault()))
                        .onFailure { throwable -> log(tag).e(throwable) { "Skip mindfulness bells failed" } }
                    center.removeDeliveredNotificationsWithIdentifiers(listOf(request.identifier))
                    completion()
                }
                return
            }
            IosNotifications.ACTION_SUTRAS -> open(NotificationLink.Sutras)
            else -> (request.content.userInfo[NotificationLink.EXTRA_KEY] as? String)?.let(NotificationLink::decode)?.let(::open)
        }
        completion()
    }

    private fun open(link: NotificationLink) {
        val target = link.toLaunchTarget().allowedFromOutside()
        launchTargets.value = target
        trackLaunch(link = link, widgetType = null, target = target)
    }

    fun attachStatusBar(host: StatusBarHostViewController) {
        scope.launch(Dispatchers.Main) {
            get<SystemBarsManager>().isDarkBackground.collectCatching(
                block = { host.isDarkBackground = it },
                catch = { throwable -> log(tag).e(throwable) { "Status bar style update failed" } },
            )
        }
    }

    fun openWidget(widgetType: String, target: LaunchTarget) {
        launchTargets.value = target
        trackLaunch(link = null, widgetType = widgetType, target = target)
    }

    private fun trackLaunch(link: NotificationLink?, widgetType: String?, target: LaunchTarget?) {
        if (link == null && widgetType == null) {
            if (isLaunchTracked) return
            scope.launch(Dispatchers.Main) {
                delay(ICON_LAUNCH_GRACE_MILLIS)
                if (isLaunchTracked) return@launch
                isLaunchTracked = true
                trackAfterSettingsRead(launchEventsOf(null, null, target), get(), get())
            }
            return
        }
        isLaunchTracked = true
        val events = launchEventsOf(link, widgetType, target)
        scope.launch { trackAfterSettingsRead(events, get(), get()) }
    }

    private class NotificationDelegate : NSObject(), UNUserNotificationCenterDelegateProtocol {
        override fun userNotificationCenter(
            center: UNUserNotificationCenter,
            willPresentNotification: UNNotification,
            withCompletionHandler: (UNNotificationPresentationOptions) -> Unit,
        ) {
            withCompletionHandler(presentationOf(willPresentNotification))
        }

        override fun userNotificationCenter(
            center: UNUserNotificationCenter,
            didReceiveNotificationResponse: UNNotificationResponse,
            withCompletionHandler: () -> Unit,
        ) {
            onResponse(center, didReceiveNotificationResponse, withCompletionHandler)
        }
    }
}
