package com.decoutkhanqindev.hoadang.feature.meditation.presentation.model.meditation

import com.decoutkhanqindev.hoadang.feature.meditation.resources.Res
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_bell_family
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_bell_family_note
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_bell_khanh
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_bell_khanh_note
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_bell_mo
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_bell_mo_note
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_bell_small
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_bell_small_note
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_bell_temple
import com.decoutkhanqindev.hoadang.feature.meditation.resources.meditation_bell_temple_note
import org.jetbrains.compose.resources.StringResource

enum class BellSoundValue(val id: String, val title: StringResource, val note: StringResource) {
    FAMILY("bell_family", Res.string.meditation_bell_family, Res.string.meditation_bell_family_note),
    TEMPLE("bell_temple", Res.string.meditation_bell_temple, Res.string.meditation_bell_temple_note),
    SMALL("bell_small", Res.string.meditation_bell_small, Res.string.meditation_bell_small_note),
    KHANH("khanh", Res.string.meditation_bell_khanh, Res.string.meditation_bell_khanh_note),
    MO("mo_three", Res.string.meditation_bell_mo, Res.string.meditation_bell_mo_note);

    companion object {
        fun of(id: String): BellSoundValue = entries.firstOrNull { it.id == id } ?: SMALL
    }
}
