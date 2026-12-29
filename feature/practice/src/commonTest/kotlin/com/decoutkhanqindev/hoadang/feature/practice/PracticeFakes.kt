package com.decoutkhanqindev.hoadang.feature.practice

import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.domain.repository.ContentRepository
import com.decoutkhanqindev.hoadang.core.domain.model.ChantPhrase
import com.decoutkhanqindev.hoadang.core.domain.calendar.AlmanacRules
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.DailyQuote
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.model.InstrumentSettings
import com.decoutkhanqindev.hoadang.core.domain.model.MalaProgress
import com.decoutkhanqindev.hoadang.core.domain.model.MalaSettings
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSettings
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeStats
import com.decoutkhanqindev.hoadang.core.domain.model.StrikeCount
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeSettingsRepository
import com.decoutkhanqindev.hoadang.core.platform.appinfo.AppInfoManager
import com.decoutkhanqindev.hoadang.core.platform.screen.ScreenAwakeManager
import com.decoutkhanqindev.hoadang.core.platform.sound.SoundManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate

fun defaultPracticeSettings(
    goal: Int = 108,
    strikes: StrikeCount = StrikeCount(date = null, today = 0, allTime = 0),
    malaProgress: MalaProgress = MalaProgress(bead = 0, round = 1, isInProgress = false),
    isAntiMistouchEnabled: Boolean = true,
) = PracticeSettings(
    instrument = InstrumentSettings(
        instrument = "mo",
        soundIdByInstrument = mapOf("mo" to "mo_small", "bell" to "bell_small", "khanh" to "khanh"),
        volume = 0.7f,
        isMuted = false,
        isPlayInSilentMode = true,
        goal = goal,
        autoTempo = 60,
    ),
    strikes = strikes,
    mala = MalaSettings(
        beadsPerRound = 108,
        isBeadHapticEnabled = true,
        isBeadSoundEnabled = false,
        isRoundBellEnabled = true,
        volume = 0.6f,
        isKeepScreenOn = true,
        isAntiMistouchEnabled = isAntiMistouchEnabled,
        phraseId = "a_di_da",
        customPhrase = "",
    ),
    malaProgress = malaProgress,
)

class FakePracticeSettingsRepository(settings: PracticeSettings = defaultPracticeSettings()) : PracticeSettingsRepository {
    val state = MutableStateFlow(settings)

    override fun observePracticeSettings(): Flow<PracticeSettings> = state

    override suspend fun saveInstrumentSettings(settings: InstrumentSettings) {
        state.value = state.value.copy(instrument = settings)
    }

    override suspend fun saveStrikeCount(count: StrikeCount) {
        state.value = state.value.copy(strikes = count)
    }

    override suspend fun saveMalaSettings(settings: MalaSettings) {
        state.value = state.value.copy(mala = settings)
    }

    override suspend fun saveMalaProgress(progress: MalaProgress) {
        state.value = state.value.copy(malaProgress = progress)
    }
}

class FakePracticeRepository(private val stats: PracticeStats = PracticeStats(0, 0, 0, 0, 0)) : PracticeRepository {
    val sessions = mutableListOf<PracticeSession>()

    override suspend fun record(session: PracticeSession) {
        sessions += session
    }

    override fun observeToday(today: LocalDate): Flow<PracticeStats> = flowOf(stats)
}

class FakeSoundManager : SoundManager {
    val played = mutableListOf<Pair<String, Float>>()
    var isSilentModeEnabled = true

    override fun preload(ids: Collection<String>) = Unit

    override fun play(id: String, volume: Float) {
        played += id to volume
    }

    override fun stopAll() = Unit

    override fun setPlayInSilentMode(isEnabled: Boolean) {
        isSilentModeEnabled = isEnabled
    }
}

class FakeScreenAwakeManager : ScreenAwakeManager {
    val owners = mutableSetOf<String>()

    override fun setKeepAwake(owner: String, isEnabled: Boolean) {
        if (isEnabled) owners += owner else owners -= owner
    }
}

class PhraseContentRepository : ContentRepository {
    override suspend fun info(): ContentInfo = error("Not used")

    override fun observeInfo(): Flow<ContentInfo> = error("Not used")

    override suspend fun checkForUpdate(): Boolean = false

    override suspend fun holidays(year: Int): List<Holiday> = emptyList()

    override suspend fun quote(date: LocalDate): DailyQuote? = null

    override suspend fun anniversaryRules(): AnniversaryRules = error("Not used")

    override suspend fun almanacRules(): AlmanacRules = error("Not used")

    override suspend fun phrases(): List<ChantPhrase> = listOf(ChantPhrase("a_di_da", "Câu niệm mẫu 1", null))
}

class FakeAppInfoManager(
    override val versionName: String = "1.0.0",
    override val versionCode: Long = 100,
    override val osVersion: String = "Android 16",
    override val isIos: Boolean = false,
    override val storeUrl: String? = null,
    override val privacyPolicyUrl: String? = null,
    override val feedbackEmail: String? = null,
) : AppInfoManager

class FakeAnalytics : Analytics {
    val events = mutableListOf<Pair<String, Map<String, Any?>>>()

    override fun track(event: String, params: Map<String, Any?>) {
        events += event to params
    }
}
