package com.decoutkhanqindev.hoadang

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.decoutkhanqindev.hoadang.core.platform.BackupFileRequester
import com.decoutkhanqindev.hoadang.core.platform.ImagePickRequester
import com.decoutkhanqindev.hoadang.core.platform.NotificationPermissionRequester
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints
import com.decoutkhanqindev.hoadang.shared.App
import com.decoutkhanqindev.hoadang.widget.publishWidgetPreviews
import kotlin.coroutines.Continuation
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class MainActivity : ComponentActivity() {
    private var launchIntent by mutableStateOf<Intent?>(null)
    private var permissionResult: Continuation<Boolean>? = null
    private var uriResult: Continuation<Uri?>? = null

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
            resumeUri(uri)
        }

    private val openBackupLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> resumeUri(uri) }

    private val backupFiles = object : BackupFileRequester {
        override suspend fun create(suggestedName: String): Uri? = suspendCoroutine { continuation ->
            awaitUri(continuation) { createBackupLauncher.launch(suggestedName) }
        }

        override suspend fun open(): Uri? = suspendCoroutine { continuation ->
            awaitUri(continuation) { openBackupLauncher.launch(BackupFileRequester.openMimeTypes()) }
        }
    }

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> resumeUri(uri) }

    private val imagePicker = object : ImagePickRequester {
        override suspend fun pickImage(): Uri? = suspendCoroutine { continuation ->
            awaitUri(continuation) {
                pickImageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            launchIntent = intent
            AndroidEntryPoints.onAppOpened()
            AndroidEntryPoints.trackLaunch(intent)
        }
        AndroidEntryPoints.attachActivity(window.decorView, notificationPermission, backupFiles, imagePicker)
        setContent {
            val isDarkSystemBars = AndroidEntryPoints.isDarkSystemBars.collectAsStateWithLifecycle().value
            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT,
                    ) { isDarkSystemBars },
                    navigationBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT,
                    ) { isDarkSystemBars },
                )
            }
            App(launchIntent = launchIntent, onLaunchIntentHandled = { launchIntent = null })
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchIntent = intent
        AndroidEntryPoints.trackLaunch(intent)
    }

    override fun onResume() {
        super.onResume()
        AndroidEntryPoints.onActivityResumed()
    }

    override fun onStop() {
        super.onStop()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            AndroidEntryPoints.publishWidgetPreviews { publishWidgetPreviews(applicationContext) }
        }
    }

    override fun onDestroy() {
        AndroidEntryPoints.detachActivity(window.decorView)
        permissionResult?.resume(false)
        permissionResult = null
        resumeUri(null)
        super.onDestroy()
    }

    private fun awaitUri(continuation: Continuation<Uri?>, launch: () -> Unit) {
        resumeUri(null)
        uriResult = continuation
        try {
            launch()
        } catch (e: ActivityNotFoundException) {
            resumeUri(null)
        }
    }

    private fun resumeUri(uri: Uri?) {
        uriResult?.resume(uri)
        uriResult = null
    }
}
