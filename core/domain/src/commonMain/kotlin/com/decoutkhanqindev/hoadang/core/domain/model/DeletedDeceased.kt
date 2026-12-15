package com.decoutkhanqindev.hoadang.core.domain.model

data class DeletedDeceased(
    val deceased: Deceased,
    val offeringChecks: List<OfferingCheck>,
    val trashPhotoPath: String?,
    val customOfferings: List<CustomOffering> = emptyList(),
)
