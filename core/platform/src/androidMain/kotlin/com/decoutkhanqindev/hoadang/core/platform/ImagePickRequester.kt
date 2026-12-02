package com.decoutkhanqindev.hoadang.core.platform

import android.net.Uri

interface ImagePickRequester {
    suspend fun pickImage(): Uri?
}
