package com.decoutkhanqindev.hoadang.core.datastore.model

import kotlin.time.Instant
import kotlinx.serialization.Serializable

@Serializable
data class ActiveMeditation(
    val startedAt: Instant,
    val plannedSeconds: Int,
    val pausedAt: Instant? = null,
    val pausedTotalSeconds: Int = 0
)
