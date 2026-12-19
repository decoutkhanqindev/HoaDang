# Luồng 12. Bản 2 (mẫu): đọc to có lặp biến, âm nền khi thiền (F28, F11 bản 2)

| Mục | Nội dung |
|---|---|
| Màn | 12.1–12.6 ([user-flow](../design/user-flow.md) mục 12) |
| Bản | **2**. Đặc tả để chốt bố cục và hợp đồng; không vào đợt code bản 1 |
| Module | `feature:prayer` (12.1–12.5, trên `ReaderScreen` / `PrayerScreen`), `feature:meditation` (12.6) |
| Destination | Không thêm: 12.1, 12.4, 12.5 là trạng thái của màn đọc (luồng 6); 12.2, 12.3, 12.6 là sheet |
| Logic, State / Intent / Effect, test | [`features/F28-doc-to-lap-bien.md`](../features/F28-doc-to-lap-bien.md) |
| Cách làm | tech-design mục 12 (`SpeechManager`, `RepeatController`, khoảng nghỉ trong hàng đợi của bộ đọc, đếm biến khi xong câu cuối, giọng vùng miền đọc sẵn, phát nền của F14) |
| Dùng chung | Khung đọc của luồng 6 (`AppReaderPage`, `AppTopBar`), `AppIconButton`, `AppGlass`, `AppSheet`, `AppSectionLabel`, `AppChip`, `AppTextButton`, `AppTextField`, `AppOptionRow`, `AppValueRow`, `AppSwitchRow`, `AppSlider`, `AppSliderRow`, `AppSeal`, `AppPrimaryButton`, `AppSecondaryButton`; mới ở `core:designsystem` (bản 2, quyết định 9): `AppReadAloudBar`, `AppVoiceSheet`, `AppRepeatSheet`, `AppSoundOptionRow` |
| Dữ liệu mẫu | Kinh A Di Đà, phần 5/7 "Bát Nhã Tâm Kinh"; 7 biến, đang ở biến 3, đoạn 2/4; giọng "Bắc · giọng nữ" 1,0×; nghỉ 5 giây (12.4 còn 3 giây); "Phần chính"; khánh tắt, đếm vào chuỗi hạt bật |

## Màn 12.1 Màn đọc · đọc to

<!-- auto:image 12.1 -->
![12.1 Đọc to · đang đọc](../design/screens/12.01_ReaderReadAloud.png)
<!-- /auto -->

<!-- auto:nav 12.1 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 6.1 Màn đọc, 12.2 Giọng đọc, tốc độ, 12.3 Lặp lại, 12.4 Đọc to · nghỉ giữa biến, 12.5 Đọc to · đủ biến.
- Đi tới:
  - auto "Hết một biến, còn biến sau" → 12.4 Đọc to · nghỉ giữa biến
  - auto "Đủ số biến" → 12.5 Đọc to · đủ biến
  - tap "Quay lại" → 8.3 Trang bài kinh
  - tap "Mục lục" → 6.5 Mục lục
  - tap "Cỡ chữ và nền đọc" → 6.2 Cài đặt đọc
  - tap "Thêm, báo sai chữ" → 6.6 Báo sai chữ
  - tap "Giọng đọc và tốc độ" → 12.2 Giọng đọc, tốc độ
  - tap "Lặp lại, 7 biến" → 12.3 Lặp lại
<!-- /auto -->

<!-- auto:layout 12.1 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.3 Trang bài kinh
    - icon `caret-left` 24 dp
  - "Kinh A Di Đà" · `HeadlineSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **IconButton** `212,32 · 48×48` · nhãn "Mục lục", bo 24, → 6.5 Mục lục
    - icon `list-bullets` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm, báo sai chữ", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "PHẦN 5/7 · KINH A DI ĐÀ" · `LabelMediumSemiBold` · `Text/Muted` · nội dung từ gói (chữ mẫu)
- "Bát Nhã Tâm Kinh" · `HeadlineLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Quán Tự Tại Bồ Tát hành thâm Bát nhã Ba la mật đa thời, chiếu k…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, sắc bất dị không, không bất dị sắc, sắc tức thị khôn…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, thị chư pháp không tướng, bất sanh bất diệt, bất cấu…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Thị cố không trung vô sắc, vô thọ tưởng hành thức, vô nhãn nhĩ …" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- **Glass** `14,640 · 332×127` · bo 24
  - icon `repeat` 18 dp
  - "Biến 3 / 7" · `BodySmallBold` · `Primary/Deep`
  - "· đoạn 2/4" · `LabelLarge` · `Text/Muted`
  - "Bắc · nữ · 1,0×" · `LabelLargeSemiBold` · `Text/Body`
  - **IconButton** `29,698 · 48×48` · nhãn "Giọng đọc và tốc độ", bo 24, → 12.2 Giọng đọc, tốc độ
    - icon `user-sound` 24 dp
  - **IconButton** `77,698 · 48×48` · nhãn "Lùi một đoạn", bo 24
    - icon `skip-back` 24 dp
  - **Button** `126,692 · 60×60` · nhãn "Tạm dừng đọc", bo 30
    - icon `pause` 26 dp
  - **IconButton** `186,698 · 48×48` · nhãn "Tới một đoạn", bo 24
    - icon `skip-forward` 24 dp
  - **Link** "7" `235,698 · 48×48` · nhãn "Lặp lại, 7 biến", → 12.3 Lặp lại
    - icon `repeat` 24 dp
    - "7" · `LabelSmallBold` · `Ink/On primary`
  - **IconButton** `283,698 · 48×48` · nhãn "Hẹn giờ tắt", bo 24
    - icon `timer` 24 dp
<!-- /auto -->

**Ghi chú.** Trạng thái đọc to của `ReaderScreen` (kinh) và `PrayerScreen` (văn khấn), vào bằng nút "Đọc to" trên thanh trên (bản 2 thêm, quyết định 2). Câu đang đọc: nền `Primary/Main` 0,12, vạch trái 3 dp `Primary/Main`, bo 6 (quyết định 3); trang tự cuộn theo (PRD F28, quyết định 4). Thanh nổi `AppReadAloudBar` (kính bo 24):

- Dòng trên: icon `repeat` 18, "Biến 3 / 7", "· đoạn 2/4" (∞: "Biến 12", không có tổng, user-flow mục 12); bên phải giọng và tốc độ đang dùng. Dưới là vạch tiến độ trong biến, cao 3.
- Hàng nút: Giọng (→ 12.2), lùi một đoạn, phát / tạm dừng (nút tròn 60, gradient `Primary/Light` → `Primary/Main`), tới một đoạn, Lặp lại có huy hiệu số biến (→ 12.3; ∞ thì huy hiệu "∞"), Hẹn giờ tắt (quyết định 5).
- Đọc tiếp khi khoá máy dùng phát nền của F14 (PRD F28).
- Trình đọc màn hình: báo số biến khi sang biến mới, không đọc từng câu (user-flow mục 12).
- Chuỗi: "Biến %1$d / %2$d", "Biến %1$d" (∞), "· đoạn %1$d/%2$d"; nhãn giọng ngắn ("Bắc · nữ") lấy theo giọng, tốc độ viết dấu phẩy ("1,0×").

<!-- auto:strings 12.1 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `reader_read_aloud_bien_n_n` | Biến {n} / {n} (có dữ liệu) |
| `reader_read_aloud_doan_n_n` | · đoạn {n}/{n} (có dữ liệu) |
| `reader_read_aloud_bac_nu_n` | Bắc · nữ · {n}× (có dữ liệu) |
<!-- /auto -->

## Màn 12.2 Giọng đọc (`VoiceSheet`)

<!-- auto:image 12.2 -->
![12.2 Giọng đọc, tốc độ](../design/screens/12.02_VoiceSheet.png)
<!-- /auto -->

<!-- auto:nav 12.2 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 12.1 Đọc to · đang đọc, 12.5 Đọc to · đủ biến.
- Đi tới:
  - tap "Xong" → 12.1 Đọc to · đang đọc
<!-- /auto -->

<!-- auto:layout 12.2 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.3 Trang bài kinh
    - icon `caret-left` 24 dp
  - "Kinh A Di Đà" · `HeadlineSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **IconButton** `212,32 · 48×48` · nhãn "Mục lục", bo 24, → 6.5 Mục lục
    - icon `list-bullets` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm, báo sai chữ", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "PHẦN 5/7 · KINH A DI ĐÀ" · `LabelMediumSemiBold` · `Text/Muted` · nội dung từ gói (chữ mẫu)
- "Bát Nhã Tâm Kinh" · `HeadlineLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Quán Tự Tại Bồ Tát hành thâm Bát nhã Ba la mật đa thời, chiếu k…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, sắc bất dị không, không bất dị sắc, sắc tức thị khôn…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, thị chư pháp không tướng, bất sanh bất diệt, bất cấu…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Thị cố không trung vô sắc, vô thọ tưởng hành thức, vô nhãn nhĩ …" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- **Glass** `14,640 · 332×127` · bo 24
  - icon `repeat` 18 dp
  - "Biến 3 / 7" · `BodySmallBold` · `Primary/Deep`
  - "· đoạn 2/4" · `LabelLarge` · `Text/Muted`
  - "Bắc · nữ · 1,0×" · `LabelLargeSemiBold` · `Text/Body`
  - **IconButton** `29,698 · 48×48` · nhãn "Giọng đọc và tốc độ", bo 24, → 12.2 Giọng đọc, tốc độ
    - icon `user-sound` 24 dp
  - **IconButton** `77,698 · 48×48` · nhãn "Lùi một đoạn", bo 24
    - icon `skip-back` 24 dp
  - **Button** `126,692 · 60×60` · nhãn "Tạm dừng đọc", bo 30
    - icon `pause` 26 dp
  - **IconButton** `186,698 · 48×48` · nhãn "Tới một đoạn", bo 24
    - icon `skip-forward` 24 dp
  - **Link** "7" `235,698 · 48×48` · nhãn "Lặp lại, 7 biến", → 12.3 Lặp lại
    - icon `repeat` 24 dp
    - "7" · `LabelSmallBold` · `Ink/On primary`
  - **IconButton** `283,698 · 48×48` · nhãn "Hẹn giờ tắt", bo 24
    - icon `timer` 24 dp
- **Sheet** `0,110 · 360×690` · bo 28
  - "Giọng đọc" · `HeadlineSmall` · `Text/Primary`
  - "Bát Nhã Tâm Kinh" · `BodySmall` · `Text/Muted` · nội dung từ gói (chữ mẫu)
  - **Button/Text** `306,138 · 37×48` · → 12.1 Đọc to · đang đọc
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - "GIỌNG ĐỌC SẴN · KINH, CHÚ" · `LabelMediumBold` · `Gold/Text`
  - **Button** "Bắc · giọng nữ Đã tải · dùng cho kinh, chú" `17,214 · 326×59` · bật
    - "Bắc · giọng nữ" · `BodyLargeBold` · `Primary/Deep`
    - "Đã tải · dùng cho kinh, chú" · `LabelLarge` · `Text/Muted`
    - **Button** `299,221 · 44×44` · nhãn "Nghe thử Bắc · giọng nữ", bo 22
      - icon `play` 18 dp
  - **Button** "Bắc · giọng nam Tải 38 MB" `17,273 · 326×59` · tắt
    - "Bắc · giọng nam" · `BodyLargeSemiBold` · `Text/Primary`
    - "Tải 38 MB" · `LabelLarge` · `Text/Muted`
    - **Button** `299,280 · 44×44` · nhãn "Nghe thử Bắc · giọng nam", bo 22
      - icon `play` 18 dp
  - **Button** "Trung · giọng nữ Tải 36 MB" `17,332 · 326×59` · tắt
    - "Trung · giọng nữ" · `BodyLargeSemiBold` · `Text/Primary`
    - "Tải 36 MB" · `LabelLarge` · `Text/Muted`
    - **Button** `299,339 · 44×44` · nhãn "Nghe thử Trung · giọng nữ", bo 22
      - icon `play` 18 dp
  - **Button** "Nam · giọng nữ Tải 37 MB" `17,391 · 326×58` · tắt
    - "Nam · giọng nữ" · `BodyLargeSemiBold` · `Text/Primary`
    - "Tải 37 MB" · `LabelLarge` · `Text/Muted`
    - **Button** `299,398 · 44×44` · nhãn "Nghe thử Nam · giọng nữ", bo 22
      - icon `play` 18 dp
  - "GIỌNG CỦA MÁY · VĂN KHẤN" · `LabelMediumBold` · `Gold/Text`
  - **Group** `17,487 · 326×85` · bo 20
    - **Row** `34,490 · 292×79` · nhãn "Giọng tiếng Việt của máy"
      - **Medal** `34,514 · 32×32` · bo 50%
        - icon `speaker-high` 17 dp
      - "Giọng tiếng Việt của máy" · `BodyLargeSemiBold` · `Text/Primary`
      - "Dùng cho văn khấn có phần tự điền; chạy không cần mạng" · `BodySmall` · `Text/Muted`
      - icon `caret-right` 20 dp
  - "TỐC ĐỘ" · `LabelMediumBold` · `Gold/Text`
  - **Slider** `17,614 · 328×26` · nhãn "Tốc độ đọc"
  - "0,75×" · `LabelLargeMedium` · `Text/Muted`
  - "1,0×" · `LabelLargeBold` · `Primary/Deep`
  - "1,25×" · `LabelLargeMedium` · `Text/Muted`
  - "1,5×" · `LabelLargeMedium` · `Text/Muted`
<!-- /auto -->

**Ghi chú.** `AppVoiceSheet` (dùng ở 5.8 và 6.1). Dòng phụ dưới tiêu đề là tên bài (từ gói).

- "GIỌNG ĐỌC SẴN · KINH, CHÚ": 4 hàng `AppSoundOptionRow` (quyết định 9): Bắc · giọng nữ, Bắc · giọng nam, Trung · giọng nữ, Nam · giọng nữ; dòng phụ "Đã tải · dùng cho kinh, chú" hoặc "Tải 38 MB"; nút 44 "Nghe thử". Giọng chưa tải: quyết định 6.
- "GIỌNG CỦA MÁY · VĂN KHẤN": `AppValueRow` "Giọng tiếng Việt của máy" · "Dùng cho văn khấn có phần tự điền; chạy không cần mạng". Chỉ chọn trong số giọng tiếng Việt máy đang có; máy không có thì báo rõ và mở cài đặt giọng đọc của máy (PRD F28, quyết định 7).
- "TỐC ĐỘ": `AppSlider` 4 nấc 0,75× / 1,0× / 1,25× / 1,5×; nấc đang chọn `LabelLargeBold` `Primary/Deep`.
- Đổi giọng hay tốc độ khi đang đọc: quyết định 8.
- Chuỗi: "Tải %1$d MB".

<!-- auto:strings 12.2 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `voice_sheet_bien_n_n` | Biến {n} / {n} (có dữ liệu) |
| `voice_sheet_doan_n_n` | · đoạn {n}/{n} (có dữ liệu) |
| `voice_sheet_bac_nu_n` | Bắc · nữ · {n}× (có dữ liệu) |
| `voice_sheet_giong_doc` | Giọng đọc |
| `voice_sheet_xong` | Xong |
| `voice_sheet_giong_doc_san_kinh_chu` | GIỌNG ĐỌC SẴN · KINH, CHÚ |
| `voice_sheet_bac_giong_nu` | Bắc · giọng nữ |
| `voice_sheet_da_tai_dung_cho_kinh_chu` | Đã tải · dùng cho kinh, chú |
| `voice_sheet_bac_giong_nam` | Bắc · giọng nam |
| `voice_sheet_tai_n_mb` | Tải {n} MB (có dữ liệu) |
| `voice_sheet_trung_giong_nu` | Trung · giọng nữ |
| `voice_sheet_nam_giong_nu` | Nam · giọng nữ |
| `voice_sheet_giong_cua_may_van_khan` | GIỌNG CỦA MÁY · VĂN KHẤN |
| `voice_sheet_giong_tieng_viet_cua_may` | Giọng tiếng Việt của máy |
| `voice_sheet_dung_cho_van_khan_co_phan_tu_dien` | Dùng cho văn khấn có phần tự điền; chạy không cần mạng |
| `voice_sheet_toc_do` | TỐC ĐỘ |
<!-- /auto -->

## Màn 12.3 Lặp lại (`RepeatSheet`)

<!-- auto:image 12.3 -->
![12.3 Lặp lại](../design/screens/12.03_RepeatSheet.png)
<!-- /auto -->

<!-- auto:nav 12.3 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 12.1 Đọc to · đang đọc, 12.5 Đọc to · đủ biến.
- Đi tới:
  - tap "Xong" → 12.1 Đọc to · đang đọc
  - tap "1" → 12.1 Đọc to · đang đọc
  - tap "3" → 12.1 Đọc to · đang đọc
  - tap "7" → 12.1 Đọc to · đang đọc
  - tap "21" → 12.1 Đọc to · đang đọc
  - tap "108" → 12.1 Đọc to · đang đọc
  - tap "∞" → 12.1 Đọc to · đang đọc
  - tap "Không" → 12.1 Đọc to · đang đọc
  - tap "2 giây" → 12.1 Đọc to · đang đọc
  - tap "5 giây" → 12.1 Đọc to · đang đọc
  - tap "10 giây" → 12.1 Đọc to · đang đọc
<!-- /auto -->

<!-- auto:layout 12.3 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.3 Trang bài kinh
    - icon `caret-left` 24 dp
  - "Kinh A Di Đà" · `HeadlineSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **IconButton** `212,32 · 48×48` · nhãn "Mục lục", bo 24, → 6.5 Mục lục
    - icon `list-bullets` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm, báo sai chữ", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "PHẦN 5/7 · KINH A DI ĐÀ" · `LabelMediumSemiBold` · `Text/Muted` · nội dung từ gói (chữ mẫu)
- "Bát Nhã Tâm Kinh" · `HeadlineLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Quán Tự Tại Bồ Tát hành thâm Bát nhã Ba la mật đa thời, chiếu k…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, sắc bất dị không, không bất dị sắc, sắc tức thị khôn…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, thị chư pháp không tướng, bất sanh bất diệt, bất cấu…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Thị cố không trung vô sắc, vô thọ tưởng hành thức, vô nhãn nhĩ …" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- **Glass** `14,640 · 332×127` · bo 24
  - icon `repeat` 18 dp
  - "Biến 3 / 7" · `BodySmallBold` · `Primary/Deep`
  - "· đoạn 2/4" · `LabelLarge` · `Text/Muted`
  - "Bắc · nữ · 1,0×" · `LabelLargeSemiBold` · `Text/Body`
  - **IconButton** `29,698 · 48×48` · nhãn "Giọng đọc và tốc độ", bo 24, → 12.2 Giọng đọc, tốc độ
    - icon `user-sound` 24 dp
  - **IconButton** `77,698 · 48×48` · nhãn "Lùi một đoạn", bo 24
    - icon `skip-back` 24 dp
  - **Button** `126,692 · 60×60` · nhãn "Tạm dừng đọc", bo 30
    - icon `pause` 26 dp
  - **IconButton** `186,698 · 48×48` · nhãn "Tới một đoạn", bo 24
    - icon `skip-forward` 24 dp
  - **Link** "7" `235,698 · 48×48` · nhãn "Lặp lại, 7 biến", → 12.3 Lặp lại
    - icon `repeat` 24 dp
    - "7" · `LabelSmallBold` · `Ink/On primary`
  - **IconButton** `283,698 · 48×48` · nhãn "Hẹn giờ tắt", bo 24
    - icon `timer` 24 dp
- **Sheet** `0,60 · 360×740` · bo 28
  - "Lặp lại" · `HeadlineSmall` · `Text/Primary`
  - "· mỗi biến khoảng 3 phút" · `BodySmall` · `Text/Muted`
    - "Bát Nhã Tâm Kinh" · `BodySmall` · `Text/Muted` · nội dung từ gói (chữ mẫu)
  - **Button/Text** `306,98 · 37×48` · → 12.1 Đọc to · đang đọc
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - "SỐ BIẾN" · `LabelMediumBold` · `Gold/Text`
  - **Chip/Off** `17,189 · 38×40` · bo 14, → 12.1 Đọc to · đang đọc
    - "1" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `61,189 · 40×40` · bo 14, → 12.1 Đọc to · đang đọc
    - "3" · `BodyMediumMedium` · `Text/Body`
  - **Chip/On** `107,189 · 39×40` · đang chọn, bo 14, → 12.1 Đọc to · đang đọc
    - "7" · `BodyMediumBold` · `Primary/Deep`
  - **Chip/Off** `152,189 · 46×40` · bo 14, → 12.1 Đọc to · đang đọc
    - "21" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `204,189 · 56×40` · bo 14, → 12.1 Đọc to · đang đọc
    - "108" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `265,189 · 45×40` · bo 14, → 12.1 Đọc to · đang đọc
    - "∞" · `BodyMediumMedium` · `Text/Body`
  - **Button/Text** `17,233 · 62×48`
    - "Số khác…" · `BodySmallBold` · `Primary/Main`
  - "NGHỈ GIỮA CÁC BIẾN" · `LabelMediumBold` · `Gold/Text`
  - **Chip/Off** `17,311 · 76×40` · bo 14, → 12.1 Đọc to · đang đọc
    - "Không" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `99,311 · 71×40` · bo 14, → 12.1 Đọc to · đang đọc
    - "2 giây" · `BodyMediumMedium` · `Text/Body`
  - **Chip/On** `177,311 · 72×40` · đang chọn, bo 14, → 12.1 Đọc to · đang đọc
    - "5 giây" · `BodyMediumBold` · `Primary/Deep`
  - **Chip/Off** `255,311 · 78×40` · bo 14, → 12.1 Đọc to · đang đọc
    - "10 giây" · `BodyMediumMedium` · `Text/Body`
  - "PHẦN LẶP" · `LabelMediumBold` · `Gold/Text`
  - **Button** "Phần chính Khai kinh đọc một lần, lặp phần kinh, Hồi hướng đọc …" `17,383 · 326×85` · bật
    - "Phần chính" · `BodyLargeBold` · `Primary/Deep`
    - "Khai kinh đọc một lần, lặp phần kinh, Hồi hướng đọc một lần ở c…" · `BodySmall` · `Text/Muted`
  - **Button** "Cả bài Lặp từ đầu tới cuối bài" `17,468 · 326×65` · tắt
    - "Cả bài" · `BodyLargeSemiBold` · `Text/Primary`
    - "Lặp từ đầu tới cuối bài" · `BodySmall` · `Text/Muted`
  - **Group** `17,539 · 326×224` · bo 20
    - **Row** `34,542 · 292×56` · nhãn "Khi đủ số biến"
      - **Medal** `34,554 · 32×32` · bo 50%
        - icon `check` 17 dp
      - "Khi đủ số biến" · `BodyLargeSemiBold` · `Text/Primary`
      - "Dừng" · `BodyMediumMedium` · `Text/Muted`
      - icon `caret-right` 20 dp
    - **Row** `34,598 · 292×83`
      - icon `hd-khanh` 32 dp
      - "Tiếng khánh sau mỗi biến" · `BodyLargeSemiBold` · `Text/Primary`
      - "Một tiếng nhỏ báo hết biến" · `BodySmall` · `Text/Muted`
      - **Switch/Off** `274,623 · 52×32` · nhãn "Tiếng khánh sau mỗi biến", tắt, bo 16
    - **Row** `34,681 · 292×79`
      - icon `hd-mala` 32 dp
      - "Đếm vào chuỗi hạt" · `BodyLargeSemiBold` · `Text/Primary`
      - "Mỗi biến là một hạt, cộng vào số hạt hôm nay" · `BodySmall` · `Text/Muted`
      - **Switch/On** `274,705 · 52×32` · nhãn "Đếm vào chuỗi hạt", bật, bo 16
<!-- /auto -->

**Ghi chú.** `AppRepeatSheet` (dùng ở 5.8 và 6.1). Dòng phụ: tên bài · "mỗi biến khoảng 3 phút" (quyết định 10).

- "SỐ BIẾN": `AppChip` 1 / 3 / 7 / 21 / 108 / ∞; `AppTextButton` "Số khác…" mở ô số ngay dưới hàng chip, nhận 1–1 080 (PRD F28, quyết định 11).
- "NGHỈ GIỮA CÁC BIẾN": `AppChip` Không / 2 giây / 5 giây / 10 giây.
- "PHẦN LẶP": hai hàng chọn một có dòng phụ: "Phần chính" · "Khai kinh đọc một lần, lặp phần kinh, Hồi hướng đọc một lần ở cuối"; "Cả bài" · "Lặp từ đầu tới cuối bài". Bài không đánh dấu phần: quyết định 12.
- Nhóm kính:
  - `AppValueRow` "Khi đủ số biến" · "Dừng" / "Đọc bài kế": chạm mở hai lựa chọn ngay dưới hàng, chạm lại thì thu (như flow-04 quyết định 8);
  - `AppSwitchRow` "Tiếng khánh sau mỗi biến" · "Một tiếng nhỏ báo hết biến";
  - `AppSwitchRow` "Đếm vào chuỗi hạt" · "Mỗi biến là một hạt, cộng vào số hạt hôm nay".
- Mặc định: 1 biến, nghỉ 2 giây, "Phần chính" khi bài có đánh dấu, khánh tắt, đếm vào chuỗi hạt tắt (user-flow mục 12). Bản vẽ là trạng thái đã chỉnh: 7 biến, nghỉ 5 giây, đếm vào chuỗi hạt bật.
- Chọn chip, đổi công tắc không đóng sheet; "Xong" đóng (quyết định 13).
- Chuỗi: "%1$s · mỗi biến khoảng %2$d phút", "%1$d giây"; key của "∞" đặt lại cho dễ đọc (`repeat_sheet_infinite`).

<!-- auto:strings 12.3 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `repeat_sheet_bien_n_n` | Biến {n} / {n} (có dữ liệu) |
| `repeat_sheet_doan_n_n` | · đoạn {n}/{n} (có dữ liệu) |
| `repeat_sheet_bac_nu_n` | Bắc · nữ · {n}× (có dữ liệu) |
| `repeat_sheet_lap_lai` | Lặp lại |
| `repeat_sheet_moi_bien_khoang_n_phut` | · mỗi biến khoảng {n} phút (có dữ liệu) |
| `repeat_sheet_xong` | Xong |
| `repeat_sheet_so_bien` | SỐ BIẾN |
| `repeat_sheet_x` | ∞ |
| `repeat_sheet_so_khac` | Số khác… |
| `repeat_sheet_nghi_giua_cac_bien` | NGHỈ GIỮA CÁC BIẾN |
| `repeat_sheet_khong` | Không |
| `repeat_sheet_n_giay` | {n} giây (có dữ liệu) |
| `repeat_sheet_phan_lap` | PHẦN LẶP |
| `repeat_sheet_phan_chinh` | Phần chính |
| `repeat_sheet_khai_kinh_doc_mot_lan_lap_phan_kin` | Khai kinh đọc một lần, lặp phần kinh, Hồi hướng đọc một lần ở cuối |
| `repeat_sheet_ca_bai` | Cả bài |
| `repeat_sheet_lap_tu_dau_toi_cuoi_bai` | Lặp từ đầu tới cuối bài |
| `repeat_sheet_khi_du_so_bien` | Khi đủ số biến |
| `repeat_sheet_dung` | Dừng |
| `repeat_sheet_tieng_khanh_sau_moi_bien` | Tiếng khánh sau mỗi biến |
| `repeat_sheet_mot_tieng_nho_bao_het_bien` | Một tiếng nhỏ báo hết biến |
| `repeat_sheet_dem_vao_chuoi_hat` | Đếm vào chuỗi hạt |
| `repeat_sheet_moi_bien_la_mot_hat_cong_vao_so_ha` | Mỗi biến là một hạt, cộng vào số hạt hôm nay |
<!-- /auto -->

## Màn 12.4 Màn đọc · nghỉ giữa biến

<!-- auto:image 12.4 -->
![12.4 Đọc to · nghỉ giữa biến](../design/screens/12.04_ReaderRepeatGap.png)
<!-- /auto -->

<!-- auto:nav 12.4 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 12.1 Đọc to · đang đọc.
- Đi tới:
  - auto "Hết giờ nghỉ" → 12.1 Đọc to · đang đọc
  - tap "Quay lại" → 8.3 Trang bài kinh
  - tap "Mục lục" → 6.5 Mục lục
  - tap "Cỡ chữ và nền đọc" → 6.2 Cài đặt đọc
  - tap "Thêm, báo sai chữ" → 6.6 Báo sai chữ
  - tap "Đọc ngay" → 12.1 Đọc to · đang đọc
<!-- /auto -->

<!-- auto:layout 12.4 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.3 Trang bài kinh
    - icon `caret-left` 24 dp
  - "Kinh A Di Đà" · `HeadlineSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **IconButton** `212,32 · 48×48` · nhãn "Mục lục", bo 24, → 6.5 Mục lục
    - icon `list-bullets` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm, báo sai chữ", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "PHẦN 5/7 · KINH A DI ĐÀ" · `LabelMediumSemiBold` · `Text/Muted` · nội dung từ gói (chữ mẫu)
- "Bát Nhã Tâm Kinh" · `HeadlineLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Quán Tự Tại Bồ Tát hành thâm Bát nhã Ba la mật đa thời, chiếu k…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, sắc bất dị không, không bất dị sắc, sắc tức thị khôn…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, thị chư pháp không tướng, bất sanh bất diệt, bất cấu…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Thị cố không trung vô sắc, vô thọ tưởng hành thức, vô nhãn nhĩ …" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- **Glass** `14,612 · 332×161` · bo 24
  - "3" · `Number20` · `Primary/Deep`
  - "Nghỉ giữa các biến" · `BodyMediumBold` · `Text/Primary`
  - "Biến 4 / 7 bắt đầu sau 3 giây" · `BodySmall` · `Text/Muted`
  - "+3 hạt" · `LabelLargeSemiBold` · `Text/Body`
  - **Button/Primary** `29,712 · 146×46` · bo 16, → 12.1 Đọc to · đang đọc
    - icon `play` 22 dp
    - "Đọc ngay" · `BodyLargeBold` · `Ink/On primary`
  - **Button/Secondary** `185,712 · 146×46` · bo 16
    - icon `pause` 22 dp
    - "Dừng" · `BodyLargeBold` · `Primary/Deep`
<!-- /auto -->

**Ghi chú.** Thanh nổi đổi sang khối nghỉ (kính bo 24):

- Vòng đếm ngược 44 (nét 4 `Primary/Main` trên nền `Primary/Main` 0,18; số giây còn lại `Number20` `Primary/Deep`), "Nghỉ giữa các biến", "Biến 4 / 7 bắt đầu sau 3 giây".
- Hàng hạt 16 dp cách 6, mỗi biến một hạt: đã xong là hạt vàng, biến sắp đọc viền 2 dp `Primary/Main`, còn lại viền mờ. Bên phải "+3 hạt" khi bật đếm vào chuỗi hạt. Nhiều hơn 10 biến hoặc ∞: quyết định 14.
- `AppPrimaryButton` "Đọc ngay" (icon `play`, cao 46): bỏ phần nghỉ còn lại. `AppSecondaryButton` "Dừng" (icon `pause`, cao 46): tạm dừng, giữ số biến, thanh về trạng thái 12.1 đang dừng.
- Khoảng nghỉ nằm trong hàng đợi của bộ đọc, hoặc của trình phát F14 với audio đọc sẵn (tech-design mục 12); vòng đếm ngược chỉ vẽ theo đồng hồ; lệch ≤ 0,5 giây (PRD F28).
- Tiếng khánh (khi bật) kêu ở đầu khoảng nghỉ; nghỉ "Không": quyết định 15.
- Chuỗi: "Biến %1$d / %2$d bắt đầu sau %3$d giây", "+%1$d hạt".

<!-- auto:strings 12.4 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `reader_repeat_gap_nghi_giua_cac_bien` | Nghỉ giữa các biến |
| `reader_repeat_gap_bien_n_n_bat_dau_sau_n_giay` | Biến {n} / {n} bắt đầu sau {n} giây (có dữ liệu) |
| `reader_repeat_gap_n_hat` | +{n} hạt (có dữ liệu) |
| `reader_repeat_gap_doc_ngay` | Đọc ngay |
| `reader_repeat_gap_dung` | Dừng |
<!-- /auto -->

## Màn 12.5 Màn đọc · đủ biến

<!-- auto:image 12.5 -->
![12.5 Đọc to · đủ biến](../design/screens/12.05_ReadAloudDone.png)
<!-- /auto -->

<!-- auto:nav 12.5 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 12.1 Đọc to · đang đọc.
- Đi tới:
  - tap "Quay lại" → 8.3 Trang bài kinh
  - tap "Mục lục" → 6.5 Mục lục
  - tap "Cỡ chữ và nền đọc" → 6.2 Cài đặt đọc
  - tap "Thêm, báo sai chữ" → 6.6 Báo sai chữ
  - tap "Giọng đọc và tốc độ" → 12.2 Giọng đọc, tốc độ
  - tap "Lặp lại, 7 biến" → 12.3 Lặp lại
  - tap "Đọc lại" → 12.1 Đọc to · đang đọc
  - tap "Xong" → 6.1 Màn đọc
<!-- /auto -->

<!-- auto:layout 12.5 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.3 Trang bài kinh
    - icon `caret-left` 24 dp
  - "Kinh A Di Đà" · `HeadlineSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **IconButton** `212,32 · 48×48` · nhãn "Mục lục", bo 24, → 6.5 Mục lục
    - icon `list-bullets` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm, báo sai chữ", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "PHẦN 5/7 · KINH A DI ĐÀ" · `LabelMediumSemiBold` · `Text/Muted` · nội dung từ gói (chữ mẫu)
- "Bát Nhã Tâm Kinh" · `HeadlineLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Quán Tự Tại Bồ Tát hành thâm Bát nhã Ba la mật đa thời, chiếu k…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, sắc bất dị không, không bất dị sắc, sắc tức thị khôn…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, thị chư pháp không tướng, bất sanh bất diệt, bất cấu…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Thị cố không trung vô sắc, vô thọ tưởng hành thức, vô nhãn nhĩ …" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- **Glass** `14,640 · 332×127` · bo 24
  - icon `repeat` 18 dp
  - "Biến 7 / 7" · `BodySmallBold` · `Primary/Deep`
  - "· đã xong" · `LabelLarge` · `Text/Muted`
  - "Bắc · nữ · 1,0×" · `LabelLargeSemiBold` · `Text/Body`
  - **IconButton** `29,698 · 48×48` · nhãn "Giọng đọc và tốc độ", bo 24, → 12.2 Giọng đọc, tốc độ
    - icon `user-sound` 24 dp
  - **IconButton** `77,698 · 48×48` · nhãn "Lùi một đoạn", bo 24
    - icon `skip-back` 24 dp
  - **Button** `126,692 · 60×60` · nhãn "Đọc", bo 30
    - icon `play` 26 dp
  - **IconButton** `186,698 · 48×48` · nhãn "Tới một đoạn", bo 24
    - icon `skip-forward` 24 dp
  - **Link** "7" `235,698 · 48×48` · nhãn "Lặp lại, 7 biến", → 12.3 Lặp lại
    - icon `repeat` 24 dp
    - "7" · `LabelSmallBold` · `Ink/On primary`
  - **IconButton** `283,698 · 48×48` · nhãn "Hẹn giờ tắt", bo 24
    - icon `timer` 24 dp
- **Glass** `16,452 · 328×152` · bo 22
  - **Seal** `31,477 · 44×44` · bo 12
    - icon `check` 20 dp
  - "Đã đủ 7 biến" · `TitleLarge` · `Text/Primary`
  - "· 21 phút" · `BodySmall` · `Text/Muted`
    - "Bát Nhã Tâm Kinh" · `BodySmall` · `Text/Muted` · nội dung từ gói (chữ mẫu)
  - "Đã cộng 7 hạt vào chuỗi hạt hôm nay" · `BodySmallSemiBold` · `Text/Body`
  - **Button/Secondary** `31,543 · 144×46` · bo 16, → 12.1 Đọc to · đang đọc
    - icon `arrow-counter-clockwise` 22 dp
    - "Đọc lại" · `BodyLargeBold` · `Primary/Deep`
  - **Button/Primary** `185,543 · 144×46` · bo 16, → 6.1 Màn đọc
    - "Xong" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

**Ghi chú.**

- Thẻ kính (bo 22) nổi trên trang: `AppSeal` 44 dấu tích, "Đã đủ 7 biến" (`TitleLarge`), tên bài · "21 phút" (thời gian đọc, không tính lúc tạm dừng), "Đã cộng 7 hạt vào chuỗi hạt hôm nay" (chỉ khi bật đếm vào chuỗi hạt).
- `AppSecondaryButton` "Đọc lại" (icon `arrow-counter-clockwise`) và `AppPrimaryButton` "Xong", cao 46. "Đọc lại": quyết định 16. "Xong": tắt đọc to, ở lại 6.1 (user-flow mục 12).
- Thanh nổi: "Biến 7 / 7 · đã xong", vạch tiến độ đầy, nút tròn về "Đọc"; trang không tô câu nào.
- "Khi đủ số biến" là "Đọc bài kế": không hiện thẻ, đọc tiếp bài kế (quyết định 17).
- Chuỗi: "Đã đủ %1$d biến", "%1$s · %2$d phút", "Đã cộng %1$d hạt vào chuỗi hạt hôm nay".

<!-- auto:strings 12.5 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `read_aloud_done_bien_n_n` | Biến {n} / {n} (có dữ liệu) |
| `read_aloud_done_da_xong` | · đã xong |
| `read_aloud_done_bac_nu_n` | Bắc · nữ · {n}× (có dữ liệu) |
| `read_aloud_done_da_du_n_bien` | Đã đủ {n} biến (có dữ liệu) |
| `read_aloud_done_n_phut` | · {n} phút (có dữ liệu) |
| `read_aloud_done_da_cong_n_hat_vao_chuoi_hat_hom_na` | Đã cộng {n} hạt vào chuỗi hạt hôm nay (có dữ liệu) |
| `read_aloud_done_doc_lai` | Đọc lại |
| `read_aloud_done_xong` | Xong |
<!-- /auto -->

## Màn 12.6 Âm nền khi thiền (`MeditationSoundSheet`)

<!-- auto:image 12.6 -->
![12.6 Âm nền khi thiền](../design/screens/12.06_MeditationSoundSheet.png)
<!-- /auto -->

<!-- auto:nav 12.6 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 9.1 Thiền · chuẩn bị.
- Đi tới:
  - tap "Xong" → 9.1 Thiền · chuẩn bị
- Bước của hệ điều hành: Chọn tệp trên máy: bộ chọn tệp (Android ACTION_OPEN_DOCUMENT, iOS UIDocumentPickerViewController).
<!-- /auto -->

<!-- auto:layout 12.6 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Thiền" · `HeadlineSmall` · `Text/Primary`
- **Glass** `16,92 · 328×216` · bo 22
  - "THỜI LƯỢNG" · `LabelMediumBold` · `Gold/Text`
  - **Link** "20 phút" `33,139 · 190×90` · → 9.2 Thời lượng
    - "20" · `Number92` · `Primary/Deep`
    - "phút" · `BodyXLargeBold` · `Text/Muted`
    - icon `caret-down` 18 dp
  - **Chip/Off** `33,253 · 52×38` · bo 14
    - "10" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `91,253 · 52×38` · bo 14
    - "15" · `BodyMediumMedium` · `Text/Body`
  - **Chip/On** `149,253 · 52×38` · đang chọn, bo 14
    - "20" · `BodyMediumBold` · `Primary/Deep`
  - **Chip/Off** `207,253 · 52×38` · bo 14
    - "30" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `265,253 · 52×38` · bo 14
    - "45" · `BodyMediumMedium` · `Text/Body`
- **Group** `16,332 · 328×265` · bo 20
  - **Row** `33,335 · 294×63` · nhãn "Chuông bắt đầu", → 9.3 Tiếng chuông
    - **Medal** `33,350 · 32×32` · bo 50%
      - icon `bell` 17 dp
    - "Chuông bắt đầu" · `BodyLargeSemiBold` · `Text/Primary`
    - "Chuông gia đình" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,398 · 294×61`
    - **Medal** `33,412 · 32×32` · bo 50%
      - icon `repeat` 17 dp
    - "Chuông giữa buổi" · `BodyLargeSemiBold` · `Text/Primary`
    - "Mỗi 5 phút" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,412 · 52×32` · nhãn "Chuông giữa buổi", bật, bo 16
  - **Row** `33,459 · 294×56` · nhãn "Chuông kết thúc", → 9.3 Tiếng chuông
    - **Medal** `33,471 · 32×32` · bo 50%
      - icon `bell-ringing` 17 dp
    - "Chuông kết thúc" · `BodyLargeSemiBold` · `Text/Primary`
    - "Khánh" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,515 · 294×79`
    - **Medal** `33,539 · 32×32` · bo 50%
      - icon `hourglass-medium` 17 dp
    - "Chuẩn bị 10 giây" · `BodyLargeSemiBold` · `Text/Primary`
    - "Đếm ngược trước khi bắt đầu" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,539 · 52×32` · nhãn "Chuẩn bị 10 giây", bật, bo 16
- **Button/Primary** `16,690 · 328×54` · bo 16, → 9.4 Đếm ngược 10 giây
  - icon `play` 22 dp
  - "Bắt đầu" · `BodyLargeBold` · `Ink/On primary`
- **Sheet** `0,40 · 360×760` · bo 28
  - "Âm nền khi thiền" · `HeadlineSmall` · `Text/Primary`
  - "Phát nhỏ dưới tiếng chuông" · `BodySmall` · `Text/Muted`
  - **Button/Text** `306,68 · 37×48` · → 9.1 Thiền · chuẩn bị
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - **Button** "Im lặng Chỉ có chuông" `17,120 · 326×57` · tắt
    - icon `speaker-slash` 22 dp
    - "Im lặng" · `BodyLargeSemiBold` · `Text/Primary`
    - "Chỉ có chuông" · `LabelLarge` · `Text/Muted`
  - **Button** "Mưa nhẹ" `17,177 · 326×57` · bật
    - icon `cloud-rain` 22 dp
    - "Mưa nhẹ" · `BodyLargeBold` · `Primary/Deep`
    - **Button** `299,183 · 44×44` · nhãn "Nghe thử Mưa nhẹ", bo 22
      - icon `play` 18 dp
  - **Button** "Suối chảy" `17,234 · 326×57` · tắt
    - icon `waves` 22 dp
    - "Suối chảy" · `BodyLargeSemiBold` · `Text/Primary`
    - **Button** `299,240 · 44×44` · nhãn "Nghe thử Suối chảy", bo 22
      - icon `play` 18 dp
  - **Button** "Gió và chuông gió" `17,291 · 326×57` · tắt
    - icon `wind` 22 dp
    - "Gió và chuông gió" · `BodyLargeSemiBold` · `Text/Primary`
    - **Button** `299,297 · 44×44` · nhãn "Nghe thử Gió và chuông gió", bo 22
      - icon `play` 18 dp
  - **Button** "Tiếng chùa xa" `17,348 · 326×56` · tắt
    - icon `hd-bell` 22 dp
    - "Tiếng chùa xa" · `BodyLargeSemiBold` · `Text/Primary`
    - **Button** `299,354 · 44×44` · nhãn "Nghe thử Tiếng chùa xa", bo 22
      - icon `play` 18 dp
  - **Group** `17,414 · 326×85` · bo 20
    - **Row** `34,417 · 292×79` · nhãn "Chọn tệp trên máy"
      - **Medal** `34,441 · 32×32` · bo 50%
        - icon `folder-open` 17 dp
      - "Chọn tệp trên máy" · `BodyLargeSemiBold` · `Text/Primary`
      - "MP3, M4A, WAV; chỉ phát trong app, không gửi đi đâu" · `BodySmall` · `Text/Muted`
      - icon `caret-right` 20 dp
  - **VolumeRow** `17,505 · 326×71`
    - "Âm lượng âm nền" · `BodyMediumSemiBold` · `Text/Primary`
    - icon `speaker-low` 22 dp
    - **Slider** `49,540 · 228×26` · nhãn "Âm lượng âm nền"
    - icon `speaker-high` 22 dp
  - **Group** `17,576 · 326×85` · bo 20
    - **Row** `34,579 · 292×79`
      - **Medal** `34,603 · 32×32` · bo 50%
        - icon `speaker-low` 17 dp
      - "Nhỏ dần khi hết giờ" · `BodyLargeSemiBold` · `Text/Primary`
      - "Âm nền tắt dần trong 10 giây cuối" · `BodySmall` · `Text/Muted`
      - **Switch/On** `274,603 · 52×32` · nhãn "Nhỏ dần khi hết giờ", bật, bo 16
<!-- /auto -->

**Ghi chú.** Mở từ hàng "Âm nền" của 9.1 (bản 2 thêm, quyết định 18); sheet riêng của `feature:meditation`.

- Đầu sheet: "Âm nền khi thiền", dòng phụ "Phát nhỏ dưới tiếng chuông", "Xong".
- Hàng chọn một `AppSoundOptionRow` có icon đầu 22: Im lặng · "Chỉ có chuông" (không có nút nghe thử), Mưa nhẹ, Suối chảy, Gió và chuông gió, Tiếng chùa xa (nút 44 "Nghe thử").
- `AppValueRow` "Chọn tệp trên máy" · "MP3, M4A, WAV; chỉ phát trong app, không gửi đi đâu" → bộ chọn tệp của hệ thống, không cần quyền đọc bộ nhớ; app giữ quyền đọc tệp đã chọn, không chép tệp (tech-design mục 12). Sau khi chọn: quyết định 19.
- `AppSliderRow` "Âm lượng âm nền"; `AppSwitchRow` "Nhỏ dần khi hết giờ" · "Âm nền tắt dần trong 10 giây cuối".
- Âm nền phát bằng trình phát của F14 (phát nền khi khoá máy), nhỏ dưới tiếng chuông. Nguồn âm nền đóng gói theo PRD mục 9.5 (tech-design mục 12).
- Chuỗi: "Âm nền tắt dần trong %1$d giây cuối".

<!-- auto:strings 12.6 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `meditation_sound_sheet_thien` | Thiền |
| `meditation_sound_sheet_thoi_luong` | THỜI LƯỢNG |
| `meditation_sound_sheet_phut` | phút |
| `meditation_sound_sheet_chuong_bat_dau` | Chuông bắt đầu |
| `meditation_sound_sheet_chuong_gia_dinh` | Chuông gia đình |
| `meditation_sound_sheet_chuong_giua_buoi` | Chuông giữa buổi |
| `meditation_sound_sheet_moi_n_phut` | Mỗi {n} phút (có dữ liệu) |
| `meditation_sound_sheet_chuong_ket_thuc` | Chuông kết thúc |
| `meditation_sound_sheet_khanh` | Khánh |
| `meditation_sound_sheet_chuan_bi_n_giay` | Chuẩn bị {n} giây (có dữ liệu) |
| `meditation_sound_sheet_dem_nguoc_truoc_khi_bat_dau` | Đếm ngược trước khi bắt đầu |
| `meditation_sound_sheet_bat_dau` | Bắt đầu |
| `meditation_sound_sheet_am_nen_khi_thien` | Âm nền khi thiền |
| `meditation_sound_sheet_phat_nho_duoi_tieng_chuong` | Phát nhỏ dưới tiếng chuông |
| `meditation_sound_sheet_xong` | Xong |
| `meditation_sound_sheet_im_lang` | Im lặng |
| `meditation_sound_sheet_chi_co_chuong` | Chỉ có chuông |
| `meditation_sound_sheet_mua_nhe` | Mưa nhẹ |
| `meditation_sound_sheet_suoi_chay` | Suối chảy |
| `meditation_sound_sheet_gio_va_chuong_gio` | Gió và chuông gió |
| `meditation_sound_sheet_tieng_chua_xa` | Tiếng chùa xa |
| `meditation_sound_sheet_chon_tep_tren_may` | Chọn tệp trên máy |
| `meditation_sound_sheet_mp3_m4a_wav_chi_phat_trong_app_kho` | MP3, M4A, WAV; chỉ phát trong app, không gửi đi đâu |
| `meditation_sound_sheet_am_luong_am_nen` | Âm lượng âm nền |
| `meditation_sound_sheet_nho_dan_khi_het_gio` | Nhỏ dần khi hết giờ |
| `meditation_sound_sheet_am_nen_tat_dan_trong_n_giay_cuoi` | Âm nền tắt dần trong {n} giây cuối (có dữ liệu) |
<!-- /auto -->

## Quyết định của luồng

| # | Chỗ lệch / thiếu | Quyết định | Lý do |
|---|---|---|---|
| 1 | Luồng 12 là bản 2 | Đặc tả bố cục, hợp đồng, ca test; không vào đợt code bản 1 | PRD F28 xếp bản 2 (P1) |
| 2 | Nút "Đọc to" chưa vẽ trên 6.1 / 5.8 | `AppIconButton` icon `speaker-high` trên thanh trên, trước "Mục lục"; đang đọc to thì icon `Primary/Main`, chạm lại thì tắt đọc to. Thanh trên còn khoảng 100 dp cho tên bài (cắt "…"). Vẽ khi làm bản 2 | user-flow mục 12 đặt nút trên thanh trên; tên đầy đủ có ở đầu trang |
| 3 | Bản vẽ tô cả đoạn | Đơn vị tô là câu: nền tô đúng khoảng chữ của câu, vạch trái đặt ở đoạn chứa câu; đoạn một câu thì trông như bản vẽ | PRD F28 và user-flow nói "câu đang đọc"; đoạn mẫu mỗi đoạn một câu |
| 4 | Tự cuộn chưa tả | Câu đang đọc ra khỏi vùng nhìn phía trên thanh nổi thì cuộn mượt đưa câu lên gần đầu vùng nhìn; đang kéo tay thì không tự cuộn, thả tay thì theo lại từ câu kế | PRD "màn tự cuộn theo"; không giành cuộn với người dùng |
| 5 | Hẹn giờ tắt chưa vẽ | `AppSheet` "Hẹn giờ tắt" với `AppOptionRow`: Không hẹn, 15, 30, 45, 60 phút; đang hẹn thì icon `Primary/Main`; hết giờ giữa biến thì đọc hết biến rồi dừng | PRD mục 7.4 (P1); tech-design mục 12 |
| 6 | Giọng chưa tải | Chạm hàng thì tải, dòng phụ "Đang tải 45%", xong thì chọn giọng đó; mất mạng: toast, giữ giọng cũ | PRD "tải một lần rồi nghe offline" |
| 7 | Hàng "Giọng tiếng Việt của máy" chưa tả | Chạm mở danh sách giọng tiếng Việt máy đang có ngay dưới hàng (`AppOptionRow`; giọng cần mạng ghi "Cần mạng", Android đọc `Voice.isNetworkConnectionRequired()`); không có giọng nào: dòng báo + nút "Mở cài đặt giọng đọc" | PRD F28; tech-design mục 12. Cách mở cài đặt trên từng nền tảng: câu hỏi mở của F28 |
| 8 | Đổi giọng, tốc độ khi đang đọc | Áp từ câu kế, không đọc lại câu đang dở | Không đứt tiếng giữa câu, không đếm sai biến |
| 9 | Component mới | `AppReadAloudBar`, `AppVoiceSheet`, `AppRepeatSheet` vào `core:designsystem` (dùng ở 5.8 và 6.1, như `AppReaderSettingsSheet`). Hàng chọn một có nút nghe thử (9.3, 12.2, 12.6) tách khỏi `AppSoundPickerSheet` thành `AppSoundOptionRow(title, subtitle, isSelected, onClick, onPreview, leadingIcon)`; `onPreview = null` thì không có nút. `AppOptionRow` thêm `subtitle` cho "Phần chính" / "Cả bài" | Rule component dùng ở ≥ 2 màn (README quyết định 9); 12.2, 12.6 đặt hàng trong sheet có mục khác |
| 10 | "mỗi biến khoảng 3 phút" | Audio đọc sẵn: tính từ độ dài tệp của phần lặp; giọng máy: bỏ phần này | Không hiện số ước sai |
| 11 | "Số khác…" | Ô số (`AppTextField`, bàn phím số) dưới hàng chip, 1–1 080, ngoài khoảng thì báo lỗi dưới ô; chọn xong nút chữ thành "Số khác: 49", không chip nào được chọn | PRD F28 "tuỳ chỉnh tới 1 080" |
| 12 | Bài không đánh dấu phần | Ẩn "Phần chính", chỉ còn "Cả bài" (chọn sẵn) | user-flow mục 12; tech-design mục 12 (bài không đánh dấu thì lặp cả bài) |
| 13 | Bản vẽ nối chip về 12.1 | Chip, công tắc áp ngay, không đóng sheet; "Xong" đóng. Thay đổi áp từ biến kế; giảm số biến xuống dưới biến đang đọc thì dừng sau biến này | Sheet có 6 mục chỉnh; liên kết chip trên canvas chỉ để bấm thử |
| 14 | Hàng hạt khi nhiều biến | Hơn 10 biến hoặc ∞: bỏ hàng hạt, giữ "+N hạt" | Khối 332 dp chỉ vừa khoảng 10 hạt 16 dp bên cạnh "+N hạt" |
| 15 | Nghỉ "Không" | Không hiện 12.4; khánh (khi bật) kêu xong rồi mới đọc biến kế | Tiếng khánh không chồng lên câu đầu biến |
| 16 | "Đọc lại" | Đọc lại từ đầu bài (phần đầu, đủ số biến, phần cuối), cùng cấu hình; bộ đếm về biến 1 | Lặp lại đúng lượt vừa xong |
| 17 | "Đọc bài kế" | Bài kế trong cùng danh mục, theo thứ tự danh mục hiện trong app; bài cuối thì dừng và hiện thẻ 12.5 | PRD "đọc bài kế trong danh sách"; không phải mang danh sách theo destination |
| 18 | Hàng "Âm nền" trên 9.1 chưa vẽ (9.1 là màn bản 1) | `AppValueRow` "Âm nền" · tên âm nền đang chọn (mặc định "Im lặng"), sau hàng "Chuông kết thúc"; vẽ khi làm bản 2 | user-flow mục 12: âm nền vào từ 9.1 |
| 19 | Tệp âm nền đã chọn | Thêm một hàng chọn một mang tên tệp (đang chọn) ngay trên "Chọn tệp trên máy"; chọn tệp khác thì thay; tệp không còn đọc được thì về "Im lặng" + toast | tech-design mục 12: app giữ quyền đọc tệp, không chép tệp |
| 20 | Khối tự sinh ghi 12.1, 12.4, 12.5 là "màn (destination)" | Là trạng thái của `ReaderScreen` / `PrayerScreen`, không thêm destination | flow.json tách thành màn để xem từng trạng thái |
| 21 | Mẫu 12.3 chọn "2 giây" nhưng 12.4 còn 3 giây | Sửa bản vẽ 12.3 chọn "5 giây" (vòng 12.4 còn 60%, tức 3 trên 5 giây), 28/11/2026 | Hai màn mẫu phải khớp nhau |
| 22 | Bắt đầu đọc từ đâu | Từ câu đầu khung nhìn; biến 1 tính từ đó tới hết phần lặp. Có phiên dở của bài này thì tiếp đúng biến, đúng câu | Người đang đọc giữa bài nghe tiếp chỗ đang xem; tech-design mục 12 lưu phiên dở |
| 23 | "Đọc bài kế" và back stack | Thay bài ở đỉnh back stack, không chồng thêm destination | Back về đúng chỗ người dùng mở bài đầu tiên |
