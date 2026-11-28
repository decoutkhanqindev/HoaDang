# Spec tính năng

Mỗi tính năng của PRD có một file `docs/features/<mã>-<tên>.md` (vd `F04-nhac-gio.md`), viết sau khi có UI và user flow,
chốt với Khang trước khi code. Spec chỉ ghi phần riêng của tính năng; kiến trúc chung nằm ở `docs/tech-design.md` và
`.claude/rules/`, không chép lại.

## Khung

```markdown
# <Mã PRD>. <Tên tính năng>

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, mục <…> |
| Bản | 1 / 2 / sau |
| Module | feature:<…> (+ core:<…> nếu thêm UseCase / Repository / Manager) |
| Design | <link design, khung 360dp> |
| Trạng thái | Nháp / Đã chốt / Đang làm / Xong |

## Mục tiêu
Một hai câu, lấy từ PRD.

## User flow
Từng bước người dùng làm, kể cả đường lỗi, hủy, quay lại; mỗi bước ghi màn và hành động.

## Màn hình và trạng thái
Mỗi màn: tên `XxxScreen`, các field của `XxxState` (kể cả loading / trống / lỗi), sheet / dialog đang mở.

## Intent và Effect
| Intent | Xử lý | State / Effect phát ra |
|---|---|---|

## Dữ liệu
- UseCase mới / dùng lại, Repository, Manager.
- Model domain, entity Room (kèm migration), XxxPrefs mới.
- Nội dung cần trong gói nội dung (văn khấn, kinh, dịp lễ…) và quy tắc đội nội dung phải chốt.

## Điều hướng
Destination mới trong `AppDestination` (tham số), màn mở từ đâu, mở tới đâu; mở từ thông báo / widget (`LaunchTarget`).

## Riêng từng nền tảng
Thông báo, báo thức, widget, âm thanh, quyền: Android làm gì, iOS làm gì.

## Đo lường
Event (tên snake_case) và thuộc tính; không gửi thông tin định danh.

## Tiêu chí chấp nhận
Lấy từ PRD rồi chi tiết thêm thành các ca kiểm được.

## Test
Unit test cần viết (UseCase, ViewModel Intent → State / Effect, mapper, quy tắc) và các ca kiểm trên máy.

## Câu hỏi mở
```
