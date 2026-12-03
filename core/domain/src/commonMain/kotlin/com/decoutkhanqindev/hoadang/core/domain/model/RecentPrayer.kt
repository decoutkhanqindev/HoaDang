package com.decoutkhanqindev.hoadang.core.domain.model

import kotlin.time.Instant

data class RecentPrayer(val prayer: Prayer, val lastOpenedAt: Instant)
