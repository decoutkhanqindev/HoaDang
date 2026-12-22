# Nguồn tiếng pháp khí (22/12/2026)

Khang bảo thay 9 tiếng tạm (tổng hợp bằng `tools/sounds/make_placeholder_sounds.py`) bằng tiếng thật, dùng được tự do (PRD mục 9.5), và cho tải 15 tệp ứng viên ngày 22/12/2026.

## Giấy phép

Mọi tiếng lấy từ Freesound, giấy phép Creative Commons 0: tác giả hiến tặng vào phạm vi công cộng, được sửa, dùng thương mại, không phải ghi tên ([Creative Commons: CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/)). Giấy phép của từng tệp đọc trên trang của tệp ngày 22/12/2026.

Wikimedia Commons có ít tiếng hợp; chuông chùa thật duy nhất tìm được theo CC BY 2.1 JP (phải ghi tên tác giả) nên không dùng ([Wikimedia Commons: Bonsyou5599.ogg](https://commons.wikimedia.org/wiki/File:Bonsyou5599.ogg)).

## Tiếng trong app

| Mã | Tên trong app | Tệp nguồn | Mô tả của tác giả (tóm tắt) | Đoạn dùng |
|---|---|---|---|---|
| `mo_small` | Mõ gỗ nhỏ | [Freesound: Mokugyo.wav (jonopodmore)](https://freesound.org/people/jonopodmore/sounds/607215/) | Mõ gỗ nhỏ ở Kōya-san (Nhật), gõ bằng dùi bọc vải | 0–0,4 giây |
| `mo_large` | Mõ gỗ lớn | [Freesound: Bamboo Knock.wav (Romeo_Kaleikau)](https://freesound.org/people/Romeo_Kaleikau/sounds/588244/) | Tiếng gõ ống tre rỗng | 0–0,7 giây |
| `mo_three` | Ba tiếng mõ (chuông thiền "Mõ gỗ") | Ghép từ `mo_large` | | Ba lần gõ ở 0; 0,75; 1,5 giây, dài 2,3 giây |
| `mo_bamboo` | Mõ tre | [Freesound: bamboo1.wav (PercussionFiend)](https://freesound.org/people/PercussionFiend/sounds/66220/) | Một thanh chuông gió tre gõ bằng dùi cao su | 0–0,3 giây |
| `bead` | Hạt gỗ (chuỗi hạt) | [Freesound: Wooden Click (BenjaminNelan)](https://freesound.org/people/BenjaminNelan/sounds/321083/) | Tiếng gỗ chạm ngắn | Cả tệp (0,09 giây) |
| `bell_small` | Chuông nhỏ | [Freesound: Small bowl.wav (airtaxi)](https://freesound.org/people/airtaxi/sounds/76888/) | Chuông bát nhỏ | Từ giây 1,2, dài 2,5 giây |
| `bell_family` | Chuông gia đình | [Freesound: Buddhist Prayer Bell.wav (surly)](https://freesound.org/people/surly/sounds/91196/) | Chuông lễ Phật | Từ giây 4,2, dài 4 giây |
| `bell_temple` | Chuông chùa | [Freesound: temple_bell_002.wav (tec_studio)](https://freesound.org/people/tec_studio/sounds/668647/) | Chuông chùa Nhật bằng đồng nặng 1 200 lb (khoảng 540 kg), đúc năm 1532, ghi ở lễ thỉnh chuông năm mới 2023 tại San Francisco | 0–8 giây |
| `khanh` | Khánh | [Freesound: Japan Kashiwa Shrine Hitting a Small Gong (RutgerMuller)](https://freesound.org/people/RutgerMuller/sounds/364847/) | Chiêng kim loại nhỏ, tiếng cao, ở một đền vùng Kashiwa (Nhật) | Một lần gõ từ giây 26,78, dài 3 giây |

## Cách dựng

- Tải bản nghe thử chất lượng cao (MP3 128 kbps) của từng tệp từ `cdn.freesound.org`; bản gốc phải đăng nhập Freesound mới tải được. Bản nghe thử dư cho định dạng của app.
- Đổi sang WAV PCM 16-bit mono 22 050 Hz bằng `afconvert` của macOS (định dạng cũ, shared-platform quyết định 14), cắt đoạn ở bảng trên, làm vào 2 ms đầu, làm nhỏ dần ở cuối (0,03–3 giây tuỳ tiếng), chuẩn hoá đỉnh về −1,4 dBFS như tiếng tạm. Script ở thư mục tạm, không đưa vào repo.
- Chọn giữa các ứng viên bằng số đo (thời lượng, độ tắt dần, cao độ trội), không nghe được: mõ nhỏ khoảng 1 800 Hz, mõ lớn khoảng 870 Hz, mõ tre khoảng 770 Hz, chuông nhỏ khoảng 820 Hz, chuông gia đình khoảng 510 Hz, chuông chùa khoảng 150–320 Hz, khánh khoảng 1 650 Hz. Bỏ `ding.wav` vì là chuông bấm ở quầy lễ tân.
- Bản ghi chuông gia đình có tiếng ồn nền khoảng −37 dB so với đỉnh; đuôi tiếng đã làm nhỏ dần. Cần nghe thử trên máy.
- Không chạy lại `tools/sounds/make_placeholder_sounds.py`: script ghi đè tiếng thật bằng tiếng tạm.
