package com.decoutkhanqindev.hoadang.shared.navigation

import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue

internal fun launchBackStack(launchTarget: LaunchTarget?): List<AppDestination> =
    listOf(AppDestination.MainDestination((launchTarget?.tab ?: MainTabValue.TODAY).name)) +
        listOfNotNull(launchTarget?.destination)

internal fun LaunchTarget.allowedFromOutside(): LaunchTarget = copy(
    destination = destination?.takeIf {
        it is AppDestination.MemorialDestination ||
            it is AppDestination.FestivalDestination ||
            it is AppDestination.PrayerDestination ||
            it is AppDestination.EventFormDestination ||
            it is AppDestination.SutrasDestination ||
            it is AppDestination.MindfulnessBellDestination
    },
)
