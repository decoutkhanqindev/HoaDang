# Luồng 8. Tủ kinh (F10)

| Mục | Nội dung |
|---|---|
| Màn | 8.1–8.4 ([user-flow](../design/user-flow.md) mục 8) |
| Module | `feature:sutra` (đọc bài ở `ReaderScreen` của `feature:prayer`, luồng 6) |
| Destination | `SutrasDestination`, `SutraListDestination(categoryId)`, `SutraDestination(sutraId)`, `SutraSearchDestination`; đọc: `ReaderDestination("sutra", sutraId)` |
| Logic, State / Intent / Effect, test | [`features/F10-tu-kinh.md`](../features/F10-tu-kinh.md) |
| Dùng chung | `AppTopBar`, `AppIconButton`, `AppSearchField`, `AppSectionLabel`, `AppValueRow`, `AppChip`, `AppGlass`, `AppPrimaryButton`, `AppEmptyState`, `AppToastHost` |
| Dữ liệu | `GetSutraCategoriesUseCase`, `GetSutrasByCategoryUseCase`, `GetSutraUseCase`, `SearchSutrasUseCase`, `ObserveSutraFavoritesUseCase`, `ObserveInProgressUseCase`, `ToggleFavoriteUseCase`; `ShareManager` |
| Dữ liệu mẫu | Danh mục "Kinh nhật tụng" (9 bài) và "Chú" (5 bài); yêu thích Bát Nhã Tâm Kinh, Chú Đại Bi, Kinh A Di Đà; đọc dở Kinh A Di Đà phần 5/7 |
| Nội dung | Tên bài, giới thiệu, các phần, người dịch, người duyệt lấy từ gói nội dung đã duyệt (`CLAUDE.md`); chữ trong bản vẽ là mẫu |

## Màn 8.1 Tủ kinh (`SutrasScreen`)

<!-- auto:image 8.1 -->
![8.1 Tủ kinh](../design/screens/08.01_Sutras.png)
<!-- /auto -->

<!-- auto:nav 8.1 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 7.1 Tu tập, 8.2 Danh sách kinh, 8.4 Tìm kinh, 11.4 Thông báo mẫu.
- Đi tới:
  - tap "Quay lại" → 7.1 Tu tập
  - tap "Tìm kinh, chú" → 8.4 Tìm kinh
  - tap "Kinh A Di Đà" → 6.7 Màn đọc · tiếp tục
  - tap "Bát Nhã Tâm Kinh" → 8.3 Trang bài kinh
  - tap "Chú Đại Bi" → 8.3 Trang bài kinh
  - tap "Kinh A Di Đà" → 8.3 Trang bài kinh
  - tap "Kinh nhật tụng" → 8.2 Danh sách kinh
  - tap "Chú" → 8.2 Danh sách kinh
<!-- /auto -->

**Mục đích.** Tìm, mở nhanh bài đọc dở, bài yêu thích, hoặc theo danh mục (F10).

<!-- auto:layout 8.1 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Tủ kinh" · `HeadlineSmall` · `Text/Primary`
- **Search** `16,92 · 328×52` · nhãn "Tìm kinh, chú", bo 26, → 8.4 Tìm kinh
  - icon `magnifying-glass` 22 dp
  - "Tìm kinh, chú" · `BodyLarge` · `Text/Muted`
- "Đang đọc dở" · `TitleLarge` · `Text/Primary`
- **Group** `16,197 · 328×66` · bo 20
  - **Row** `33,200 · 294×60` · nhãn "Kinh A Di Đà", → 6.7 Màn đọc · tiếp tục
    - **Medal** `33,214 · 32×32` · bo 50%
      - icon `bookmark-simple` 17 dp
    - "Kinh A Di Đà" · `BodyLargeSemiBold` · `Text/Primary`
    - "Đang đọc phần 5/7" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
- "Yêu thích" · `TitleLarge` · `Text/Primary`
- **Chip/Off** `16,316 · 155×40` · bo 14, → 8.3 Trang bài kinh
  - "Bát Nhã Tâm Kinh" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `179,316 · 103×40` · bo 14, → 8.3 Trang bài kinh
  - "Chú Đại Bi" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `16,364 · 118×40` · bo 14, → 8.3 Trang bài kinh
  - "Kinh A Di Đà" · `BodyMediumMedium` · `Text/Body`
- "Danh mục" · `TitleLarge` · `Text/Primary`
- **Link** "Kinh nhật tụng 9 bài · tụng hằng ngày" `16,457 · 160×133` · nhãn "Kinh nhật tụng", bo 18, → 8.2 Danh sách kinh
  - icon `hd-sutra` 28 dp
  - "Kinh nhật tụng" · `TitleLarge` · `Text/Primary`
  - "9 bài · tụng hằng ngày" · `LabelLarge` · `Text/Muted`
- **Link** "Chú 5 bài · Đại Bi, Dược Sư…" `186,457 · 158×133` · nhãn "Chú", bo 18, → 8.2 Danh sách kinh
  - icon `hd-scroll` 28 dp
  - "Chú" · `TitleLarge` · `Text/Primary`
  - "5 bài · Đại Bi, Dược Sư…" · `LabelLarge` · `Text/Muted`
- "Toàn bộ kinh, chú đọc được khi không có mạng." · `BodySmall` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục**

- Màn đẩy (từ 7.1 hoặc nút "Tụng kinh" của thông báo), cuộn dọc; thanh trên ‹ + "Tủ kinh".
- `AppSearchField` "Tìm kinh, chú" chỉ để bấm → 8.4.
- "Đang đọc dở": nhóm một hàng (icon `bookmark-simple`, tên bài, "Đang đọc phần 5/7") → 6.7. Không có thì ẩn mục.
- "Yêu thích": các `AppChip` cao 40 xuống dòng, mỗi chip một bài → 8.3. Không có thì ẩn mục.
- "Danh mục": hai thẻ kính bo 18 cạnh nhau (icon `hd-sutra` / `hd-scroll` 28, tên Archivo 18 một dòng, "9 bài · tụng hằng ngày") → 8.2.
- Câu cuối `Text/Muted`: "Toàn bộ kinh, chú đọc được khi không có mạng."

| Tương tác | Việc làm |
|---|---|
| Ô tìm | `SutraSearchDestination` |
| Hàng đọc dở | `ReaderDestination("sutra", id)` (6.7) |
| Chip yêu thích | `SutraDestination(id)` |
| Thẻ danh mục | `SutraListDestination(categoryId)` |

<!-- auto:actions 8.1 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 7.1 Tu tập |
| Tìm kinh, chú | Search | 328×52 | → 8.4 Tìm kinh |
| Kinh A Di Đà | Row | 294×60 | → 6.7 Màn đọc · tiếp tục |
| Bát Nhã Tâm Kinh | Chip/Off | 155×40 (mở rộng vùng chạm lên 48) | → 8.3 Trang bài kinh |
| Chú Đại Bi | Chip/Off | 103×40 (mở rộng vùng chạm lên 48) | → 8.3 Trang bài kinh |
| Kinh A Di Đà | Chip/Off | 118×40 (mở rộng vùng chạm lên 48) | → 8.3 Trang bài kinh |
| Kinh nhật tụng | Link | 160×133 | → 8.2 Danh sách kinh |
| Chú | Link | 158×133 | → 8.2 Danh sách kinh |
<!-- /auto -->

<!-- auto:strings 8.1 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `sutras_tu_kinh` | Tủ kinh |
| `sutras_tim_kinh_chu` | Tìm kinh, chú |
| `sutras_dang_doc_do` | Đang đọc dở |
| `sutras_kinh_a_di_da` | Kinh A Di Đà |
| `sutras_dang_doc_phan_n_n` | Đang đọc phần {n}/{n} (có dữ liệu) |
| `sutras_yeu_thich` | Yêu thích |
| `sutras_bat_nha_tam_kinh` | Bát Nhã Tâm Kinh |
| `sutras_chu_dai_bi` | Chú Đại Bi |
| `sutras_danh_muc` | Danh mục |
| `sutras_kinh_nhat_tung` | Kinh nhật tụng |
| `sutras_n_bai_tung_hang_ngay` | {n} bài · tụng hằng ngày (có dữ liệu) |
| `sutras_chu` | Chú |
| `sutras_n_bai_dai_bi_duoc_su` | {n} bài · Đại Bi, Dược Sư… (có dữ liệu) |
| `sutras_toan_bo_kinh_chu_doc_duoc_khi_khon` | Toàn bộ kinh, chú đọc được khi không có mạng. |
<!-- /auto -->

<!-- auto:a11y 8.1 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Tìm kinh, chú (nút); Kinh A Di Đà (nút); Bát Nhã Tâm Kinh (nút); Chú Đại Bi (nút); Kinh A Di Đà (nút); Kinh nhật tụng (nút); Chú (nút).
- "Bát Nhã Tâm Kinh" 155×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Chú Đại Bi" 103×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Kinh A Di Đà" 118×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 8.2 Danh sách bài (`SutraListScreen`)

<!-- auto:image 8.2 -->
![8.2 Danh sách kinh](../design/screens/08.02_SutraList.png)
<!-- /auto -->

<!-- auto:nav 8.2 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 8.1 Tủ kinh, 8.3 Trang bài kinh.
- Đi tới:
  - tap "Quay lại" → 8.1 Tủ kinh
  - tap "Kinh A Di Đà" → 8.3 Trang bài kinh
  - tap "Kinh Phổ Môn" → 8.3 Trang bài kinh
  - tap "Kinh Dược Sư" → 8.3 Trang bài kinh
  - tap "Kinh Địa Tạng" → 8.3 Trang bài kinh
  - tap "Kinh Vu Lan Báo Hiếu" → 8.3 Trang bài kinh
  - tap "Bát Nhã Tâm Kinh" → 8.3 Trang bài kinh
  - tap "Kinh sám hối" → 8.3 Trang bài kinh
  - tap "Phẩm Phổ Hiền, Kinh Pháp Hoa" → 8.3 Trang bài kinh
  - tap "Kinh Pháp Hoa, phẩm Dược Vương" → 8.3 Trang bài kinh
<!-- /auto -->

Màn đẩy; tiêu đề là tên danh mục; dòng "9 bài · bản dịch ghi ở trang từng bài"; nhóm hàng: tên bài, dòng phụ "25 phút · 7 phần" (`minutes`, số phần / phẩm khi ≥ 2), tim bên phải (như 5.7: nút riêng 48, đỏ khi yêu thích, `Text/Faint` khi không). Chạm hàng → 8.3; chạm tim → yêu thích, toast.

<!-- auto:layout 8.2 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.1 Tủ kinh
    - icon `caret-left` 24 dp
  - "Kinh nhật tụng" · `HeadlineSmall` · `Text/Primary`
- "9 bài · bản dịch ghi ở trang từng bài" · `BodySmall` · `Text/Muted`
- **Group** `16,118 · 328×554` · bo 20
  - **Row** `33,121 · 294×61` · nhãn "Kinh A Di Đà", → 8.3 Trang bài kinh
    - "Kinh A Di Đà" · `BodyLargeSemiBold` · `Text/Primary`
    - "25 phút · 7 phần" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,182 · 294×61` · nhãn "Kinh Phổ Môn", → 8.3 Trang bài kinh
    - "Kinh Phổ Môn" · `BodyLargeSemiBold` · `Text/Primary`
    - "30 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,243 · 294×61` · nhãn "Kinh Dược Sư", → 8.3 Trang bài kinh
    - "Kinh Dược Sư" · `BodyLargeSemiBold` · `Text/Primary`
    - "45 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,304 · 294×61` · nhãn "Kinh Địa Tạng", → 8.3 Trang bài kinh
    - "Kinh Địa Tạng" · `BodyLargeSemiBold` · `Text/Primary`
    - "90 phút · 13 phẩm" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,365 · 294×61` · nhãn "Kinh Vu Lan Báo Hiếu", → 8.3 Trang bài kinh
    - "Kinh Vu Lan Báo Hiếu" · `BodyLargeSemiBold` · `Text/Primary`
    - "30 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,426 · 294×61` · nhãn "Bát Nhã Tâm Kinh", → 8.3 Trang bài kinh
    - "Bát Nhã Tâm Kinh" · `BodyLargeSemiBold` · `Text/Primary`
    - "3 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,487 · 294×61` · nhãn "Kinh sám hối", → 8.3 Trang bài kinh
    - "Kinh sám hối" · `BodyLargeSemiBold` · `Text/Primary`
    - "40 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,548 · 294×61` · nhãn "Phẩm Phổ Hiền, Kinh Pháp Hoa", → 8.3 Trang bài kinh
    - "Phẩm Phổ Hiền, Kinh Pháp Hoa" · `BodyLargeSemiBold` · `Text/Primary`
    - "35 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,609 · 294×60` · nhãn "Kinh Pháp Hoa, phẩm Dược Vương", → 8.3 Trang bài kinh
    - "Kinh Pháp Hoa, phẩm Dược Vương" · `BodyLargeSemiBold` · `Text/Primary`
    - "40 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
<!-- /auto -->

<!-- auto:strings 8.2 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `sutra_list_kinh_nhat_tung` | Kinh nhật tụng |
| `sutra_list_n_bai_ban_dich_ghi_o_trang_tung_ba` | {n} bài · bản dịch ghi ở trang từng bài (có dữ liệu) |
| `sutra_list_kinh_a_di_da` | Kinh A Di Đà |
| `sutra_list_n_phut_n_phan` | {n} phút · {n} phần (có dữ liệu) |
| `sutra_list_kinh_pho_mon` | Kinh Phổ Môn |
| `sutra_list_n_phut` | {n} phút (có dữ liệu) |
| `sutra_list_kinh_duoc_su` | Kinh Dược Sư |
| `sutra_list_kinh_dia_tang` | Kinh Địa Tạng |
| `sutra_list_n_phut_n_pham` | {n} phút · {n} phẩm (có dữ liệu) |
| `sutra_list_kinh_vu_lan_bao_hieu` | Kinh Vu Lan Báo Hiếu |
| `sutra_list_bat_nha_tam_kinh` | Bát Nhã Tâm Kinh |
| `sutra_list_kinh_sam_hoi` | Kinh sám hối |
| `sutra_list_pham_pho_hien_kinh_phap_hoa` | Phẩm Phổ Hiền, Kinh Pháp Hoa |
| `sutra_list_kinh_phap_hoa_pham_duoc_vuong` | Kinh Pháp Hoa, phẩm Dược Vương |
<!-- /auto -->

<!-- auto:a11y 8.2 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Kinh A Di Đà (nút); Kinh Phổ Môn (nút); Kinh Dược Sư (nút); Kinh Địa Tạng (nút); Kinh Vu Lan Báo Hiếu (nút); Bát Nhã Tâm Kinh (nút); Kinh sám hối (nút); Phẩm Phổ Hiền, Kinh Pháp Hoa (nút); Kinh Pháp Hoa, phẩm Dược Vương (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 8.3 Trang bài (`SutraScreen`)

<!-- auto:image 8.3 -->
![8.3 Trang bài kinh](../design/screens/08.03_Sutra.png)
<!-- /auto -->

<!-- auto:nav 8.3 -->
- Loại: màn (destination trong `AppDestination`); khung 360×900 dp, cuộn dọc.
- Vào từ: 6.1 Màn đọc, 6.3 Màn đọc · nền ngà, 6.4 Màn đọc · nền tối, 6.7 Màn đọc · tiếp tục, 8.1 Tủ kinh, 8.2 Danh sách kinh, 8.4 Tìm kinh, 12.1 Đọc to · đang đọc, 12.4 Đọc to · nghỉ giữa biến, 12.5 Đọc to · đủ biến.
- Đi tới:
  - tap "Quay lại" → 8.2 Danh sách kinh
  - tap "Đọc" → 6.1 Màn đọc
<!-- /auto -->

**Mục đích.** Biết bài nói gì, dài bao lâu, ai dịch, ai duyệt, rồi đọc (F10).

<!-- auto:layout 8.3 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.2 Danh sách kinh
    - icon `caret-left` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Yêu thích", bo 24
    - icon `heart` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Chia sẻ", bo 24
    - icon `share-network` 24 dp
- **Glass** `16,84 · 328×208` · bo 20
  - "KINH NHẬT TỤNG" · `LabelMediumBold` · `Gold/Text`
  - "Kinh A Di Đà" · `HeadlineLarge` · `Text/Primary`
  - "Nghi thức tụng đầy đủ · 7 phần · khoảng 25 phút" · `BodyMediumSemiBold` · `Text/Muted`
  - "Kinh kể về cõi Cực Lạc và hạnh nguyện của Đức Phật A Di Đà; thư…" · `BodyMedium` · `Text/Body` · nội dung từ gói (chữ mẫu)
- "NGUỒN BẢN DỊCH" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,330 · 328×118` · bo 20
  - **Row** `33,333 · 294×56`
    - **Medal** `33,345 · 32×32` · bo 50%
      - icon `user` 17 dp
    - "Người dịch" · `BodyLargeSemiBold` · `Text/Primary`
    - "[tên người dịch]" · `BodyMediumMedium` · `Text/Muted`
  - **Row** `33,389 · 294×56`
    - **Medal** `33,401 · 32×32` · bo 50%
      - icon `info` 17 dp
    - "Bản nội dung" · `BodyLargeSemiBold` · `Text/Primary`
    - "1.0.3 · 01/12/2026" · `BodyMediumMedium` · `Text/Muted`
- **Glass** `16,462 · 328×261` · bo 20
  - "Các phần" · `TitleLarge` · `Text/Primary`
  - "1" · `Number16` · `Text/Muted`
  - "Niệm hương" · `BodyMediumMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - "2" · `Number16` · `Text/Muted`
  - "Tán Phật" · `BodyMediumMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - "3" · `Number16` · `Text/Muted`
  - "Khai kinh kệ" · `BodyMediumMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - "4" · `Number16` · `Text/Muted`
  - "Phật thuyết A Di Đà Kinh" · `BodyMediumMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - "5" · `Number16` · `Text/Muted`
  - "Bát Nhã Tâm Kinh" · `BodyMediumMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - "6" · `Number16` · `Text/Muted`
  - "Vãng sanh thần chú" · `BodyMediumMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - "7" · `Number16` · `Text/Muted`
  - "Hồi hướng" · `BodyMediumMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- **Button/Primary** `16,814 · 328×54` · bo 16, → 6.1 Màn đọc
  - icon `book-open-text` 22 dp
  - "Đọc" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

**Ghi chú bố cục.** Màn đẩy, cuộn (khung 900); thanh trên: ‹, tim, chia sẻ (`share-network`). Khối đầu (kính): danh mục viết hoa, tên bài (tiêu đề 27), "Nghi thức tụng đầy đủ · 7 phần · khoảng 25 phút", giới thiệu ngắn. Nhóm "NGUỒN BẢN DỊCH": "Người dịch", "Người duyệt", "Bản nội dung" ("1.0.3 · 01/12/2026"), mỗi hàng icon + nhãn + giá trị bên phải; hàng nào gói nội dung để trống thì ẩn (bản 1 không có người duyệt nên không có hàng đó, quyết định 5). Khối "Các phần": số thứ tự + tên phần (bài một phần thì ẩn khối). `AppPrimaryButton` "Đọc" (icon `book-open-text`) ghim ở đáy màn, không cuộn theo (quyết định 4); bài đang đọc dở thì chữ nút là "Đọc tiếp" (quyết định 1).

| Tương tác | Việc làm |
|---|---|
| "Đọc" / "Đọc tiếp" | `ReaderDestination("sutra", id)` (đọc dở thì mở 6.7) |
| Tim | `ToggleFavoriteUseCase(sutra, id)`, toast |
| Chia sẻ | Chia sẻ chữ: tên bài, giới thiệu, người dịch (không gửi cả bài; quyết định 2) |
| Hàng ở "Các phần" | Không bấm được (đọc từ đầu bằng "Đọc"; nhảy phần dùng mục lục 6.5) |

<!-- auto:actions 8.3 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 8.2 Danh sách kinh |
| Yêu thích | IconButton | 48×48 | trong màn |
| Chia sẻ | IconButton | 48×48 | trong màn |
| Đọc | Button/Primary | 328×54 | → 6.1 Màn đọc |
<!-- /auto -->

<!-- auto:strings 8.3 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `sutra_kinh_nhat_tung` | KINH NHẬT TỤNG |
| `sutra_kinh_a_di_da` | Kinh A Di Đà |
| `sutra_nghi_thuc_tung_day_du_n_phan_khoan` | Nghi thức tụng đầy đủ · {n} phần · khoảng {n} phút (có dữ liệu) |
| `sutra_nguon_ban_dich` | NGUỒN BẢN DỊCH |
| `sutra_nguoi_dich` | Người dịch |
| `sutra_ten_nguoi_dich` | [tên người dịch] |
| `sutra_ban_noi_dung` | Bản nội dung |
| `sutra_cac_phan` | Các phần |
| `sutra_doc` | Đọc |
<!-- /auto -->

<!-- auto:a11y 8.3 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Yêu thích (nút); Chia sẻ (nút); Đọc (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 8.4 Tìm kinh, chú (`SutraSearchScreen`)

<!-- auto:image 8.4 -->
![8.4 Tìm kinh](../design/screens/08.04_SutraSearch.png)
<!-- /auto -->

<!-- auto:nav 8.4 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 8.1 Tủ kinh.
- Đi tới:
  - tap "Quay lại" → 8.1 Tủ kinh
  - tap "Chú Đại Bi" → 8.3 Trang bài kinh
  - tap "Nghi thức trì Chú Đại Bi" → 8.3 Trang bài kinh
<!-- /auto -->

Như 5.5 (luồng 5): ‹ + `AppSearchField` (bàn phím mở sẵn), dòng "2 bài · gõ không dấu cũng tìm được", nhóm hàng kết quả (icon `hd-scroll` cho chú, `hd-sutra` cho kinh; tên có phần khớp tô; dòng phụ "Chú · 84 câu · 6 phút" / "Kinh nhật tụng · 15 phút") → 8.3. Ô trống: chip hai danh mục. Không có kết quả: `AppEmptyState` "Chưa có bài phù hợp" + chip danh mục (cùng mẫu 5.6). Tìm sau 200 ms dừng gõ, bỏ dấu, không phân biệt hoa thường.

**Đo lường.** `search` (`screen = sutras`, `query_length`, `result_count`), cùng luật gửi như 5.5.

<!-- auto:layout 8.4 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **IconButton** `4,34 · 45×48` · nhãn "Quay lại", bo 24, → 8.1 Tủ kinh
  - icon `caret-left` 24 dp
- **Search** `51,32 · 293×52` · bo 26
  - icon `magnifying-glass` 22 dp
  - **Button** `297,38 · 40×40` · nhãn "Xoá chữ đã nhập"
    - icon `x` 18 dp
- "2 bài · gõ không dấu cũng tìm được" · `BodySmall` · `Text/Muted`
- **Group** `16,132 · 328×127` · bo 20
  - **Row** `33,135 · 294×61` · nhãn "Chú Đại Bi", → 8.3 Trang bài kinh
    - icon `hd-scroll` 32 dp
    - "Chú Đại Bi" · `BodyLargeBold` · `Primary/Deep`
    - "Chú · 84 câu · 6 phút" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,196 · 294×60` · nhãn "Nghi thức trì Chú Đại Bi", → 8.3 Trang bài kinh
    - icon `hd-sutra` 32 dp
    - "Nghi thức trì Chú Đại Bi" · `BodyLargeSemiBold` · `Text/Primary`
    - "Kinh nhật tụng · 15 phút" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
<!-- /auto -->

<!-- auto:strings 8.4 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `sutra_search_n_bai_go_khong_dau_cung_tim_duoc` | {n} bài · gõ không dấu cũng tìm được (có dữ liệu) |
| `sutra_search_chu_dai_bi` | Chú Đại Bi |
| `sutra_search_chu_n_cau_n_phut` | Chú · {n} câu · {n} phút (có dữ liệu) |
| `sutra_search_nghi_thuc_tri_chu_dai_bi` | Nghi thức trì Chú Đại Bi |
| `sutra_search_kinh_nhat_tung_n_phut` | Kinh nhật tụng · {n} phút (có dữ liệu) |
<!-- /auto -->

<!-- auto:a11y 8.4 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Xoá chữ đã nhập (nút); Chú Đại Bi (nút); Nghi thức trì Chú Đại Bi (nút).
- "Quay lại" 45×48 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Xoá chữ đã nhập" 40×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Quyết định của luồng

| # | Chỗ lệch / thiếu | Quyết định | Lý do |
|---|---|---|---|
| 1 | 8.3 chỉ vẽ nút "Đọc" | Bài đang đọc dở thì chữ nút là "Đọc tiếp" và mở 6.7 | Người dùng biết sẽ đọc tiếp chứ không đọc lại từ đầu |
| 2 | Nút chia sẻ ở 8.3 chưa nói chia sẻ gì | Tên bài, giới thiệu, người dịch | Chia sẻ cả bài kinh dài không hợp tin nhắn |
| 3 | 8.4 khi ô trống và khi không có kết quả chưa vẽ | Cùng mẫu 5.5 / 5.6 (chip danh mục, `AppEmptyState`) | Hai màn tìm giống nhau |
| 4 | Vị trí nút "Đọc" ở 8.3 khi kinh nhiều phần (25/12/2026) | Nút ghim ở đáy màn, phần còn lại cuộn phía trên (như 9.1); thông báo nổi trên nút. Khang chọn phương án A trong `plans/kinh-nut-doc-phuong-an.png` | Kinh Kim Cang 39 phần: nút nằm cuối danh sách, phải cuộn khoảng 3 lượt mới tới |
| 5 | Hàng "Người duyệt" ở 8.3 khi bài chưa có người duyệt (02/01/2027) | `reviewedBy` để trống, ẩn hàng; có tên người duyệt thì hiện lại; **vẽ lại 8.3** | "Chưa duyệt" ở mọi bài làm người đọc nghi nội dung sai, trong khi chữ kinh đã đối chiếu với nguồn (PRD mục 9.2) |
