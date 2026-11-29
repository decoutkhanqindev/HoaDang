package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.ui.unit.Dp

data class AppWheelColumn(
    val items: List<String>,
    val selectedIndex: Int,
    val label: String,
    val width: Dp,
    val isLooping: Boolean = false,
    val isInvalid: Boolean = false,
)
