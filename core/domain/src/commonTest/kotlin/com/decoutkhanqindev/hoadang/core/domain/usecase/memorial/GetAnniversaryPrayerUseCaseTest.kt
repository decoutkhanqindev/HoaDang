package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakePrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GetAnniversaryPrayerUseCaseTest {
    private val regularPrayer = SampleData.prayerMung1.copy(id = "van_khan_gio_thuong", title = "Văn khấn giỗ thường")

    private val useCase = GetAnniversaryPrayerUseCase(
        contentRepository = FakeContentRepository(
            anniversaryRulesValue = SampleData.anniversaryRules.copy(
                prayerIds = mapOf(
                    AnniversaryKind.REGULAR to "van_khan_gio_thuong",
                    AnniversaryKind.FIRST to "van_khan_gio_dau",
                ),
            ),
        ),
        prayerRepository = FakePrayerRepository(listOf(regularPrayer)),
    )

    @Test
    fun `the prayer of the anniversary kind comes from the rules of the content pack`() = runTest {
        assertEquals("van_khan_gio_thuong", useCase(AnniversaryKind.REGULAR).getOrThrow()?.id)
    }

    @Test
    fun `a kind without a prayer id or a missing prayer gives null`() = runTest {
        assertNull(useCase(AnniversaryKind.FINAL).getOrThrow())
        assertNull(useCase(AnniversaryKind.FIRST).getOrThrow())
    }
}
