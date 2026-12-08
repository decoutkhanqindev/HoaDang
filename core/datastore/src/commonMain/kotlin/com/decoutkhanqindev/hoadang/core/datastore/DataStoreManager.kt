package com.decoutkhanqindev.hoadang.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.recoverCatching
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import com.decoutkhanqindev.hoadang.core.datastore.model.AppShellPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.DevoteePrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.DisplayPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.MeditationPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.NotificationPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.PracticePrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.WidgetPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializer

class DataStoreManager(
    private val dataStore: DataStore<Preferences>,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : Tag {

    private inner class JsonPrefs<P>(
        name: String,
        private val serializer: KSerializer<P>,
        private val default: P
    ) {
        private val key: Preferences.Key<String> = stringPreferencesKey(name)

        val flow: StateFlow<P?> = dataStore.data
            .map { prefs -> read(prefs) }
            .recoverCatching { throwable ->
                log(tag).e(throwable) { "DataStore read ${key.name} failed, falling back to defaults" }
                emit(default)
            }
            .stateIn(scope = scope, started = SharingStarted.Eagerly, initialValue = null)

        suspend fun current(): P = withContextCatching(
            context = Dispatchers.IO,
            block = { read(dataStore.data.first()) },
            catch = { throwable ->
                log(tag).e(throwable) { "DataStore read ${key.name} failed, falling back to defaults" }
                default
            },
        )

        fun update(transform: (P) -> P): Job = edit { prefs ->
            prefs[key] = prefsJson.encodeToString(serializer, transform(read(prefs)))
        }

        private fun read(prefs: Preferences): P {
            val raw = prefs[key] ?: return default
            return prefsJson.decodeOrNull(serializer, raw) ?: default.also {
                log(tag).w { "DataStore ${key.name} could not be decoded, using defaults" }
            }
        }
    }

    private val appShellPrefs = JsonPrefs(KEY_APP_SHELL, serializer<AppShellPrefs>(), AppShellPrefs.DEFAULT)
    private val displayPrefs = JsonPrefs(KEY_DISPLAY, serializer<DisplayPrefs>(), DisplayPrefs.DEFAULT)
    private val notificationPrefs = JsonPrefs(KEY_NOTIFICATION, serializer<NotificationPrefs>(), NotificationPrefs.DEFAULT)
    private val devoteePrefs = JsonPrefs(KEY_DEVOTEE, serializer<DevoteePrefs>(), DevoteePrefs.DEFAULT)
    private val practicePrefs = JsonPrefs(KEY_PRACTICE, serializer<PracticePrefs>(), PracticePrefs.DEFAULT)
    private val meditationPrefs = JsonPrefs(KEY_MEDITATION, serializer<MeditationPrefs>(), MeditationPrefs.DEFAULT)
    private val widgetPrefs = JsonPrefs(KEY_WIDGET, serializer<WidgetPrefs>(), WidgetPrefs.DEFAULT)

    val appShell: StateFlow<AppShellPrefs?> = appShellPrefs.flow
    val display: StateFlow<DisplayPrefs?> = displayPrefs.flow
    val notification: StateFlow<NotificationPrefs?> = notificationPrefs.flow
    val devotee: StateFlow<DevoteePrefs?> = devoteePrefs.flow
    val practice: StateFlow<PracticePrefs?> = practicePrefs.flow
    val meditation: StateFlow<MeditationPrefs?> = meditationPrefs.flow
    val widget: StateFlow<WidgetPrefs?> = widgetPrefs.flow

    suspend fun currentAppShell(): AppShellPrefs = appShellPrefs.current()
    suspend fun currentDisplay(): DisplayPrefs = displayPrefs.current()
    suspend fun currentNotification(): NotificationPrefs = notificationPrefs.current()
    suspend fun currentDevotee(): DevoteePrefs = devoteePrefs.current()
    suspend fun currentPractice(): PracticePrefs = practicePrefs.current()
    suspend fun currentMeditation(): MeditationPrefs = meditationPrefs.current()
    suspend fun currentWidget(): WidgetPrefs = widgetPrefs.current()

    fun updateAppShell(transform: (AppShellPrefs) -> AppShellPrefs): Job = appShellPrefs.update(transform)
    fun updateDisplay(transform: (DisplayPrefs) -> DisplayPrefs): Job = displayPrefs.update(transform)
    fun updateNotification(transform: (NotificationPrefs) -> NotificationPrefs): Job = notificationPrefs.update(transform)
    fun updateDevotee(transform: (DevoteePrefs) -> DevoteePrefs): Job = devoteePrefs.update(transform)
    fun updatePractice(transform: (PracticePrefs) -> PracticePrefs): Job = practicePrefs.update(transform)
    fun updateMeditation(transform: (MeditationPrefs) -> MeditationPrefs): Job = meditationPrefs.update(transform)
    fun updateWidget(transform: (WidgetPrefs) -> WidgetPrefs): Job = widgetPrefs.update(transform)

    private fun edit(transform: (MutablePreferences) -> Unit): Job =
        scope.launch {
            withContextCatching(
                block = { dataStore.edit(transform) },
                catch = { throwable -> log(tag).e(throwable) { "DataStore edit failed" } }
            )
        }

    companion object {
        const val FILE_NAME = "hoadang.preferences_pb"
        private const val KEY_APP_SHELL = "app_shell"
        private const val KEY_DISPLAY = "display"
        private const val KEY_NOTIFICATION = "notification"
        private const val KEY_DEVOTEE = "devotee"
        private const val KEY_PRACTICE = "practice"
        private const val KEY_MEDITATION = "meditation"
        private const val KEY_WIDGET = "widget"
    }
}
