package com.decoutkhanqindev.hoadang.core.content

import okio.ByteString.Companion.toByteString

object ContentFixtures {
    fun createPack(
        prayers: Int = 10,
        sutras: Int = 4,
        occasions: Int = 4,
        quotes: Int = 5,
        schemaVersion: Int = 1,
        packVersion: Int = 2
    ): Map<String, ByteArray> {
        val files = mutableMapOf<String, ByteArray>()

        files["prayer_categories.json"] = createPrayerCategoriesJson().encodeToByteArray()
        files["prayers.json"] = createPrayersJson(prayers).encodeToByteArray()
        files["sutra_categories.json"] = createSutraCategoriesJson().encodeToByteArray()
        files["sutras.json"] = createSutrasJson(sutras).encodeToByteArray()
        files["occasions.json"] = createOccasionsJson(occasions).encodeToByteArray()
        files["holidays.json"] = createHolidaysJson().encodeToByteArray()
        files["quotes.json"] = createQuotesJson(quotes).encodeToByteArray()
        files["almanac.json"] = createAlmanacJson().encodeToByteArray()
        files["anniversary_rules.json"] = createAnniversaryRulesJson().encodeToByteArray()

        files["manifest.json"] = createManifestJson(files, schemaVersion, packVersion).encodeToByteArray()

        return files
    }

    fun updateManifest(files: MutableMap<String, ByteArray>, schemaVersion: Int = 1, packVersion: Int = 2) {
        files["manifest.json"] = createManifestJson(files, schemaVersion, packVersion).encodeToByteArray()
    }

    private fun createManifestJson(files: Map<String, ByteArray>, schemaVersion: Int, packVersion: Int): String {
        val fileList = files.filterKeys { it != "manifest.json" }.map { (name, bytes) ->
            val sha256 = bytes.toByteString().sha256().hex()
            """{"name":"$name","sha256":"$sha256"}"""
        }

        return """{"schemaVersion":$schemaVersion,"packVersion":$packVersion,"contentVersion":"0.2.0","publishedAt":"2026-11-29","minAppVersion":"1.0.0","files":[${fileList.joinToString(",")}]}"""
    }

    private fun createPrayerCategoriesJson(): String {
        return """[{"id":"hang_thang","name":"Hằng tháng","iconKey":"moon"},{"id":"le_tet","name":"Lễ Tết","iconKey":"lantern"}]"""
    }

    private fun createPrayersJson(count: Int): String {
        val prayers = (1..count).map { i ->
            val offerings = """[{"text":"Hoa tươi","note":null},{"text":"Trái cây","note":null}]"""
            """{"id":"prayer_$i","code":"VK${i.toString().padStart(2,'0')}","title":"Văn khấn $i","categoryId":"hang_thang","minutes":3,"whenToUse":"Đoạn mẫu $i","offerings":$offerings,"body":"Đoạn mẫu $i {{lunar_date}} {{devotee_name}}","source":"Gói mẫu","reviewedBy":"Chưa duyệt","reviewedAt":"2026-11-29"}"""
        }
        return "[${prayers.joinToString(",")}]"
    }

    private fun createSutraCategoriesJson(): String {
        return """[{"id":"chu","name":"Chú","iconKey":"bell"},{"id":"kinh","name":"Kinh","iconKey":"book"}]"""
    }

    private fun createSutrasJson(count: Int): String {
        val sutras = (1..count).map { i ->
            val parts = """[{"title":"Phần 1","text":"Đoạn mẫu $i","role":"intro"},{"title":"Phần 2","text":"Đoạn mẫu ${i+10}"}]"""
            """{"id":"sutra_$i","code":"K${i.toString().padStart(2,'0')}","title":"Kinh $i","categoryId":"kinh","minutes":10,"intro":"Đoạn mẫu intro","parts":$parts,"translator":"Chưa duyệt","source":"Gói mẫu","reviewedBy":"Chưa duyệt"}"""
        }
        return "[${sutras.joinToString(",")}]"
    }

    private fun createOccasionsJson(count: Int): String {
        val occasions = (1..count).map { i ->
            val offerings = """[{"text":"Hoa tươi","note":null}]"""
            val rule = when (i % 4) {
                1 -> """{"type":"lunar_yearly","month":$i,"day":1}"""
                2 -> """{"type":"solar_term","term":"thanh_minh"}"""
                3 -> """{"type":"lunar_monthly","day":$i}"""
                else -> """{"type":"lunar_monthly","day":$i}"""
            }
            val vegetarianOfferings = if (i % 2 == 0) """[{"text":"Mâm chay","note":null}]""" else "null"
            """{"id":"occasion_$i","name":"Dịp lễ $i","category":"yearly","rule":$rule,"summary":"Đoạn mẫu $i","offerings":$offerings,"vegetarianOfferings":$vegetarianOfferings,"prayerIds":["prayer_1"],"tips":["Mẹo $i"],"isDayOff":${i == 1},"isReminderDefault":true}"""
        }
        return "[${occasions.joinToString(",")}]"
    }

    private fun createHolidaysJson(): String {
        return """{"updatedAt":"2026-11-29","years":[{"year":2027,"holidays":[{"name":"Tết Nguyên Đán","from":"2027-02-05","to":"2027-02-09","isDayOff":true,"source":"Gói mẫu"}]}]}"""
    }

    private fun createQuotesJson(count: Int): String {
        val quotes = (1..count).map { i ->
            """{"id":"q${i.toString().padStart(3,'0')}","text":"Câu mẫu $i","source":"Gói mẫu","kind":"sample"}"""
        }
        return "[${quotes.joinToString(",")}]"
    }

    private fun createAlmanacJson(): String {
        return """{"version":1,"goodHoursByDayChi":{"rat":["rat","ox"],"ox":["tiger","cat"],"tiger":["rat","dragon"],"cat":["tiger","snake"],"dragon":["horse","goat"],"snake":["monkey","rooster"],"horse":["dog","pig"],"goat":["rat","ox"],"monkey":["tiger","cat"],"rooster":["dragon","snake"],"dog":["horse","goat"],"pig":["monkey","rooster"]}}"""
    }

    private fun createAnniversaryRulesJson(): String {
        return """{"firstYear":1,"finalYear":2,"leapMonthRule":"same_month_regular","missingDay30Rule":"use_day_29","prayerIds":{"first":"prayer_1","final":"prayer_2","regular":"prayer_3"}}"""
    }
}
