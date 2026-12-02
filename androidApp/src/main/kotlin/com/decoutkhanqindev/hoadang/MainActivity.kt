package com.decoutkhanqindev.hoadang

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.decoutkhanqindev.hoadang.core.platform.BackupFileRequester
import com.decoutkhanqindev.hoadang.core.platform.NotificationPermissionRequester
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints
import com.decoutkhanqindev.hoadang.shared.App
import kotlin.coroutines.Continuation
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class MainActivity : ComponentActivity() {
    private var launchIntent by mutableStateOf<Intent?>(null)
    private var permissionResult: Continuation<Boolean>? = null
    private var backupFileResult: Continuation<Uri?>? = null

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            permissionResult?.resume(isGranted)
            permissionResult = null
        }

    private val notificationPermission = object : NotificationPermissionRequester {
        override fun shouldShowRationale(): Boolean =
            shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)

        override suspend fun request(): Boolean = suspendCoroutine { continuation ->
            permissionResult?.resume(false)
            permissionResult = continuation
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private val createBackupLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument(BackupFileRequester.MIME_TYPE)) { uri ->
            resumeBackupFile(uri)
        }

    private val openBackupLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> resumeBackupFile(uri) }

    private val backupFiles = object : BackupFileRequester {
        override suspend fun create(suggestedName: String): Uri? = suspendCoroutine { continuation ->
            awaitBackupFile(continuation) { createBackupLauncher.launch(suggestedName) }
        }

        override suspend fun open(): Uri? = suspendCoroutine { continuation ->
            awaitBackupFile(continuation) { openBackupLauncher.launch(BackupFileRequester.openMimeTypes()) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            launchIntent = intent
            AndroidEntryPoints.onAppOpened()
        }
        AndroidEntryPoints.attachActivity(window.decorView, notificationPermission, backupFiles)
        setContent {
            App(launchIntent = launchIntent, onLaunchIntentHandled = { launchIntent = null })
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchIntent = intent
    }

    override fun onResume() {
        super.onResume()
        AndroidEntryPoints.onActivityResumed()
    }

    override fun onDestroy() {
        AndroidEntryPoints.detachActivity(window.decorView)
        permissionResult?.resume(false)
        permissionResult = null
        resumeBackupFile(null)
        super.onDestroy()
    }

    private fun awaitBackupFile(continuation: Continuation<Uri?>, launch: () -> Unit) {
        resumeBackupFile(null)
        backupFileResult = continuation
        try {
            launch()
        } catch (e: ActivityNotFoundException) {
            resumeBackupFile(null)
        }
    }

    private fun resumeBackupFile(uri: Uri?) {
        backupFileResult?.resume(uri)
        backupFileResult = null
    }
}
