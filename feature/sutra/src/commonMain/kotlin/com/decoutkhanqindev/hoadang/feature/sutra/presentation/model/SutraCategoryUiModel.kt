package com.decoutkhanqindev.hoadang.feature.sutra.presentation.model

import com.decoutkhanqindev.hoadang.core.designsystem.resources.Res
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_scroll
import com.decoutkhanqindev.hoadang.core.designsystem.resources.ic_hd_sutra
import com.decoutkhanqindev.hoadang.core.domain.model.ContentCategory
import org.jetbrains.compose.resources.DrawableResource

data class SutraCategoryUiModel(
    val categoryId: String,
    val name: String,
    val count: Int,
    val iconKey: String,
)

fun ContentCategory.toUiModel() = SutraCategoryUiModel(categoryId = id, name = name, count = count, iconKey = iconKey)

fun sutraCategoryIcon(iconKey: String): DrawableResource = when (iconKey) {
    "lotus", "scroll" -> Res.drawable.ic_hd_scroll
    else -> Res.drawable.ic_hd_sutra
}
