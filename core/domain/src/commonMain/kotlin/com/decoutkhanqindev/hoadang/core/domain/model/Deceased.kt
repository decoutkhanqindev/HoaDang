package com.decoutkhanqindev.hoadang.core.domain.model

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate

data class Deceased(
    val id: Long,
    val fullName: String,
    val relation: Relation,
    val customRelation: String?,
    val deathDate: LunarDate,
    val photoPath: String?,
    val note: String?,
    val reminder: AnniversaryReminder,
) {
    companion object {
        private const val OFFERING_KEY_PREFIX = "deceased:"

        fun offeringKey(id: Long): String = "$OFFERING_KEY_PREFIX$id"
    }
}
