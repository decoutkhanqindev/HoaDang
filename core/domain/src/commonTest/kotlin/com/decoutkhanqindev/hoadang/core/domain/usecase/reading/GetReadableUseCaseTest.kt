package com.decoutkhanqindev.hoadang.core.domain.usecase.reading

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakePrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeSutraRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.ReadableContent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GetReadableUseCaseTest {
    private val useCase = GetReadableUseCase(
        FakePrayerRepository(listOf(SampleData.prayerMung1)),
        FakeSutraRepository(listOf(SampleData.kinhMau)),
        FakeContentRepository(),
    )

    @Test
    fun `sutra keeps both parts and the content version`() = runTest {
        val readable = useCase(ContentType.SUTRA, "kinh_mau").getOrThrow()

        assertEquals(ReadableContent(ContentType.SUTRA, "kinh_mau", "Kinh mẫu", "K01", "1.0", SampleData.kinhMau.parts), readable)
        assertEquals(2, SampleData.kinhMau.parts.size)
    }

    @Test
    fun `prayer has no parts`() = runTest {
        assertEquals(
            ReadableContent(ContentType.PRAYER, "van_khan_mung1", "Văn khấn mùng 1", "VK01", "1.0", emptyList()),
            useCase(ContentType.PRAYER, "van_khan_mung1").getOrThrow(),
        )
    }

    @Test
    fun `unknown id gives null`() = runTest {
        assertNull(useCase(ContentType.SUTRA, "khong_co").getOrThrow())
        assertNull(useCase(ContentType.PRAYER, "khong_co").getOrThrow())
    }
}
