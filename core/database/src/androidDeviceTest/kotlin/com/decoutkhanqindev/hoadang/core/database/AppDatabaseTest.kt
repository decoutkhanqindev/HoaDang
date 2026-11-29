package com.decoutkhanqindev.hoadang.core.database

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.decoutkhanqindev.hoadang.core.database.entity.ContentFtsEntity
import com.decoutkhanqindev.hoadang.core.database.entity.DeceasedEntity
import com.decoutkhanqindev.hoadang.core.database.entity.OfferingCheckEntity
import com.decoutkhanqindev.hoadang.core.database.entity.PersonalEventEntity
import com.decoutkhanqindev.hoadang.core.database.entity.PracticeSessionEntity
import com.decoutkhanqindev.hoadang.core.database.entity.ReadingStateEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    private val targetContext = InstrumentationRegistry.getInstrumentation().targetContext

    companion object {
        private const val TEST_DB = "app_database_test.db"
    }

    private lateinit var db: AppDatabase
    private lateinit var dbFile: File

    @Before
    fun setup() {
        dbFile = targetContext.getDatabasePath(TEST_DB)
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()
        db = createAppDatabase(
            Room.databaseBuilder<AppDatabase>(
                context = targetContext,
                name = dbFile.absolutePath
            )
        )
    }

    @After
    fun teardown() {
        db.close()
        if (dbFile.exists()) dbFile.delete()
    }

    @Test
    fun `database version 1 keeps every table after close and reopen`() = runTest {
        val deceased = DeceasedEntity(
            fullName = "Nguyễn Văn A",
            relation = "PATERNAL_GRANDFATHER",
            customRelation = null,
            deathDay = 15,
            deathMonth = 8,
            deathYear = 2020,
            isDeathLeap = true,
            photoPath = null,
            note = null,
            remindDaysBefore = 7,
            remindMinuteOfDay = 540,
            isEveningBeforeEnabled = true,
            eveningMinuteOfDay = 1080,
            createdAtMillis = 1000000L,
            updatedAtMillis = 1000000L,
        )
        val deceasedId = db.deceasedDao().insert(deceased)

        val event = PersonalEventEntity(
            title = "Sự kiện test",
            calendarType = "lunar",
            day = 10,
            month = 5,
            year = 2020,
            isLeap = false,
            isYearly = true,
            remindDaysBefore = 1,
            remindMinuteOfDay = 540,
            createdAtMillis = 2000000L,
        )
        val eventId = db.personalEventDao().insert(event)

        val offeringCheck = OfferingCheckEntity(
            occasionId = "test_occasion",
            instanceDate = "2026-12-08",
            itemIndex = 0,
            checkedAtMillis = 3000000L,
        )
        db.offeringCheckDao().insert(offeringCheck)

        val readingState = ReadingStateEntity(
            contentType = "prayer",
            contentId = "p1",
            partIndex = 0,
            charOffset = 100,
            isFavorite = true,
            lastOpenedAtMillis = null,
        )
        db.readingStateDao().upsert(readingState)

        val practiceSession = PracticeSessionEntity(
            type = "mo",
            startedAtMillis = 4000000L,
            durationSeconds = 300,
            count = 108,
        )
        db.practiceSessionDao().insert(practiceSession)

        db.contentFtsDao().insertAll(
            listOf(
                ContentFtsEntity("prayer", "p1", "van khan mung mot", "noi dung van khan"),
                ContentFtsEntity("sutra", "s1", "chu dai bi", "noi dung chu dai bi"),
            )
        )

        db.close()

        db = createAppDatabase(
            Room.databaseBuilder<AppDatabase>(
                context = targetContext,
                name = dbFile.absolutePath
            )
        )

        val allDeceased = db.deceasedDao().getAll()
        assertEquals(1, allDeceased.size)
        assertEquals(deceased.copy(id = deceasedId), allDeceased[0])

        val allEvents = db.personalEventDao().getAll()
        assertEquals(1, allEvents.size)
        assertEquals(event.copy(id = eventId), allEvents[0])

        val allOfferingChecks = db.offeringCheckDao().getAll()
        assertEquals(1, allOfferingChecks.size)
        assertEquals(offeringCheck, allOfferingChecks[0])

        val allReadingStates = db.readingStateDao().getAll()
        assertEquals(1, allReadingStates.size)
        assertEquals(readingState, allReadingStates[0])

        val allPracticeSessions = db.practiceSessionDao().getAll()
        assertEquals(1, allPracticeSessions.size)
        assertEquals(practiceSession.copy(id = allPracticeSessions[0].id), allPracticeSessions[0])

        assertEquals(2, db.contentFtsDao().count())
    }

    @Test
    fun `deceased observeAll orders by lunar death month then day`() = runTest {
        val d1 = DeceasedEntity(
            fullName = "Người 1",
            relation = "PATERNAL_GRANDFATHER",
            customRelation = null,
            deathDay = 20,
            deathMonth = 10,
            deathYear = 2020,
            isDeathLeap = false,
            photoPath = null,
            note = null,
            remindDaysBefore = 7,
            remindMinuteOfDay = 540,
            isEveningBeforeEnabled = true,
            eveningMinuteOfDay = 1080,
            createdAtMillis = 1000000L,
            updatedAtMillis = 1000000L,
        )
        val d2 = DeceasedEntity(
            fullName = "Người 2",
            relation = "PATERNAL_GRANDMOTHER",
            customRelation = null,
            deathDay = 5,
            deathMonth = 3,
            deathYear = 2019,
            isDeathLeap = false,
            photoPath = null,
            note = null,
            remindDaysBefore = 7,
            remindMinuteOfDay = 540,
            isEveningBeforeEnabled = true,
            eveningMinuteOfDay = 1080,
            createdAtMillis = 2000000L,
            updatedAtMillis = 2000000L,
        )
        val d3 = DeceasedEntity(
            fullName = "Người 3",
            relation = "MATERNAL_GRANDFATHER",
            customRelation = null,
            deathDay = 15,
            deathMonth = 3,
            deathYear = 2021,
            isDeathLeap = false,
            photoPath = null,
            note = null,
            remindDaysBefore = 7,
            remindMinuteOfDay = 540,
            isEveningBeforeEnabled = true,
            eveningMinuteOfDay = 1080,
            createdAtMillis = 3000000L,
            updatedAtMillis = 3000000L,
        )

        db.deceasedDao().insertAll(listOf(d1, d2, d3))

        val observed = db.deceasedDao().observeAll().first()
        assertEquals(3, observed.size)
        assertEquals("Người 2", observed[0].fullName)
        assertEquals("Người 3", observed[1].fullName)
        assertEquals("Người 1", observed[2].fullName)
    }

    @Test
    fun `offering check toggles on and off and deleteBefore removes only older instances`() = runTest {
        val occasionId = "occasion_1"
        val today = "2026-12-08"
        val yesterday = "2026-12-07"
        val oldDate = "2025-06-01"

        db.offeringCheckDao().insert(OfferingCheckEntity(occasionId, today, 0, 1000L))
        db.offeringCheckDao().insert(OfferingCheckEntity(occasionId, today, 1, 1000L))
        db.offeringCheckDao().insert(OfferingCheckEntity(occasionId, yesterday, 0, 1000L))
        db.offeringCheckDao().insert(OfferingCheckEntity(occasionId, oldDate, 0, 1000L))

        val checkedToday = db.offeringCheckDao().observeCheckedIndices(occasionId, today).first()
        assertEquals(listOf(0, 1), checkedToday)

        db.offeringCheckDao().delete(occasionId, today, 0)
        val afterDelete = db.offeringCheckDao().observeCheckedIndices(occasionId, today).first()
        assertEquals(listOf(1), afterDelete)

        db.offeringCheckDao().deleteBefore("2026-01-01")
        assertEquals(2, db.offeringCheckDao().getAll().size)
        assertNotNull(db.offeringCheckDao().get(occasionId, today, 1))
        assertNotNull(db.offeringCheckDao().get(occasionId, yesterday, 0))
        assertNull(db.offeringCheckDao().get(occasionId, oldDate, 0))
    }

    @Test
    fun `reading state upsert keeps one row and favorites and recent follow last opened time`() = runTest {
        val contentType = "prayer"

        db.readingStateDao().upsert(
            ReadingStateEntity(contentType, "p1", 0, 100, false, 1000L)
        )
        db.readingStateDao().upsert(
            ReadingStateEntity(contentType, "p1", 1, 200, true, 2000L)
        )

        assertEquals(1, db.readingStateDao().getAll().size)
        val state = db.readingStateDao().get(contentType, "p1")
        assertNotNull(state)
        assertEquals(1, state.partIndex)
        assertEquals(200, state.charOffset)
        assertTrue(state.isFavorite)
        assertEquals(2000L, state.lastOpenedAtMillis)

        db.readingStateDao().upsert(ReadingStateEntity(contentType, "p2", 0, 0, true, 3000L))
        db.readingStateDao().upsert(ReadingStateEntity(contentType, "p3", 0, 0, false, 1000L))

        val favorites = db.readingStateDao().observeFavorites(contentType).first()
        assertEquals(listOf("p2", "p1"), favorites.map { it.contentId })

        val recent = db.readingStateDao().observeRecent(contentType, 10).first()
        assertEquals(listOf("p2", "p1", "p3"), recent.map { it.contentId })

        val latest = db.readingStateDao().observeLatestOpened(contentType).first()
        assertNotNull(latest)
        assertEquals("p1", latest.contentId)
    }

    @Test
    fun `practice session observeBetween includes start and excludes end`() = runTest {
        db.practiceSessionDao().insert(PracticeSessionEntity(type = "mo", startedAtMillis = 1000L, durationSeconds = 60, count = 10))
        db.practiceSessionDao().insert(PracticeSessionEntity(type = "bell", startedAtMillis = 2000L, durationSeconds = 120, count = 20))
        db.practiceSessionDao().insert(PracticeSessionEntity(type = "mala", startedAtMillis = 3000L, durationSeconds = 180, count = 108))

        val sessions = db.practiceSessionDao().observeBetween(1000L, 3000L).first()
        assertEquals(2, sessions.size)
        assertEquals(listOf(1000L, 2000L), sessions.map { it.startedAtMillis })
    }

    @Test
    fun `content search matches folded prefix and filters by content type`() = runTest {
        db.contentFtsDao().replaceAll(
            listOf(
                ContentFtsEntity("prayer", "p1", "van khan mung mot", "noi dung"),
                ContentFtsEntity("sutra", "s1", "chu dai bi", "noi dung chu dai bi"),
            ),
            contentVersion = "1.0.0"
        )
        assertEquals("1.0.0", db.contentFtsDao().indexedVersion())

        val match = ftsMatchQuery("dai bi")!!
        val sutraResults = db.contentFtsDao().search(match, "sutra")
        assertEquals(1, sutraResults.size)
        assertEquals("s1", sutraResults[0].contentId)

        val prayerResults = db.contentFtsDao().search(match, "prayer")
        assertTrue(prayerResults.isEmpty())

        db.contentFtsDao().replaceAll(listOf(ContentFtsEntity("prayer", "p2", "kinh moi", "noi dung")), "1.0.1")
        assertEquals(2, db.contentFtsDao().count())
        assertEquals("1.0.1", db.contentFtsDao().indexedVersion())
        val newResults = db.contentFtsDao().search(ftsMatchQuery("kinh")!!, "prayer")
        assertEquals(1, newResults.size)
        assertEquals("p2", newResults[0].contentId)
    }
}
