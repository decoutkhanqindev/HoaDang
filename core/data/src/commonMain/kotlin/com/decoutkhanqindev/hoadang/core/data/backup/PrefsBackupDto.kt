package com.decoutkhanqindev.hoadang.core.data.backup

import com.decoutkhanqindev.hoadang.core.datastore.model.AppShellPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.DevoteePrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.DisplayPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.MeditationPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.NotificationPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.PracticePrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.WidgetPrefs
import kotlinx.serialization.Serializable

@Serializable
internal data class PrefsBackupDto(
    val appShell: AppShellPrefs = AppShellPrefs.DEFAULT,
    val display: DisplayPrefs = DisplayPrefs.DEFAULT,
    val notification: NotificationPrefs = NotificationPrefs.DEFAULT,
    val devotee: DevoteePrefs = DevoteePrefs.DEFAULT,
    val practice: PracticePrefs = PracticePrefs.DEFAULT,
    val meditation: MeditationPrefs = MeditationPrefs.DEFAULT,
    val widget: WidgetPrefs = WidgetPrefs.DEFAULT,
)
