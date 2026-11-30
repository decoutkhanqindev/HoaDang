package com.decoutkhanqindev.hoadang.shared.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.decoutkhanqindev.hoadang.core.ui.LocalScreenAnimatedScope

@Composable
internal fun rememberScreenAnimatedScopeNavEntryDecorator(): NavEntryDecorator<NavKey> = remember {
    NavEntryDecorator { entry ->
        CompositionLocalProvider(LocalScreenAnimatedScope provides LocalNavAnimatedContentScope.current) {
            entry.Content()
        }
    }
}
