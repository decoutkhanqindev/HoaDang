package com.decoutkhanqindev.hoadang.core.navigation

enum class MainTabValue(val destination: AppDestination) {
    TODAY(AppDestination.TodayDestination),
    CALENDAR(AppDestination.CalendarDestination),
    MEMORIALS(AppDestination.MemorialsDestination),
    FESTIVALS(AppDestination.FestivalsDestination),
    PRAYERS(AppDestination.PrayersDestination),
    PRACTICE(AppDestination.PracticeDestination)
}
