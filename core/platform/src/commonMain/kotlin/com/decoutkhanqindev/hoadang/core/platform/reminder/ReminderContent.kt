package com.decoutkhanqindev.hoadang.core.platform.reminder

data class ReminderContent(
    val id: String,
    val atEpochMillis: Long,
    val title: String,
    val body: String,
    val channel: ReminderChannel,
    val link: NotificationLink,
    val hasSutraAction: Boolean,
) {
    val fingerprint: String
        get() = listOf(atEpochMillis, title, body, channel.id, link.encode(), hasSutraAction).joinToString("\u0001")
}
