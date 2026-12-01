package com.decoutkhanqindev.hoadang.core.data

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.calendar.SolarTerm
import com.decoutkhanqindev.hoadang.core.content.dto.OccasionRuleContentDto
import com.decoutkhanqindev.hoadang.core.data.mapper.prayerBlocks
import com.decoutkhanqindev.hoadang.core.data.mapper.prayerPlainText
import com.decoutkhanqindev.hoadang.core.data.mapper.toDomain
import com.decoutkhanqindev.hoadang.core.data.mapper.toEntity
import com.decoutkhanqindev.hoadang.core.database.entity.DeceasedEntity
import com.decoutkhanqindev.hoadang.core.database.entity.PracticeSessionEntity
import com.decoutkhanqindev.hoadang.core.database.entity.ReadingStateEntity
import com.decoutkhanqindev.hoadang.core.datastore.model.MeditationPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.NotificationPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.WidgetPrefs
import com.decoutkhanqindev.hoadang.core.datastore.model.WidgetStylePrefs
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.ContentType
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeSession
import com.decoutkhanqindev.hoadang.core.domain.model.PracticeType
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerBlock
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerField
import com.decoutkhanqindev.hoadang.core.domain.model.ReadingState
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetStyle
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class MapperTest {
    private val deceased = Deceased(
        id = 7,
        fullName = "Nguyễn Thị B",
        relation = Relation.PATERNAL_GRANDMOTHER,
        customRelation = null,
        deathDate = LunarDate(day = 15, month = 4, year = 2020, isLeapMonth = true),
        photoPath = null,
        note = null,
        reminder = AnniversaryReminder(daysBefore = 3, time = LocalTime(6, 45), isEveningBeforeEnabled = false, eveningTime = LocalTime(19, 30)),
    )

    @Test
    fun `deceased with null fields and a leap month maps both ways`() {
        val entity = deceased.toEntity(createdAtMillis = 10, updatedAtMillis = 20)

        assertEquals("paternal_grandmother", entity.relation)
        assertEquals(405, entity.remindMinuteOfDay)
        assertEquals(1170, entity.eveningMinuteOfDay)
        assertEquals(true, entity.isDeathLeap)
        assertEquals(10, entity.createdAtMillis)
        assertEquals(20, entity.updatedAtMillis)
        assertEquals(deceased, entity.toDomain())
    }

    @Test
    fun `deceased with every field filled maps both ways`() {
        val full = deceased.copy(
            relation = Relation.OTHER,
            customRelation = "Bác cả",
            deathDate = LunarDate(day = 30, month = 12, year = 1998, isLeapMonth = false),
            photoPath = "portraits/7.jpg",
            note = "Ghi chú",
        )

        assertEquals(full, full.toEntity(createdAtMillis = 1, updatedAtMillis = 2).toDomain())
    }

    @Test
    fun `an unknown stored relation reads as other`() {
        val entity = deceased.toEntity(0, 0).copy(relation = "cousin")

        assertEquals(Relation.OTHER, entity.toDomain().relation)
    }

    @Test
    fun `stored relation ids stay fixed`() {
        assertEquals(
            listOf(
                "paternal_grandfather",
                "paternal_grandmother",
                "maternal_grandfather",
                "maternal_grandmother",
                "father",
                "mother",
                "other",
            ),
            Relation.entries.map { deceased.copy(relation = it).toEntity(0, 0).relation },
        )
    }

    @Test
    fun `solar and lunar personal events map both ways`() {
        val solar = PersonalEvent(
            id = 3,
            title = "Sinh nhật mẹ",
            date = EventDate.Solar(LocalDate(1970, 2, 28)),
            isYearly = true,
            reminder = EventReminder(daysBefore = 2, time = LocalTime(8, 0)),
        )
        val lunar = solar.copy(id = 4, date = EventDate.Lunar(LunarDate(10, 3, 2023, isLeapMonth = true)), isYearly = false)

        val solarEntity = solar.toEntity(createdAtMillis = 5)
        val lunarEntity = lunar.toEntity(createdAtMillis = 6)

        assertEquals("solar", solarEntity.calendarType)
        assertEquals(false, solarEntity.isLeap)
        assertEquals("lunar", lunarEntity.calendarType)
        assertEquals(true, lunarEntity.isLeap)
        assertEquals(solar, solarEntity.toDomain())
        assertEquals(lunar, lunarEntity.toDomain())
    }

    @Test
    fun `offering check maps both ways with an ISO instance date`() {
        val check = OfferingCheck(
            key = "deceased:7",
            instanceDate = LocalDate(2026, 12, 16),
            itemIndex = 2,
            checkedAt = Instant.fromEpochMilliseconds(1_764_000_000_000),
        )

        val entity = check.toEntity()

        assertEquals("2026-12-16", entity.instanceDate)
        assertEquals(check, entity.toDomain())
    }

    @Test
    fun `reading state maps both ways and an unknown type is dropped`() {
        val state = ReadingState(
            contentType = ContentType.SUTRA,
            contentId = "chu_dai_bi",
            partIndex = 4,
            offset = 120,
            isFavorite = true,
            lastOpenedAt = null,
        )

        val entity = state.toEntity()

        assertEquals("sutra", entity.contentType)
        assertEquals(state, entity.toDomain())
        assertNull(ReadingStateEntity("audio", "x", 0, 0, false, null).toDomain())
    }

    @Test
    fun `practice session maps both ways and an unknown type is dropped`() {
        val session = PracticeSession(
            id = 9,
            type = PracticeType.MALA,
            startedAt = Instant.fromEpochMilliseconds(1_764_000_000_000),
            durationSeconds = 840,
            count = 258,
        )

        val entity = session.toEntity()

        assertEquals("mala", entity.type)
        assertEquals(session, entity.toDomain())
        assertNull(PracticeSessionEntity(1, "breathing", 0, 0, 0).toDomain())
    }

    @Test
    fun `entity minute of day reads back as a local time`() {
        val entity = DeceasedEntity(
            fullName = "A",
            relation = "father",
            customRelation = null,
            deathDay = 1,
            deathMonth = 1,
            deathYear = 2000,
            isDeathLeap = false,
            photoPath = null,
            note = null,
            remindDaysBefore = 7,
            remindMinuteOfDay = 0,
            isEveningBeforeEnabled = true,
            eveningMinuteOfDay = 23 * 60 + 59,
            createdAtMillis = 0,
            updatedAtMillis = 0,
        )

        assertEquals(LocalTime(0, 0), entity.toDomain().reminder.time)
        assertEquals(LocalTime(23, 59), entity.toDomain().reminder.eveningTime)
    }

    @Test
    fun `prayer body splits into text and known fields without changing the text`() {
        val body = "Đoạn mẫu 1 {{lunar_date}} Đoạn mẫu 2 {{devotee_name}}{{unknown_field}} Đoạn mẫu 3"

        assertEquals(
            listOf(
                PrayerBlock.Text("Đoạn mẫu 1 "),
                PrayerBlock.Field(PrayerField.LUNAR_DATE),
                PrayerBlock.Text(" Đoạn mẫu 2 "),
                PrayerBlock.Field(PrayerField.DEVOTEE_NAME),
                PrayerBlock.Text("{{unknown_field}} Đoạn mẫu 3"),
            ),
            prayerBlocks(body),
        )
        assertEquals(listOf(PrayerBlock.Field(PrayerField.DECEASED_NAME)), prayerBlocks("{{deceased_name}}"))
        assertEquals("Đoạn mẫu 1   Đoạn mẫu 2", prayerPlainText("Đoạn mẫu 1 {{solar_date}} Đoạn mẫu 2"))
    }

    @Test
    fun `occasion rules map every known type and reject the rest`() {
        assertEquals(OccasionDateRule.LunarYearly(12, 30), OccasionRuleContentDto("lunar_yearly", month = 12, day = 30).toDomain())
        assertEquals(OccasionDateRule.LunarMonthly(15), OccasionRuleContentDto("lunar_monthly", day = 15).toDomain())
        assertEquals(
            OccasionDateRule.SolarTermDay(SolarTerm.THANH_MINH),
            OccasionRuleContentDto("solar_term", term = "thanh_minh").toDomain(),
        )
        assertEquals(OccasionDateRule.SolarYearly(9, 2), OccasionRuleContentDto("solar_yearly", month = 9, day = 2).toDomain())
        assertNull(OccasionRuleContentDto("lunar_yearly", month = 1).toDomain())
        assertNull(OccasionRuleContentDto("solar_term", term = "unknown").toDomain())
        assertNull(OccasionRuleContentDto("weekly").toDomain())
    }

    @Test
    fun `notification prefs map to reminder settings`() {
        val prefs = NotificationPrefs(isMoonDayMorningEnabled = true, occasionEnabled = mapOf("tet" to false), occasionTime = LocalTime(8, 0))

        val settings = prefs.toDomain()

        assertEquals(prefs.isMoonDaysEnabled, settings.isMoonDaysEnabled)
        assertEquals(prefs.moonDayTime, settings.moonDayTime)
        assertEquals(true, settings.isMoonDayMorningEnabled)
        assertEquals(mapOf("tet" to false), settings.occasionEnabled)
        assertEquals(listOf(7, 1), settings.occasionDaysBefore)
        assertEquals(LocalTime(8, 0), settings.occasionTime)
        assertEquals(prefs.isAnniversariesEnabled, settings.isAnniversariesEnabled)
    }

    @Test
    fun `meditation prefs map iso day numbers and drop invalid ones`() {
        val prefs = MeditationPrefs(isMindfulnessEnabled = true, days = setOf(1, 5, 7, 0, 9), skipUntil = LocalDate(2026, 12, 1))

        val settings = prefs.toDomain()

        assertEquals(true, settings.isEnabled)
        assertEquals(30, settings.intervalMinutes)
        assertEquals(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY, DayOfWeek.SUNDAY), settings.days)
        assertEquals(LocalTime(7, 0), settings.windowStart)
        assertEquals(LocalTime(21, 0), settings.windowEnd)
        assertEquals("bell_small", settings.bellId)
        assertEquals(LocalDate(2026, 12, 1), settings.skipUntil)
    }

    @Test
    fun `widget prefs map every style`() {
        val prefs = WidgetPrefs(
            styles = mapOf("day_small" to WidgetStylePrefs(background = "dark", opacity = 0.9f, isEventLineVisible = false)),
            wideMode = "quote",
            countdownTarget = "deceased:7",
        )

        val settings = prefs.toDomain()

        assertEquals(mapOf("day_small" to WidgetStyle("dark", 0.9f, "system", "large", false)), settings.styles)
        assertEquals("quote", settings.wideMode)
        assertEquals("deceased:7", settings.countdownTarget)
    }
}
