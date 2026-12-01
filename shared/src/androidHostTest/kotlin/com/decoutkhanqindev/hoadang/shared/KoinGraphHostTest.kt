package com.decoutkhanqindev.hoadang.shared

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.decoutkhanqindev.hoadang.core.domain.usecase.backup.ImportBackupUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.CheckContentUpdateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.DeleteDeceasedUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.memorial.RestoreDeceasedUseCase
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.DayDetailViewModel
import com.decoutkhanqindev.hoadang.shared.di.initKoin
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
class KoinGraphHostTest {
    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun `the android graph resolves everything except the ports built in M4 group 2`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val koin = initKoin(androidPlatformModule(context, android.R.drawable.ic_dialog_info)).koin

        assertEquals(UNBUILT_ON_ANDROID, koin.unresolved(graphTypes))
        koin.get<DayDetailViewModel> { parametersOf("2026-12-01") }
    }

    companion object {
        private val UNBUILT_ON_ANDROID = setOf(
            ImportBackupUseCase::class,
            CheckContentUpdateUseCase::class,
            DeleteDeceasedUseCase::class,
            RestoreDeceasedUseCase::class,
        )
    }
}
