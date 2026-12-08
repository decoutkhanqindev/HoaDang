package com.decoutkhanqindev.hoadang.core.platform.sound

internal object IosSoundResources {
    private const val DIR = "files/sounds/"
    private const val EXTENSION = ".wav"
    private val IDS = setOf(
        "mo_small",
        "mo_large",
        "mo_bamboo",
        "mo_three",
        "bell_small",
        "bell_family",
        "bell_temple",
        "khanh",
        "bead",
    )

    fun pathOf(id: String): String? = if (id in IDS) "$DIR$id$EXTENSION" else null

    fun fileNameOf(id: String): String = "$id$EXTENSION"
}
