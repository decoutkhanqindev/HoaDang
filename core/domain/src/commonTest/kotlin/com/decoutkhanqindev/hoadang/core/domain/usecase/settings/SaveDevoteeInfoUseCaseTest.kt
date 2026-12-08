package com.decoutkhanqindev.hoadang.core.domain.usecase.settings

import com.decoutkhanqindev.hoadang.core.domain.model.DevoteeInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SaveDevoteeInfoUseCaseTest {
    private val storedInfo = MutableStateFlow(DevoteeInfo("", ""))
    private val repository = object : com.decoutkhanqindev.hoadang.core.domain.repository.DevoteeSettingsRepository {
        override fun observeDevoteeInfo() = storedInfo
        override suspend fun saveDevoteeInfo(info: DevoteeInfo) {
            storedInfo.value = info
        }
    }
    private val useCase = SaveDevoteeInfoUseCase(repository)

    @Test
    fun `save trims both fields`() = runTest {
        val result = useCase(DevoteeInfo("  Nguyễn Văn An  ", "  Hà Nội  "))

        assertTrue(result.isSuccess)
        val saved = storedInfo.value
        assertEquals("Nguyễn Văn An", saved.fullName)
        assertEquals("Hà Nội", saved.address)
    }

    @Test
    fun `save empty fields is allowed`() = runTest {
        val result = useCase(DevoteeInfo("", ""))

        assertTrue(result.isSuccess)
        val saved = storedInfo.value
        assertEquals("", saved.fullName)
        assertEquals("", saved.address)
    }

    @Test
    fun `save only whitespace becomes empty`() = runTest {
        val result = useCase(DevoteeInfo("   ", "   "))

        assertTrue(result.isSuccess)
        val saved = storedInfo.value
        assertEquals("", saved.fullName)
        assertEquals("", saved.address)
    }
}
