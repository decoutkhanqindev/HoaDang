package com.decoutkhanqindev.hoadang.core.data

import com.decoutkhanqindev.hoadang.core.data.search.ContentIndexer
import com.decoutkhanqindev.hoadang.core.database.dao.ContentFtsDao
import com.decoutkhanqindev.hoadang.core.database.entity.ContentFtsEntity
import com.decoutkhanqindev.hoadang.core.database.entity.ContentFtsMatch
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ContentIndexerTest {
    @Test
    fun `title matches come first in library order then body matches by rank`() = runTest {
        val dao = FakeRankedContentFtsDao(titleIds = listOf("p3", "p1"), allIds = listOf("p2", "p3", "p1"))

        val result = ContentIndexer(TestContentPack.loader(), dao).search("van khan", ContentType.PRAYER)

        assertEquals(listOf("p1", "p3", "p2"), result)
    }

    @Test
    fun `body matches keep their rank when no title matches`() = runTest {
        val dao = FakeRankedContentFtsDao(titleIds = emptyList(), allIds = listOf("p2", "p1"))

        val result = ContentIndexer(TestContentPack.loader(), dao).search("doan mau", ContentType.PRAYER)

        assertEquals(listOf("p2", "p1"), result)
    }

    @Test
    fun `a query without words does not search`() = runTest {
        val dao = FakeRankedContentFtsDao(titleIds = listOf("p1"), allIds = listOf("p1"))

        val result = ContentIndexer(TestContentPack.loader(), dao).search(" - ", ContentType.PRAYER)

        assertTrue(result.isEmpty())
        assertTrue(dao.matches.isEmpty())
    }
}

private class FakeRankedContentFtsDao(
    private val titleIds: List<String>,
    private val allIds: List<String>,
) : ContentFtsDao() {
    val matches = mutableListOf<String>()

    override suspend fun insertAll(rows: List<ContentFtsEntity>) {}
    override suspend fun deleteAll() {}
    override suspend fun indexedVersion(): String? = null
    override suspend fun count(): Int = 0

    override suspend fun search(match: String, contentType: String): List<ContentFtsMatch> {
        matches += match
        val ids = if (match.startsWith("title_folded")) titleIds else allIds
        return ids.map { ContentFtsMatch(contentType, it) }
    }
}
