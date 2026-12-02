package com.decoutkhanqindev.hoadang.core.data.repository

import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.datastore.model.PracticePrefs
import com.decoutkhanqindev.hoadang.core.domain.model.InstrumentSettings
import com.decoutkhanqindev.hoadang.core.domain.model.MalaProgress
import com.decoutkhanqindev.hoadang.core.domain.model.MalaSettings
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSettings
import com.decoutkhanqindev.hoadang.core.domain.model.StrikeCount
import com.decoutkhanqindev.hoadang.core.domain.repository.PracticeSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

internal class PracticeSettingsRepositoryImpl(private val dataStoreManager: DataStoreManager) : PracticeSettingsRepository {
    override fun observePracticeSettings(): Flow<PracticeSettings> =
        dataStoreManager.practice.filterNotNull().map { it.toPracticeSettings() }

    override suspend fun saveInstrumentSettings(settings: InstrumentSettings) {
        dataStoreManager.updatePractice {
            it.copy(
                instrument = settings.instrument,
                soundIdByInstrument = settings.soundIdByInstrument,
                volume = settings.volume,
                isMuted = settings.isMuted,
                isPlayInSilentMode = settings.isPlayInSilentMode,
                goal = settings.goal,
                autoTempo = settings.autoTempo,
            )
        }.join()
    }

    override suspend fun saveStrikeCount(count: StrikeCount) {
        dataStoreManager.updatePractice { it.copy(todayDate = count.date, todayCount = count.today, allTimeCount = count.allTime) }.join()
    }

    override suspend fun saveMalaSettings(settings: MalaSettings) {
        dataStoreManager.updatePractice {
            it.copy(
                beadsPerRound = settings.beadsPerRound,
                isBeadHapticEnabled = settings.isBeadHapticEnabled,
                isBeadSoundEnabled = settings.isBeadSoundEnabled,
                isRoundBellEnabled = settings.isRoundBellEnabled,
                malaVolume = settings.volume,
                isKeepScreenOn = settings.isKeepScreenOn,
                isAntiMistouchEnabled = settings.isAntiMistouchEnabled,
                phraseId = settings.phraseId,
                customPhrase = settings.customPhrase,
            )
        }.join()
    }

    override suspend fun saveMalaProgress(progress: MalaProgress) {
        dataStoreManager.updatePractice {
            it.copy(currentBead = progress.bead, currentRound = progress.round, isMalaInProgress = progress.isInProgress)
        }.join()
    }
}

private fun PracticePrefs.toPracticeSettings() = PracticeSettings(
    instrument = InstrumentSettings(
        instrument = instrument,
        soundIdByInstrument = soundIdByInstrument,
        volume = volume,
        isMuted = isMuted,
        isPlayInSilentMode = isPlayInSilentMode,
        goal = goal,
        autoTempo = autoTempo,
    ),
    strikes = StrikeCount(date = todayDate, today = todayCount, allTime = allTimeCount),
    mala = MalaSettings(
        beadsPerRound = beadsPerRound,
        isBeadHapticEnabled = isBeadHapticEnabled,
        isBeadSoundEnabled = isBeadSoundEnabled,
        isRoundBellEnabled = isRoundBellEnabled,
        volume = malaVolume,
        isKeepScreenOn = isKeepScreenOn,
        isAntiMistouchEnabled = isAntiMistouchEnabled,
        phraseId = phraseId,
        customPhrase = customPhrase,
    ),
    malaProgress = MalaProgress(bead = currentBead, round = currentRound, isInProgress = isMalaInProgress),
)
