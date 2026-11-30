# Bộ hoa sen mới: kế hoạch làm phần app

Khang chốt bộ hoa sen ngày 30/11/2026 (máy văn phòng). Bản duyệt: canvas [Hoa Đăng · Hoa sen mới](https://claude.ai/artifact/5NMADDsxgMRMBwfKychfZW) của tài khoản văn phòng, riêng tư. Ở máy nhà, xem bản vẽ ở `docs/design/screens/` và canvas chính (`CANVAS_LINK.txt`) sau khi publish lại.

Đã xong ở máy văn phòng: nguồn bản vẽ (`x-spiritual`), ảnh màn, user flow, spec tự trích, canvas chính. Phần app: xong ở máy nhà 30/11/2026 (bước 1–5, 7, 8; `build-log.md` dòng "Bộ hoa sen mới (app)"), trừ asset catalog iOS (để M-iOS). Sau đó (Khang chốt 30/11/2026): chữ giờ hoàng đạo trắng ở cả hai giao diện, gân và vệt sáng cắt ở dải chữ, điểm giữa dải màu cánh xanh 0,35, chữ giờ thường dùng màu chữ thân bài, để đạt tương phản.

## Đã chốt

| Chỗ | Trước | Sau |
|---|---|---|
| Hoa sen sau kính (Hôm nay, Chi tiết ngày, màn chờ, thẻ chia sẻ, preview) | Một hình `ill_lotus` phẳng 6 cánh, tô `lotusRed` / `lotusBlue` | Hai hình vẽ chân thực, đủ màu, không tô: sen hồng đỏ (dương lịch), súng xanh (âm lịch). Độ trong giữ như cũ: sáng 0,92, tối 0,55 |
| Logo (`AppLogo`), icon app, màn khởi động iOS, icon thông báo | Đèn sen phẳng + ngọn lửa vẽ bằng code | Đèn hoa sen mới: sen hồng đỏ đỡ ngọn lửa (`lotus_lamp`); icon đơn sắc, icon tô màu, icon thông báo là bóng một màu của nó |
| Vòng giờ hoàng đạo (`AppHourDial`) | 12 cánh phẳng quanh một vòng tròn trống | Một bông sen liền: 12 cánh chuyển màu (gốc sáng → đầu đậm) có gân, vệt sáng; vòng 12 cánh nhỏ trắng xanh xen kẽ; 30 nhị vàng cam; gương sen xanh vàng có hạt. Giờ hoàng đạo cánh xanh đậm, giờ thường cánh trắng xanh, giờ đang tới viền `Accent/Red` 2,4 |

Ảnh mẫu Khang gửi là ảnh stock (có ảnh in chìm pngtree): chỉ dùng làm tham khảo phong cách, không đưa vào app.

## Nguồn

- Vẽ bằng `~/reskin/figma-reskin/x-spiritual/lotus/lotus_art.py` (xếp cánh theo lớp, mỗi cánh một `linearGradient` theo trục cánh, gân, vệt sáng, bóng chồng cánh). Kết quả: `lotus/lotus_red.svg`, `lotus/lotus_blue.svg`, `lotus/lotus_lamp.svg` (viewBox 0 0 400 400, cắt khung dùng `46 86 308 308`).
- `lib.py`: `lotus_art(name)`, `lotus_silhouette(...)`, `lotus_bloom`, `app_mark`, `app_icon_layers`, `lotus_dial` là bản đúng để đối chiếu số đo (vòng giờ: `r0 = 0.16 size`, `r1 = 0.49 size`, nửa rộng cánh `0.135 size`, chân cánh lùi vào `0.5 r0`; vòng cánh nhỏ tới `1.32 r0`, nhị từ `0.34 r0` tới `0.74–0.86 r0`, gương sen `0.36 r0`).

## Việc ở máy nhà (theo thứ tự)

1. `export_assets.py` (x-spiritual): `svg_to_vd` hiểu `linearGradient` / `radialGradient` (`gradientUnits="userSpaceOnUse"`) và ghi ra `<aapt:attr name="android:fillColor"><gradient …/></aapt:attr>`; màu kèm `stop-opacity` đổi sang ARGB. Compose Multiplatform 1.12.2 đọc được gradient trong vector XML (`XmlVectorParser.kt`: linear, radial, sweep). Xuất `ill_lotus_red.xml`, `ill_lotus_blue.xml`, `ill_lotus_lamp.xml` (cắt theo `46 86 308 308`), launcher tiền cảnh / đơn sắc, icon thông báo, Play 512, AppIcon 1024, ảnh khởi động iOS. Cập nhật `docs/design/assets.md`, `manifest.json`.
2. `core:designsystem`: chép 3 vector mới vào `composeResources/drawable/`, gỡ `ill_lotus.xml` khi không còn chỗ dùng (xoá resource đang dùng: Khang đã duyệt bộ mới 30/11/2026).
3. Thay chỗ dùng `ill_lotus` + `tint`: `TodayContent`, `DayDetailContent`, `SplashContent`, `AppShareCard`, `AppPreviewBox`, fallback của `AppLottie`. Hoa đỏ → `ill_lotus_red`, xanh → `ill_lotus_blue`, bỏ `tint`, độ trong qua `alpha` (thêm token `lotusAlpha` 0,92 / 0,55 thay cho `lotusRed` / `lotusBlue`, sửa `DesignSystemTest`).
4. `AppLogo`: vẽ `ill_lotus_lamp` thay `ill_lotus` + ngọn lửa vẽ bằng code.
5. `AppHourDial`: vẽ lại theo `lib.lotus_dial` trong `drawWithCache` (gradient theo trục từng cánh bằng `Brush.linearGradient`, gân, vệt sáng, vòng cánh nhỏ, nhị, gương sen); giữ chữ ký, ngữ nghĩa trợ năng, giao diện tối.
6. `androidApp`: thay `ic_launcher_*`, `ic_stat_*`; `iosApp`: thêm asset catalog AppIcon + ảnh khởi động khi làm M-iOS (hoặc ngay nếu tiện).
7. Kiểm: preview các màn đụng (sáng, tối, chữ 200%), iOS simulator, AVD `hoadang`; `/code-review` medium, `/simplify`, skill `jetpack-compose-performance` (vòng giờ vẽ nhiều path: cache trong `drawWithCache`), ANR không áp nếu không đổi I/O; check-rules 0.
8. Ghi `build-log.md`, `resume.md`, `CHANGELOG.md`; publish lại canvas chính ở tài khoản nhà nếu bản vẽ đổi thêm.
