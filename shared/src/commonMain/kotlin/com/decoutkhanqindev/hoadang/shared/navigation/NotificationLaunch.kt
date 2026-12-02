package com.decoutkhanqindev.hoadang.shared.navigation

import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue
import com.decoutkhanqindev.hoadang.core.platform.reminder.NotificationLink

internal fun NotificationLink.toLaunchTarget(): LaunchTarget = when (this) {
    NotificationLink.Sutras -> LaunchTarget(MainTabValue.PRACTICE, AppDestination.SutrasDestination)
    NotificationLink.MindfulnessBell -> LaunchTarget(MainTabValue.PRACTICE, AppDestination.MindfulnessBellDestination)
    is NotificationLink.Target -> when (val target = target) {
        is NotificationTarget.Prayer -> LaunchTarget(
            tab = MainTabValue.TODAY,
            destination = target.prayerId?.let {
                AppDestination.PrayerDestination(prayerId = it, dateIso = target.date.toString(), source = SOURCE_NOTIFICATION)
            },
        )
        is NotificationTarget.Festival ->
            LaunchTarget(MainTabValue.FESTIVALS, AppDestination.FestivalDestination(target.occasionId))
        is NotificationTarget.Memorial ->
            LaunchTarget(MainTabValue.MEMORIALS, AppDestination.MemorialDestination(target.deceasedId))
        is NotificationTarget.PersonalEvent ->
            LaunchTarget(MainTabValue.MEMORIALS, AppDestination.EventFormDestination(eventId = target.eventId))
    }
}

private const val SOURCE_NOTIFICATION = "notification"
