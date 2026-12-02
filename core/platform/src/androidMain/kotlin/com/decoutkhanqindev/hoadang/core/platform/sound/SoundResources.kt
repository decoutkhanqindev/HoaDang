package com.decoutkhanqindev.hoadang.core.platform.sound

import com.decoutkhanqindev.hoadang.core.platform.R

internal object SoundResources {
    private val RESOURCES = mapOf(
        "mo_small" to R.raw.mo_small,
        "mo_large" to R.raw.mo_large,
        "mo_bamboo" to R.raw.mo_bamboo,
        "mo_three" to R.raw.mo_three,
        "bell_small" to R.raw.bell_small,
        "bell_family" to R.raw.bell_family,
        "bell_temple" to R.raw.bell_temple,
        "khanh" to R.raw.khanh,
        "bead" to R.raw.bead,
    )

    fun of(id: String): Int? = RESOURCES[id]
}
