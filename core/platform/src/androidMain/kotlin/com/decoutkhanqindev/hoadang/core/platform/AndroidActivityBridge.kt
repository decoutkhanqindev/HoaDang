package com.decoutkhanqindev.hoadang.core.platform

import android.view.View
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class AndroidActivityBridge {
    @Volatile
    var view: View? = null
        private set

    @Volatile
    var notificationPermission: NotificationPermissionRequester? = null
        private set

    @Volatile
    var backupFiles: BackupFileRequester? = null
        private set

    @Volatile
    var imagePicker: ImagePickRequester? = null
        private set

    private val _resumes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val resumes: SharedFlow<Unit> = _resumes.asSharedFlow()

    fun attach(
        view: View,
        notificationPermission: NotificationPermissionRequester,
        backupFiles: BackupFileRequester,
        imagePicker: ImagePickRequester,
    ) {
        this.view = view
        this.notificationPermission = notificationPermission
        this.backupFiles = backupFiles
        this.imagePicker = imagePicker
    }

    fun detach(view: View) {
        if (this.view !== view) return
        this.view = null
        notificationPermission = null
        backupFiles = null
        imagePicker = null
    }

    fun onResume() {
        _resumes.tryEmit(Unit)
    }
}
