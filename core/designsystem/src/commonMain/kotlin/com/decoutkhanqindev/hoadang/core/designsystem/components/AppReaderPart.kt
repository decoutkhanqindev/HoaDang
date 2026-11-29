package com.decoutkhanqindev.hoadang.core.designsystem.components

import androidx.compose.ui.text.AnnotatedString

data class AppReaderPart(
    val id: String,
    val eyebrow: String?,
    val title: String?,
    val paragraphs: List<AnnotatedString>,
)
