package com.decoutkhanqindev.hoadang.feature.settings

import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.CheckContentUpdateUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.ContentInfoViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.state.ContentInfoEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.contentinfo.state.ContentInfoIntent
import com.decoutkhanqindev.hoadang.feature.settings.resources.Res
import com.decoutkhanqindev.hoadang.feature.settings.resources.content_info_chua_cap_nhat_duoc
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ContentInfoViewModelTest {
    private class Subject(
        val viewModel: ContentInfoViewModel,
        val content: FakeContentRepository,
        val effects: List<ContentInfoEffect>,
    )

    private fun contentTest(
        info: ContentInfo = ContentInfo(
            packVersion = 1,
            contentVersion = "1.2.0",
            updatedAt = LocalDate(2026, 12, 1),
            holidaysUpdatedAt = LocalDate(2026, 12, 1),
            holidayYears = listOf(2026),
        ),
        updateAvailable: Boolean = false,
        isUpdateFailing: Boolean = false,
        block: suspend TestScope.(Subject) -> Unit,
    ) {
        val contentRepo = FakeContentRepository(info, updateAvailable, isUpdateFailing)
        val reminderScheduler = FakeReminderScheduler()
        val widgetUpdater = FakeWidgetUpdater()
        viewModelTest(
            create = {
                ContentInfoViewModel(
                    getContentInfoUseCase = GetContentInfoUseCase(contentRepo),
                    checkContentUpdateUseCase = CheckContentUpdateUseCase(contentRepo, reminderScheduler, widgetUpdater),
                )
            },
            effects = { it.effect },
        ) { viewModel, effects ->
            block(Subject(viewModel, contentRepo, effects))
        }
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `content version and updated date are displayed`() = contentTest(
        info = ContentInfo(
            packVersion = 1,
            contentVersion = "1.2.0",
            updatedAt = LocalDate(2026, 12, 1),
            holidaysUpdatedAt = LocalDate(2026, 12, 1),
            holidayYears = listOf(2026),
        ),
    ) { subject ->
        assertEquals("1.2.0", subject.state.contentVersion)
        assertEquals("1/12/2026", subject.state.updatedDate)
    }

    @Test
    fun `the update check shows only when the pack has an update source`() {
        val info = ContentInfo(4, "1.2.0", LocalDate(2026, 12, 1), LocalDate(2026, 12, 1), listOf(2026))
        contentTest(info = info) { subject -> assertFalse(subject.state.hasUpdateSource) }
        contentTest(info = info.copy(hasUpdateSource = true)) { subject -> assertTrue(subject.state.hasUpdateSource) }
    }

    @Test
    fun `CheckContentUpdate with no new version emits ShowMessage`() = contentTest(
        updateAvailable = false,
    ) { subject ->
        subject.viewModel.onIntent(ContentInfoIntent.CheckContentUpdate)
        runCurrent()

        assertIs<ContentInfoEffect.ShowMessage>(subject.effects.single())
        assertFalse(subject.state.isChecking)
    }

    @Test
    fun `CheckContentUpdate with new version emits ShowUpdatedMessage`() = contentTest(
        updateAvailable = true,
    ) { subject ->
        subject.viewModel.onIntent(ContentInfoIntent.CheckContentUpdate)
        runCurrent()

        val effect = subject.effects.single()
        assertIs<ContentInfoEffect.ShowUpdatedMessage>(effect)
        assertEquals("1.2.0", effect.contentVersion)
        assertFalse(subject.state.isChecking)
    }

    @Test
    fun `CheckContentUpdate failure emits ShowMessage`() = contentTest(isUpdateFailing = true) { subject ->
        subject.viewModel.onIntent(ContentInfoIntent.CheckContentUpdate)
        runCurrent()

        assertEquals(
            listOf<ContentInfoEffect>(ContentInfoEffect.ShowMessage(Res.string.content_info_chua_cap_nhat_duoc)),
            subject.effects,
        )
        assertFalse(subject.state.isChecking)
    }

    @Test
    fun `isChecking becomes false after update check completes`() = contentTest(
        updateAvailable = false,
    ) { subject ->
        subject.viewModel.onIntent(ContentInfoIntent.CheckContentUpdate)
        runCurrent()

        assertFalse(subject.state.isChecking)
    }
}
