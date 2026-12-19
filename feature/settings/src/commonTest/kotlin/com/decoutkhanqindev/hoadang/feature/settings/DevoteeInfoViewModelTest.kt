package com.decoutkhanqindev.hoadang.feature.settings

import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeLine
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerBlock
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerField
import com.decoutkhanqindev.hoadang.core.domain.repository.DevoteeSettingsRepository
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.GetDevoteeLineUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveDevoteeInfoUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.SaveDevoteeInfoUseCase
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.DevoteeInfoViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.state.DevoteeInfoEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.devoteeinfo.state.DevoteeInfoIntent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DevoteeInfoViewModelTest {
    private class Subject(
        val viewModel: DevoteeInfoViewModel,
        val devoteeSettings: FakeDevoteeSettingsRepository,
        val prayer: FakePrayerRepository,
        val effects: List<DevoteeInfoEffect>,
    )

    private fun devoteeTest(
        savedInfo: DevoteeInfo = DevoteeInfo(fullName = "", address = ""),
        prayer: Prayer? = vanKhanMung1(),
        block: suspend TestScope.(Subject) -> Unit,
    ) {
        val devoteeSettings = FakeDevoteeSettingsRepository(savedInfo)
        val prayerRepo = FakePrayerRepository(prayer)
        viewModelTest(
            create = {
                DevoteeInfoViewModel(
                    observeDevoteeInfoUseCase = ObserveDevoteeInfoUseCase(devoteeSettings),
                    getDevoteeLineUseCase = GetDevoteeLineUseCase(prayerRepo),
                    saveDevoteeInfoUseCase = SaveDevoteeInfoUseCase(devoteeSettings),
                )
            },
            effects = { it.effect },
        ) { viewModel, effects ->
            block(Subject(viewModel, devoteeSettings, prayerRepo, effects))
        }
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `saved name and address fill the screen and preview comes from van_khan_mung1`() = devoteeTest(
        savedInfo = DevoteeInfo(fullName = "Nguyễn Văn An", address = "Hà Nội"),
    ) { subject ->
        assertEquals("Nguyễn Văn An", subject.state.fullName)
        assertEquals("Hà Nội", subject.state.address)
        assertEquals("Nam mô", subject.state.previewBeforeName)
        assertEquals(", hiện trú tại ", subject.state.previewBetween)
        assertEquals(".", subject.state.previewAfterAddress)
    }

    @Test
    fun `typing the name turns on hasChanges`() = devoteeTest() { subject ->
        subject.viewModel.onIntent(DevoteeInfoIntent.ChangeFullName("Minh"))
        runCurrent()

        assertTrue(subject.state.hasChanges)
        assertEquals("Minh", subject.state.fullName)
    }

    @Test
    fun `SaveDevoteeInfo trims and saves then navigates back with message`() = devoteeTest() { subject ->
        subject.viewModel.onIntent(DevoteeInfoIntent.ChangeFullName("  Nguyễn Văn An  "))
        subject.viewModel.onIntent(DevoteeInfoIntent.ChangeAddress("  Hà Nội  "))
        subject.viewModel.onIntent(DevoteeInfoIntent.SaveDevoteeInfo)
        runCurrent()

        assertEquals("Nguyễn Văn An", subject.devoteeSettings.state.value.fullName)
        assertEquals("Hà Nội", subject.devoteeSettings.state.value.address)
        val effect = subject.effects.last()
        assertTrue(effect is DevoteeInfoEffect.NavigateBack && effect.message != null)
    }

    @Test
    fun `NavigateBack with changes shows discard confirm`() = devoteeTest() { subject ->
        subject.viewModel.onIntent(DevoteeInfoIntent.ChangeFullName("Minh"))
        subject.viewModel.onIntent(DevoteeInfoIntent.NavigateBack)
        runCurrent()

        assertTrue(subject.state.showDiscardConfirm)
    }

    @Test
    fun `NavigateBack without changes navigates back immediately`() = devoteeTest() { subject ->
        subject.viewModel.onIntent(DevoteeInfoIntent.NavigateBack)
        runCurrent()

        assertFalse(subject.state.showDiscardConfirm)
        val effect = subject.effects.single()
        assertTrue(effect is DevoteeInfoEffect.NavigateBack && effect.message == null)
    }

    @Test
    fun `ConfirmDiscard navigates back without message`() = devoteeTest() { subject ->
        subject.viewModel.onIntent(DevoteeInfoIntent.ChangeFullName("Minh"))
        subject.viewModel.onIntent(DevoteeInfoIntent.NavigateBack)
        subject.viewModel.onIntent(DevoteeInfoIntent.ConfirmDiscard)
        runCurrent()

        assertFalse(subject.state.showDiscardConfirm)
        val effect = subject.effects.last()
        assertTrue(effect is DevoteeInfoEffect.NavigateBack && effect.message == null)
    }

    @Test
    fun `DismissDiscard hides the confirm dialog`() = devoteeTest() { subject ->
        subject.viewModel.onIntent(DevoteeInfoIntent.ChangeFullName("Minh"))
        subject.viewModel.onIntent(DevoteeInfoIntent.NavigateBack)
        subject.viewModel.onIntent(DevoteeInfoIntent.DismissDiscard)
        runCurrent()

        assertFalse(subject.state.showDiscardConfirm)
    }

    @Test
    fun `name longer than 80 characters is truncated to 80`() = devoteeTest() { subject ->
        val longName = "a".repeat(100)
        subject.viewModel.onIntent(DevoteeInfoIntent.ChangeFullName(longName))
        runCurrent()

        assertEquals(80, subject.state.fullName.length)
    }

    @Test
    fun `typing the saved name before the saved info arrives has no changes after load`() =
        slowLoadTest(typedName = "Nguyễn Văn An") { viewModel ->
            assertFalse(viewModel.state.value.hasChanges)
        }

    @Test
    fun `typing a different name before the saved info arrives has changes after load`() =
        slowLoadTest(typedName = "Nguyễn Văn B") { viewModel ->
            assertTrue(viewModel.state.value.hasChanges)
            assertEquals("Nguyễn Văn B", viewModel.state.value.fullName)
        }

    private fun slowLoadTest(typedName: String, block: (DevoteeInfoViewModel) -> Unit) {
        val saved = DevoteeInfo(fullName = "Nguyễn Văn An", address = "Hà Nội")
        val gate = CompletableDeferred<Unit>()
        val devoteeSettings = object : DevoteeSettingsRepository {
            override fun observeDevoteeInfo(): Flow<DevoteeInfo> = flow {
                gate.await()
                emit(saved)
            }

            override suspend fun saveDevoteeInfo(info: DevoteeInfo) = Unit
        }
        viewModelTest(
            create = {
                DevoteeInfoViewModel(
                    observeDevoteeInfoUseCase = ObserveDevoteeInfoUseCase(devoteeSettings),
                    getDevoteeLineUseCase = GetDevoteeLineUseCase(FakePrayerRepository(vanKhanMung1())),
                    saveDevoteeInfoUseCase = SaveDevoteeInfoUseCase(devoteeSettings),
                )
            },
            effects = { it.effect },
        ) { viewModel, _ ->
            viewModel.onIntent(DevoteeInfoIntent.ChangeFullName(typedName))
            viewModel.onIntent(DevoteeInfoIntent.ChangeAddress("Hà Nội"))
            assertTrue(viewModel.state.value.hasChanges)
            gate.complete(Unit)
            runCurrent()
            block(viewModel)
        }
    }

    private fun vanKhanMung1(): Prayer = Prayer(
        id = "van_khan_mung1",
        code = "van_khan_mung1",
        title = "Văn khấn mừng",
        categoryId = "cat1",
        minutes = 5,
        whenToUse = "",
        offerings = emptyList(),
        body = listOf(
            PrayerBlock.Text("Nam mô"),
            PrayerBlock.Field(PrayerField.DEVOTEE_NAME),
            PrayerBlock.Text(", hiện trú tại "),
            PrayerBlock.Field(PrayerField.DEVOTEE_ADDRESS),
            PrayerBlock.Text(". Xin phù hộ."),
        ),
        source = "",
        reviewedBy = "",
        reviewedAt = kotlinx.datetime.LocalDate(2026, 1, 1),
    )
}
