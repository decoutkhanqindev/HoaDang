package com.decoutkhanqindev.hoadang.core.ui

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.decoutkhanqindev.hoadang.core.common.log

private const val NAV_TAG = "Navigation"

fun NavBackStack<NavKey>.navigateTo(destination: NavKey, preserveState: Boolean = true) {
    log(NAV_TAG).d { "navigateTo ${destination::class.simpleName}, preserveState=$preserveState, from=${map { it::class.simpleName }}" }
    val existingIndex = indexOfFirst { it::class == destination::class }

    if (preserveState) {
        if (existingIndex >= 0) {
            while (size > existingIndex + 1) removeLastOrNull()
            if (last() != destination) {
                removeLastOrNull()
                add(destination)
            }
        } else {
            val root = first()
            clear()
            add(root)
            if (destination::class != root::class) add(destination)
        }
    } else {
        clear()
        add(destination)
    }
}

fun NavBackStack<NavKey>.navigateBack() {
    log(NAV_TAG).d { "navigateBack, from=${map { it::class.simpleName }}" }
    if (size > 1) removeLastOrNull()
}

fun NavBackStack<NavKey>.replaceLast(destination: NavKey) {
    log(NAV_TAG).d { "replaceLast ${destination::class.simpleName}, from=${map { it::class.simpleName }}" }
    removeLastOrNull()
    add(destination)
}

fun NavBackStack<NavKey>.navigateToStack(destinations: List<NavKey>) {
    if (destinations.isEmpty()) return
    log(NAV_TAG).d { "navigateToStack ${destinations.map { it::class.simpleName }}" }
    navigateTo(destinations.first(), preserveState = false)
    destinations.drop(1).forEach(::add)
}
