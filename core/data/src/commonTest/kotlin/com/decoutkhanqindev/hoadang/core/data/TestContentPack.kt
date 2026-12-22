package com.decoutkhanqindev.hoadang.core.data

import com.decoutkhanqindev.hoadang.core.content.ContentFiles
import com.decoutkhanqindev.hoadang.core.content.ContentPackLoader

object TestContentPack {
    private val files = mapOf(
        "manifest.json" to """
            {"schemaVersion":1,"packVersion":3,"contentVersion":"1.0.3","publishedAt":"2026-11-29",
             "minAppVersion":"1.0","files":[]}
        """,
        "prayer_categories.json" to """
            [{"id":"hang_thang","name":"Hằng tháng","iconKey":"moon"},
             {"id":"gio","name":"Ngày giỗ","iconKey":"incense"},
             {"id":"le_tet","name":"Lễ Tết","iconKey":"lantern"}]
        """,
        "prayers.json" to """
            [{"id":"p1","code":"VK01","title":"Văn khấn mùng 1","categoryId":"hang_thang","minutes":3,
              "whenToUse":"Đoạn mẫu 1","body":"Đoạn mẫu 2 {{lunar_date}} Đoạn mẫu 3","source":"Gói mẫu",
              "reviewedBy":"Chưa duyệt","reviewedAt":"2026-11-29"},
             {"id":"p2","code":"VK02","title":"Văn khấn rằm","categoryId":"hang_thang","minutes":3,
              "whenToUse":"Đoạn mẫu 4","body":"Đoạn mẫu 5","source":"Gói mẫu",
              "reviewedBy":"Chưa duyệt","reviewedAt":"2026-11-29"},
             {"id":"p3","code":"VK03","title":"Văn khấn giỗ","categoryId":"gio","minutes":5,
              "whenToUse":"Đoạn mẫu 6","body":"{{deceased_name}}","source":"Gói mẫu",
              "reviewedBy":"Chưa duyệt","reviewedAt":"2026-11-29"}]
        """,
        "sutra_categories.json" to """[{"id":"chu","name":"Chú","iconKey":"sutra"}]""",
        "sutras.json" to """
            [{"id":"s1","code":"CH01","title":"Chú Đại Bi","categoryId":"chu","minutes":8,"intro":"Đoạn mẫu 7",
              "parts":[{"title":"Phần 1","text":"Đoạn mẫu 8","role":"intro"},
                       {"title":"Phần 2","text":"Đoạn mẫu 9","role":"chorus"}],
              "translator":"Chưa duyệt","source":"Gói mẫu","reviewedBy":"Chưa duyệt"}]
        """,
        "occasions.json" to """
            [{"id":"mung1","name":"Mùng 1","category":"monthly","rule":{"type":"lunar_monthly","day":1},
              "summary":"Đoạn mẫu 10"},
             {"id":"tet","name":"Tết Nguyên Đán","category":"yearly","rule":{"type":"lunar_yearly","month":1,"day":1},
              "summary":"Đoạn mẫu 11","isDayOff":true},
             {"id":"thanh_minh","name":"Thanh Minh","category":"yearly",
              "rule":{"type":"solar_term","term":"thanh_minh"},"summary":"Đoạn mẫu 12"},
             {"id":"quoc_khanh","name":"Quốc khánh","category":"yearly",
              "rule":{"type":"solar_yearly","month":9,"day":2},"summary":"Đoạn mẫu 13"},
             {"id":"weekly","name":"Hằng tuần","category":"other","rule":{"type":"weekly"},"summary":"Đoạn mẫu 14"}]
        """,
        "holidays.json" to """
            {"updatedAt":"2026-11-20","years":[
              {"year":2026,"holidays":[{"name":"Tết Dương lịch","from":"2026-01-01","to":"2026-01-01",
                "isDayOff":true,"source":"Gói mẫu"}]},
              {"year":2027,"holidays":[{"name":"Tết Nguyên Đán","from":"2027-02-05","to":"2027-02-09",
                "isDayOff":true,"source":"Gói mẫu"}]}]}
        """,
        "quotes.json" to """
            [{"id":"q1","text":"Câu mẫu 1","source":"Gói mẫu","kind":"sample"},
             {"id":"q2","text":"Câu mẫu 2","source":"Gói mẫu","kind":"sample"},
             {"id":"q3","text":"Câu mẫu 3","source":"Gói mẫu","kind":"sample"}]
        """,
        "almanac.json" to """
            {"version":2,"goodHoursByDayChi":{"rat":["rat","ox","dragon"],"unicorn":["rat"]},
             "firstDeityDayChiByMonthChi":{"tiger":"rat","unknown":"cat"},
             "deities":[{"name":"Test Deity","isAuspicious":true}],
             "officers":[{"name":"Test Officer","goodFor":["Test"],"avoidFor":[]}],
             "mansionStartDate":"invalid-date",
             "mansions":[{"name":"Test Mansion","isGood":true}],
             "clashingCansByDayCan":{"giap":["mau","canh"],"unknown":["giap"]}}
        """.trimIndent(),
        "anniversary_rules.json" to """
            {"firstYear":1,"finalYear":3,"leapMonthRule":"same_month_regular","missingDay30Rule":"use_day_29",
             "prayerIds":{"first":"p_first","final":"p_final","regular":"p_regular","other":"p_other"}}
        """,
    ).mapValues { (_, json) -> json.trimIndent().encodeToByteArray() }

    fun loader(): ContentPackLoader = ContentPackLoader(bundled = ContentFiles { name -> files[name] })

    fun brokenLoader(): ContentPackLoader = ContentPackLoader(bundled = ContentFiles { null })
}
