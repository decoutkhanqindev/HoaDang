package com.decoutkhanqindev.hoadang.shared

import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionManager
import com.decoutkhanqindev.hoadang.core.platform.permission.PermissionStatus
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerArgs
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.screens.prayer.PrayerViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutra.SutraViewModel
import com.decoutkhanqindev.hoadang.feature.sutra.presentation.screens.sutralist.SutraListViewModel
import com.decoutkhanqindev.hoadang.feature.today.presentation.screens.daydetail.DayDetailViewModel
import com.decoutkhanqindev.hoadang.shared.di.initKoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.koin.core.annotation.KoinInternalApi
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import kotlin.reflect.KClass
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KoinGraphIosTest {
    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @OptIn(KoinInternalApi::class)
    @Test
    fun `the ios graph resolves everything except the ports built in M4 group 2 and M-iOS`() {
        val fakeWidgetCenter = FakeWidgetCenterBridge()
        val koin = initKoin(iosPlatformModule(fakeWidgetCenter)).koin
        val declared = koin.instanceRegistry.instances.values.map { it.beanDefinition.primaryType }.toSet()
        assertTrue(PermissionManager::class in declared)
        koin.loadModules(listOf(module { single<PermissionManager> { GrantedPermissionManager() } }), allowOverride = true)

        assertEquals(UNBUILT_ON_IOS, koin.unresolved(graphTypes))
        koin.get<DayDetailViewModel> { parametersOf("2026-12-01") }
        koin.get<PrayerViewModel> { parametersOf(PrayerArgs("van_khan_mung1", null, null, "category")) }
        koin.get<SutraListViewModel> { parametersOf("kinh") }
        koin.get<SutraViewModel> { parametersOf("kinh_a_di_da") }
    }

    private class GrantedPermissionManager : PermissionManager {
        override val notification: StateFlow<PermissionStatus> = MutableStateFlow(PermissionStatus.GRANTED)
        override val exactAlarm: StateFlow<Boolean> = MutableStateFlow(true)

        override suspend fun requestNotification(): PermissionStatus = PermissionStatus.GRANTED
    }

    private class FakeWidgetCenterBridge : WidgetCenterBridge {
        override fun reloadAllTimelines() {}
        override fun currentKinds(completion: (List<String>) -> Unit) { completion(emptyList()) }
    }

    companion object {
        private val UNBUILT_ON_IOS = emptySet<KClass<*>>()
    }
}
