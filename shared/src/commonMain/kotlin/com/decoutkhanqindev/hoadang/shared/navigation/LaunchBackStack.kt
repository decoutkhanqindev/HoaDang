package com.decoutkhanqindev.hoadang.shared.navigation

import com.decoutkhanqindev.hoadang.core.navigation.AppDestination
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import com.decoutkhanqindev.hoadang.core.navigation.MainTabValue

internal fun launchBackStack(launchTarget: LaunchTarget?): List<AppDestination> =
    listOf(AppDestination.MainDestination((launchTarget?.tab ?: MainTabValue.TODAY).name)) +
        listOfNotNull(launchTarget?.destination)
