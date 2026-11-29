package com.decoutkhanqindev.hoadang.core.datastore.model

import kotlinx.serialization.Serializable

@Serializable
data class DevoteePrefs(
    val fullName: String = "",
    val address: String = "",
    val familyMembers: List<String> = emptyList()
) {
    companion object {
        val DEFAULT = DevoteePrefs()
    }
}
