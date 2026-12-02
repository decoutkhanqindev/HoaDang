package com.decoutkhanqindev.hoadang.core.content

import com.decoutkhanqindev.hoadang.core.content.dto.AlmanacContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.AnniversaryRulesContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.CategoryContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.HolidaysContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.ManifestContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.PhraseContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.OccasionContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.PrayerContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.QuoteContentDto
import com.decoutkhanqindev.hoadang.core.content.dto.SutraContentDto
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okio.ByteString.Companion.toByteString

object ContentPackParser {
    const val SCHEMA_VERSION = 1
    const val MANIFEST_FILE = "manifest.json"

    private const val PRAYER_CATEGORIES_FILE = "prayer_categories.json"
    private const val PRAYERS_FILE = "prayers.json"
    private const val SUTRA_CATEGORIES_FILE = "sutra_categories.json"
    private const val SUTRAS_FILE = "sutras.json"
    private const val OCCASIONS_FILE = "occasions.json"
    private const val HOLIDAYS_FILE = "holidays.json"
    private const val QUOTES_FILE = "quotes.json"
    private const val ALMANAC_FILE = "almanac.json"
    private const val ANNIVERSARY_RULES_FILE = "anniversary_rules.json"
    private const val PHRASES_FILE = "phrases.json"

    val DATA_FILES = listOf(
        PRAYER_CATEGORIES_FILE,
        PRAYERS_FILE,
        SUTRA_CATEGORIES_FILE,
        SUTRAS_FILE,
        OCCASIONS_FILE,
        HOLIDAYS_FILE,
        QUOTES_FILE,
        ALMANAC_FILE,
        ANNIVERSARY_RULES_FILE
    )

    val OPTIONAL_FILES = listOf(PHRASES_FILE)
    const val MAX_DROP_PERCENT = 10

    private val json = Json { ignoreUnknownKeys = true }

    fun parse(files: Map<String, ByteArray>): ContentPackCheck =
        read(files, current = null)

    fun validateUpdate(files: Map<String, ByteArray>, current: ContentPack): ContentPackCheck =
        read(files, current)

    private fun read(files: Map<String, ByteArray>, current: ContentPack?): ContentPackCheck {
        val manifestBytes = files[MANIFEST_FILE]
            ?: return invalid(ContentPackProblem.MissingFile(MANIFEST_FILE))

        val manifest = decode<ManifestContentDto>(manifestBytes)
            ?: return invalid(ContentPackProblem.ParseFailed(MANIFEST_FILE))

        if (manifest.schemaVersion != SCHEMA_VERSION) {
            return invalid(ContentPackProblem.UnsupportedSchema(manifest.schemaVersion))
        }

        val fileShaMap = manifest.files.associate { it.name to it.sha256 }

        for (name in DATA_FILES + OPTIONAL_FILES.filter { it in files }) {
            val bytes = files[name] ?: return invalid(ContentPackProblem.MissingFile(name))
            if (current != null) {
                val expectedSha = fileShaMap[name] ?: return invalid(ContentPackProblem.MissingFile(name))
                if (!bytes.toByteString().sha256().hex().equals(expectedSha, ignoreCase = true)) {
                    return invalid(ContentPackProblem.ShaMismatch(name))
                }
            }
        }

        val prayerCategories = decode<List<CategoryContentDto>>(files.getValue(PRAYER_CATEGORIES_FILE))
            ?: return invalid(ContentPackProblem.ParseFailed(PRAYER_CATEGORIES_FILE))

        val prayers = decode<List<PrayerContentDto>>(files.getValue(PRAYERS_FILE))
            ?: return invalid(ContentPackProblem.ParseFailed(PRAYERS_FILE))

        val sutraCategories = decode<List<CategoryContentDto>>(files.getValue(SUTRA_CATEGORIES_FILE))
            ?: return invalid(ContentPackProblem.ParseFailed(SUTRA_CATEGORIES_FILE))

        val sutras = decode<List<SutraContentDto>>(files.getValue(SUTRAS_FILE))
            ?: return invalid(ContentPackProblem.ParseFailed(SUTRAS_FILE))

        val occasions = decode<List<OccasionContentDto>>(files.getValue(OCCASIONS_FILE))
            ?: return invalid(ContentPackProblem.ParseFailed(OCCASIONS_FILE))

        val holidays = decode<HolidaysContentDto>(files.getValue(HOLIDAYS_FILE))
            ?: return invalid(ContentPackProblem.ParseFailed(HOLIDAYS_FILE))

        val quotes = decode<List<QuoteContentDto>>(files.getValue(QUOTES_FILE))
            ?: return invalid(ContentPackProblem.ParseFailed(QUOTES_FILE))

        val almanac = decode<AlmanacContentDto>(files.getValue(ALMANAC_FILE))
            ?: return invalid(ContentPackProblem.ParseFailed(ALMANAC_FILE))

        val anniversaryRules = decode<AnniversaryRulesContentDto>(files.getValue(ANNIVERSARY_RULES_FILE))
            ?: return invalid(ContentPackProblem.ParseFailed(ANNIVERSARY_RULES_FILE))

        val phrases = files[PHRASES_FILE]?.let {
            decode<List<PhraseContentDto>>(it) ?: return invalid(ContentPackProblem.ParseFailed(PHRASES_FILE))
        }.orEmpty()

        val pack = ContentPack(
            manifest = manifest,
            prayerCategories = prayerCategories,
            prayers = prayers,
            sutraCategories = sutraCategories,
            sutras = sutras,
            occasions = occasions,
            holidays = holidays,
            quotes = quotes,
            almanac = almanac,
            anniversaryRules = anniversaryRules,
            phrases = phrases,
        )

        if (current != null) {
            val dropChecks = listOf(
                Triple(PRAYERS_FILE, current.prayers.size, prayers.size),
                Triple(SUTRAS_FILE, current.sutras.size, sutras.size),
                Triple(OCCASIONS_FILE, current.occasions.size, occasions.size),
                Triple(QUOTES_FILE, current.quotes.size, quotes.size)
            )
            val dropped = dropChecks.firstOrNull { (_, before, after) ->
                after * 100 < before * (100 - MAX_DROP_PERCENT)
            }
            if (dropped != null) {
                return invalid(ContentPackProblem.CountDropped(dropped.first, dropped.second, dropped.third))
            }
        }

        return ContentPackCheck.Valid(pack)
    }

    private inline fun <reified T> decode(bytes: ByteArray): T? {
        return try {
            json.decodeFromString<T>(bytes.decodeToString())
        } catch (e: SerializationException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    private fun invalid(problem: ContentPackProblem) = ContentPackCheck.Invalid(problem)
}
