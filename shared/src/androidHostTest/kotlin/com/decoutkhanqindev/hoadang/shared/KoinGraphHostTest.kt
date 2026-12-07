package com.decoutkhanqindev.hoadang.shared

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerArgs
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.PrayerViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayercategory.PrayerCategoryViewModel
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.reader.ReaderViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.SutraViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.SutraListViewModel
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
    fun `the android graph resolves every type with the real platform module`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val koin = initKoin(androidPlatformModule(context, android.R.drawable.ic_dialog_info)).koin

        assertEquals(emptySet(), koin.unresolved(graphTypes))
        koin.get<DayDetailViewModel> { parametersOf("2026-12-01") }
        koin.get<ReaderViewModel> { parametersOf("sutra", "kinh_a_di_da") }
        koin.get<PrayerCategoryViewModel> { parametersOf("hang_thang") }
        koin.get<PrayerViewModel> { parametersOf(PrayerArgs("van_khan_mung1", null, null, "category")) }
        koin.get<SutraListViewModel> { parametersOf("kinh") }
        koin.get<SutraViewModel> { parametersOf("kinh_a_di_da") }
    }
}
