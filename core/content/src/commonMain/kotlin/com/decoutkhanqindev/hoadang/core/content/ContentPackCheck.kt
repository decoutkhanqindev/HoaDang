package com.decoutkhanqindev.hoadang.core.content

sealed interface ContentPackCheck {
    data class Valid(val pack: ContentPack) : ContentPackCheck
    data class Invalid(val problem: ContentPackProblem) : ContentPackCheck
}
