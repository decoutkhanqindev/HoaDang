package com.decoutkhanqindev.hoadang.core.designsystem.components

data class AppMonthGridCell(
    val primary: String,
    val secondary: String,
    val isSecondaryAccent: Boolean,
    val isInMonth: Boolean,
    val isSunday: Boolean,
    val isFullMoon: Boolean,
    val isNewMoon: Boolean,
    val hasOccasion: Boolean,
    val hasAnniversary: Boolean,
    val isDayOff: Boolean,
    val contentDescription: String,
)
