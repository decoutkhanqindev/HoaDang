package com.decoutkhanqindev.hoadang.core.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.common.foldVietnamese
import com.decoutkhanqindev.hoadang.core.content.ContentPackLoader
import com.decoutkhanqindev.hoadang.core.data.repository.DeceasedRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.OccasionRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.PracticeRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.PrayerRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.ReadingStateRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.repository.SutraRepositoryImpl
import com.decoutkhanqindev.hoadang.core.data.search.ContentIndexer
import com.decoutkhanqindev.hoadang.core.database.AppDatabase
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeType
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

@RunWith(AndroidJUnit4::class)
class RoomRepositoriesTest {
    private lateinit var env: DeviceTestEnvironment
    private lateinit var db: AppDatabase
    private val loader = ContentPackLoader()

    private class StepClock(var now: Instant) : Clock {
        override fun now(): Instant = now
    }

    private val clock = StepClock(Instant.fromEpochMilliseconds(1_000))

    @Before
    fun setup() {
        env = DeviceTestEnvironment()
        db = env.database()
    }

    @After
    fun teardown() {
        env.close()
    }

    private val deceased = Deceased(
        id = 0,
        fullName = "Bà nội",
        relation = Relation.PATERNAL_GRANDMOTHER,
        customRelation = null,
        deathDate = LunarDate(day = 8, month = 11, year = 1998, isLeapMonth = false),
        photoPath = null,
        note = null,
        reminder = AnniversaryReminder(),
    )

    @Test
    fun `saving deceased inserts then updates and keeps the created time`() = runTest {
        val repository = DeceasedRepositoryImpl(db.deceasedDao(), clock)

        val id = repository.save(deceased)
        clock.now = Instant.fromEpochMilliseconds(5_000)
        assertEquals(id, repository.save(deceased.copy(id = id, fullName = "Bà nội Lan")))

        val entity = db.deceasedDao().get(id)!!
        assertEquals("Bà nội Lan", entity.fullName)
        assertEquals(1_000, entity.createdAtMillis)
        assertEquals(5_000, entity.updatedAtMillis)
        assertEquals(listOf(deceased.copy(id = id, fullName = "Bà nội Lan")), repository.observeAll().first())
    }

    @Test
    fun `restoring deceased keeps the same id`() = runTest {
        val repository = DeceasedRepositoryImpl(db.deceasedDao(), clock)
        val id = repository.save(deceased)
        val saved = repository.get(id)!!

        repository.delete(id)
        assertNull(repository.get(id))
        repository.restore(saved)

        assertEquals(saved, repository.get(id))
    }

    @Test
    fun `toggling an offering item checks then unchecks it for that instance only`() = runTest {
        val repository = OccasionRepositoryImpl(loader, db.offeringCheckDao(), db.customOfferingDao(), clock)
        val date = LocalDate(2026, 12, 16)

        repository.toggleOffering("deceased:1", date, 2)
        repository.toggleOffering("deceased:1", date, 0)
        assertEquals(setOf(0, 2), repository.offeringChecks("deceased:1", date).first())
        assertTrue(repository.offeringChecks("deceased:1", LocalDate(2027, 12, 5)).first().isEmpty())

        repository.toggleOffering("deceased:1", date, 2)
        assertEquals(setOf(0), repository.offeringChecks("deceased:1", date).first())
        assertEquals(1, repository.offeringChecksOf("deceased:1").size)
    }

    @Test
    fun `the bundled occasions all have a known date rule`() = runTest {
        val repository = OccasionRepositoryImpl(loader, db.offeringCheckDao(), db.customOfferingDao(), clock)

        assertEquals(loader.pack().occasions.size, repository.occasions().size)
    }

    @Test
    fun `saving a reading position keeps the favorite and marks it in progress`() = runTest {
        val repository = ReadingStateRepositoryImpl(db.readingStateDao(), clock)

        repository.savePosition(ContentType.SUTRA, "chu_dai_bi", partIndex = 0, offset = 0)
        assertNull(repository.observeInProgress().first())
        repository.toggleFavorite(ContentType.SUTRA, "kinh_a_di_da")
        repository.savePosition(ContentType.SUTRA, "kinh_a_di_da", partIndex = 4, offset = 30)

        val state = repository.observe(ContentType.SUTRA, "kinh_a_di_da").first()!!
        assertTrue(state.isFavorite)
        assertEquals(4, state.partIndex)
        assertEquals(30, state.offset)
        assertEquals(Instant.fromEpochMilliseconds(1_000), state.lastOpenedAt)
        assertEquals("kinh_a_di_da", repository.observeInProgress().first()?.contentId)
    }

    @Test
    fun `today stats count only sessions of the local day`() = runTest {
        val repository = PracticeRepositoryImpl(db.practiceSessionDao(), env.dataStoreManager("prefs"))
        val zone = TimeZone.currentSystemDefault()
        val today = LocalDate(2026, 12, 1)
        fun at(date: LocalDate, hour: Int, minute: Int) = LocalDateTime(date.year, date.month, date.day, hour, minute).toInstant(zone)

        repository.record(PracticeSession(0, PracticeType.MO, at(LocalDate(2026, 11, 30), 23, 30), 60, 99))
        repository.record(PracticeSession(0, PracticeType.MO, at(today, 0, 30), 60, 54))
        repository.record(PracticeSession(0, PracticeType.MALA, at(today, 23, 59), 840, 216))

        val stats = repository.observeToday(today).first()
        assertEquals(54, stats.strikeCount)
        assertEquals(216, stats.beadCount)
        assertEquals(2, stats.roundCount)
        assertEquals(14, stats.malaMinutes)
    }

    @Test
    fun `search finds the same sutra for every way of typing`() = runTest {
        val indexer = ContentIndexer(loader, db.contentFtsDao())
        val repository = SutraRepositoryImpl(loader, db.readingStateDao(), indexer)

        val queries = listOf("chu dai bi", "CHÚ ĐẠI BI", "dai bi").map { it.foldVietnamese() }

        val results = queries.map { query -> repository.search(query).map { sutra -> sutra.id } }
        assertEquals("chu_dai_bi", results.first().first())
        results.forEach { assertEquals(results.first(), it) }
        assertEquals("kinh_a_di_da", repository.search("a di da").first().id)
        assertTrue(repository.search("khong co bai nay").isEmpty())
        assertTrue(repository.search("").isEmpty())
        assertEquals(loader.pack().manifest.contentVersion, db.contentFtsDao().indexedVersion())
    }

    @Test
    fun `the index is rebuilt only when the content version changes`() = runTest {
        val prayers = { indexer: ContentIndexer -> PrayerRepositoryImpl(loader, db.readingStateDao(), indexer) }
        val version = loader.pack().manifest.contentVersion

        db.contentFtsDao().replaceAll(emptyList(), contentVersion = "old")
        assertEquals("van_khan_ram", prayers(ContentIndexer(loader, db.contentFtsDao())).search("van khan ram").firstOrNull()?.id)

        db.contentFtsDao().replaceAll(emptyList(), contentVersion = version)
        assertTrue(prayers(ContentIndexer(loader, db.contentFtsDao())).search("ram").isEmpty())
    }

    @Test
    fun `favorite prayers skip ids missing from the pack and categories count their prayers`() = runTest {
        val readingState = ReadingStateRepositoryImpl(db.readingStateDao(), clock)
        val prayers = PrayerRepositoryImpl(loader, db.readingStateDao(), ContentIndexer(loader, db.contentFtsDao()))

        readingState.toggleFavorite(ContentType.PRAYER, "van_khan_ram")
        readingState.toggleFavorite(ContentType.PRAYER, "missing_prayer")

        assertEquals(listOf("van_khan_ram"), prayers.observeFavorites().first().map { it.id })
        assertEquals(
            mapOf(
                "hang_thang" to 8, "le_tet" to 10, "tiet_le" to 10, "gio" to 3,
                "nha_cua" to 5, "gia_dinh" to 5, "than_linh" to 4, "di_le" to 6,
            ),
            prayers.categories().associate { it.id to it.count },
        )
    }

    @Test
    fun `custom offerings can be added observed and removed`() = runTest {
        val repository = OccasionRepositoryImpl(loader, db.offeringCheckDao(), db.customOfferingDao(), clock)

        repository.addCustomOffering("tet", "Hoa mai")
        repository.addCustomOffering("tet", "Nhang trầm")

        val offerings = repository.customOfferings("tet").first()
        assertEquals(2, offerings.size)
        assertEquals("Hoa mai", offerings[0].text)
        assertEquals("Nhang trầm", offerings[1].text)

        repository.removeCustomOffering("tet", offerings[0].id)
        val afterRemove = repository.customOfferings("tet").first()
        assertEquals(1, afterRemove.size)
        assertEquals("Nhang trầm", afterRemove[0].text)
    }

    @Test
    fun `removing custom offering also removes its checks`() = runTest {
        val repository = OccasionRepositoryImpl(loader, db.offeringCheckDao(), db.customOfferingDao(), clock)

        repository.addCustomOffering("tet", "Hoa mai")
        val offerings = repository.customOfferings("tet").first()
        val customId = offerings[0].id
        val checkIndex = -customId.toInt()

        repository.toggleOffering("tet", LocalDate(2026, 12, 16), checkIndex)
        assertEquals(setOf(checkIndex), repository.offeringChecks("tet", LocalDate(2026, 12, 16)).first())

        repository.removeCustomOffering("tet", customId)

        val checksAfterRemove = repository.offeringChecks("tet", LocalDate(2026, 12, 16)).first()
        assertTrue(checksAfterRemove.isEmpty())
    }

    @Test
    fun `custom offerings of one key can be taken out and put back with their ids`() = runTest {
        val repository = OccasionRepositoryImpl(loader, db.offeringCheckDao(), db.customOfferingDao(), clock)
        repository.addCustomOffering("deceased:1", "Xôi gấc")
        repository.addCustomOffering("deceased:2", "Hoa cúc")
        val taken = repository.customOfferingsOf("deceased:1")

        repository.deleteCustomOfferings("deceased:1")

        assertTrue(repository.customOfferingsOf("deceased:1").isEmpty())
        assertEquals(listOf("Hoa cúc"), repository.customOfferingsOf("deceased:2").map { it.text })

        repository.restoreCustomOfferings(taken)

        assertEquals(taken, repository.customOfferingsOf("deceased:1"))
    }

    @Test
    fun `offering marks before a date are removed and later ones are kept`() = runTest {
        val repository = OccasionRepositoryImpl(loader, db.offeringCheckDao(), db.customOfferingDao(), clock)
        repository.toggleOffering("tet", LocalDate(2025, 1, 30), 0)
        repository.toggleOffering("deceased:1", LocalDate(2025, 6, 1), -2)
        repository.toggleOffering("tet", LocalDate(2026, 2, 17), 1)

        repository.deleteOfferingChecksBefore(LocalDate(2025, 12, 17))

        assertTrue(repository.offeringChecks("tet", LocalDate(2025, 1, 30)).first().isEmpty())
        assertTrue(repository.offeringChecks("deceased:1", LocalDate(2025, 6, 1)).first().isEmpty())
        assertEquals(setOf(1), repository.offeringChecks("tet", LocalDate(2026, 2, 17)).first())
    }
}
