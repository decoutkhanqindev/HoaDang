package com.decoutkhanqindev.hoadang.core.platform.reminder

import com.decoutkhanqindev.hoadang.core.domain.model.NotificationTarget
import kotlinx.datetime.LocalDate

sealed interface NotificationLink {
    data class Target(val target: NotificationTarget) : NotificationLink

    data object Sutras : NotificationLink

    data object MindfulnessBell : NotificationLink

    fun encode(): String = when (this) {
        Sutras -> KIND_SUTRAS
        MindfulnessBell -> KIND_MINDFULNESS
        is Target -> when (val target = target) {
            is NotificationTarget.Prayer -> listOf(KIND_PRAYER, target.prayerId.orEmpty(), target.date.toString())
            is NotificationTarget.Festival -> listOf(KIND_FESTIVAL, target.occasionId)
            is NotificationTarget.Memorial -> listOf(KIND_MEMORIAL, target.deceasedId.toString())
            is NotificationTarget.PersonalEvent -> listOf(KIND_EVENT, target.eventId.toString())
        }.joinToString(SEPARATOR)
    }

    companion object {
        const val EXTRA_KEY = "notification_link"
        private const val SEPARATOR = "|"
        private const val KIND_SUTRAS = "sutras"
        private const val KIND_MINDFULNESS = "mindfulness"
        private const val KIND_PRAYER = "prayer"
        private const val KIND_FESTIVAL = "festival"
        private const val KIND_MEMORIAL = "memorial"
        private const val KIND_EVENT = "event"

        fun decode(raw: String): NotificationLink? {
            val parts = raw.split(SEPARATOR)
            val target = when (parts.first()) {
                KIND_SUTRAS -> return Sutras.takeIf { parts.size == 1 }
                KIND_MINDFULNESS -> return MindfulnessBell.takeIf { parts.size == 1 }
                KIND_PRAYER -> if (parts.size == 3) {
                    parseDateOrNull(parts[2])?.let { NotificationTarget.Prayer(parts[1].ifEmpty { null }, it) }
                } else {
                    null
                }
                KIND_FESTIVAL -> parts.getOrNull(1)?.takeIf { parts.size == 2 && it.isNotEmpty() }?.let {
                    NotificationTarget.Festival(it)
                }
                KIND_MEMORIAL -> parts.getOrNull(1)?.takeIf { parts.size == 2 }?.toLongOrNull()?.let {
                    NotificationTarget.Memorial(it)
                }
                KIND_EVENT -> parts.getOrNull(1)?.takeIf { parts.size == 2 }?.toLongOrNull()?.let {
                    NotificationTarget.PersonalEvent(it)
                }
                else -> null
            }
            return target?.let(::Target)
        }

        private fun parseDateOrNull(raw: String): LocalDate? = try {
            LocalDate.parse(raw)
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}
