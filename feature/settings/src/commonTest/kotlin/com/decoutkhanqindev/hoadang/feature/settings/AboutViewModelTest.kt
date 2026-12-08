package com.decoutkhanqindev.hoadang.feature.settings

import com.decoutkhanqindev.hoadang.core.domain.model.ContentInfo
import com.decoutkhanqindev.hoadang.core.domain.usecase.content.GetContentInfoUseCase
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.AboutViewModel
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.state.AboutEffect
import com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.about.state.AboutIntent
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class AboutViewModelTest {
    private class Subject(
        val viewModel: AboutViewModel,
        val appInfo: FakeAppInfoManager,
        val effects: List<AboutEffect>,
    )

    private fun aboutTest(
        versionName: String = "1.0.0",
        versionCode: Long = 100,
        osVersion: String = "Android 16",
        storeUrl: String? = "https://play.google.com/store/apps/details?id=test",
        privacyPolicyUrl: String? = "https://example.com/privacy",
        feedbackEmail: String? = "feedback@example.com",
        contentVersion: String = "1.2.0",
        block: suspend TestScope.(Subject) -> Unit,
    ) {
        val appInfoManager = FakeAppInfoManager(
            versionName = versionName,
            versionCode = versionCode,
            osVersion = osVersion,
            storeUrl = storeUrl,
            privacyPolicyUrl = privacyPolicyUrl,
            feedbackEmail = feedbackEmail,
        )
        val contentRepo = FakeContentRepository(
            ContentInfo(
                packVersion = 1,
                contentVersion = contentVersion,
                updatedAt = LocalDate(2026, 12, 1),
                holidaysUpdatedAt = LocalDate(2026, 12, 1),
                holidayYears = listOf(2026),
            ),
        )
        viewModelTest(
            create = {
                AboutViewModel(
                    appInfoManager = appInfoManager,
                    getContentInfoUseCase = GetContentInfoUseCase(contentRepo),
                )
            },
            effects = { it.effect },
        ) { viewModel, effects ->
            block(Subject(viewModel, appInfoManager, effects))
        }
    }

    private val Subject.state get() = viewModel.state.value

    @Test
    fun `state has version name and version code`() = aboutTest(
        versionName = "1.5.0",
        versionCode = 150,
    ) { subject ->
        assertEquals("1.5.0", subject.state.versionName)
        assertEquals("150", subject.state.versionCode)
    }

    @Test
    fun `OpenPrivacyPolicy with null url emits ShowMessage`() = aboutTest(
        privacyPolicyUrl = null,
    ) { subject ->
        subject.viewModel.onIntent(AboutIntent.OpenPrivacyPolicy)
        runCurrent()

        assertIs<AboutEffect.ShowMessage>(subject.effects.single())
    }

    @Test
    fun `OpenPrivacyPolicy with url emits OpenUrl`() = aboutTest(
        privacyPolicyUrl = "https://example.com/privacy",
    ) { subject ->
        subject.viewModel.onIntent(AboutIntent.OpenPrivacyPolicy)
        runCurrent()

        val effect = subject.effects.single()
        assertIs<AboutEffect.OpenUrl>(effect)
        assertEquals("https://example.com/privacy", effect.url)
    }

    @Test
    fun `OpenFeedbackEmail with null email emits ShowMessage`() = aboutTest(
        feedbackEmail = null,
    ) { subject ->
        subject.viewModel.onIntent(AboutIntent.OpenFeedbackEmail)
        runCurrent()

        assertIs<AboutEffect.ShowMessage>(subject.effects.single())
    }

    @Test
    fun `OpenFeedbackEmail with email emits OpenFeedbackEmail with all versions`() = aboutTest(
        feedbackEmail = "feedback@example.com",
        versionName = "1.5.0",
        versionCode = 150,
        osVersion = "Android 16",
        contentVersion = "2.0.0",
    ) { subject ->
        subject.viewModel.onIntent(AboutIntent.OpenFeedbackEmail)
        runCurrent()

        val effect = subject.effects.single()
        assertIs<AboutEffect.OpenFeedbackEmail>(effect)
        assertEquals("feedback@example.com", effect.to)
        assertEquals("1.5.0", effect.versionName)
        assertEquals("150", effect.versionCode)
        assertEquals("2.0.0", effect.contentVersion)
        assertEquals("Android 16", effect.osVersion)
    }

    @Test
    fun `OpenStorePage with null url emits ShowMessage`() = aboutTest(
        storeUrl = null,
    ) { subject ->
        subject.viewModel.onIntent(AboutIntent.OpenStorePage)
        runCurrent()

        assertIs<AboutEffect.ShowMessage>(subject.effects.single())
    }

    @Test
    fun `OpenStorePage with url emits OpenUrl`() = aboutTest(
        storeUrl = "https://play.google.com/store/apps/details?id=test",
    ) { subject ->
        subject.viewModel.onIntent(AboutIntent.OpenStorePage)
        runCurrent()

        val effect = subject.effects.single()
        assertIs<AboutEffect.OpenUrl>(effect)
        assertEquals("https://play.google.com/store/apps/details?id=test", effect.url)
    }

    @Test
    fun `ShowLicenses turns on showLicenses`() = aboutTest() { subject ->
        subject.viewModel.onIntent(AboutIntent.ShowLicenses)
        runCurrent()

        assertTrue(subject.state.showLicenses)
    }

    @Test
    fun `DismissLicenses turns off showLicenses`() = aboutTest() { subject ->
        subject.viewModel.onIntent(AboutIntent.ShowLicenses)
        subject.viewModel.onIntent(AboutIntent.DismissLicenses)
        runCurrent()

        assertFalse(subject.state.showLicenses)
    }
}
