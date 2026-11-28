#!/usr/bin/env python3
"""Kiểm bộ tài nguyên theo manifest.json: đủ tệp cho cả Android và iOS, đúng kích thước ảnh, XML / SVG / Contents.json hợp lệ.
Chạy: python3 docs/design/assets/check_assets.py  (thoát mã 1 nếu thiếu hoặc sai)."""
import json, os, sys
import xml.etree.ElementTree as ET

ROOT = os.path.dirname(os.path.abspath(__file__))
NEED = {
    'icon': ('src', 'common'),
    'illustration': ('src', 'common'),
    'launcher': ('src', 'android_adaptive', 'android_round', 'android_background', 'android_foreground', 'android_monochrome',
                 'play_512', 'ios_1024', 'ios_1024_dark', 'ios_1024_tinted'),
    'splash': ('src', 'android', 'ios'),
    'notification': ('android', 'ios'),
    'widget-preview': ('android_mdpi', 'android_hdpi', 'android_xhdpi', 'android_xxhdpi', 'android_xxxhdpi'),
}


def png_info(path):
    with open(path, 'rb') as f:
        head = f.read(33)
    if head[:8] != b'\x89PNG\r\n\x1a\n':
        return None
    w, h = int.from_bytes(head[16:20], 'big'), int.from_bytes(head[20:24], 'big')
    return w, h, head[25]


def main():
    man = json.load(open(os.path.join(ROOT, 'manifest.json'), encoding='utf-8'))
    errors, count = [], {'common': 0, 'android': 0, 'ios': 0}
    for a in man['assets']:
        files = a['files']
        for k in NEED.get(a['kind'], ()):
            if k not in files:
                errors.append(f"{a['id']}: thiếu mục {k} trong manifest")
        if 'android_widget' in files or 'ios_widget' in files:
            for k in ('android_widget', 'ios_widget'):
                if k not in files:
                    errors.append(f"{a['id']}: dùng trong widget nhưng thiếu {k}")
        for k, rel in files.items():
            path = os.path.join(ROOT, rel)
            if not os.path.isfile(path):
                errors.append(f"{a['id']}: không có tệp {rel}")
                continue
            plat = 'common' if rel.startswith('common/') else ('android' if rel.startswith('android/') else ('ios' if rel.startswith('ios/') else None))
            if plat:
                count[plat] += 1
            if rel.endswith(('.xml', '.svg')):
                try:
                    ET.parse(path)
                except ET.ParseError as e:
                    errors.append(f'{rel}: XML lỗi ({e})')
            if rel.endswith('.png'):
                info = png_info(path)
                if not info:
                    errors.append(f'{rel}: không phải PNG')
                    continue
                w, h, ctype = info
                want = a.get('sizes', {}).get(k)
                if want and [w, h] != want:
                    errors.append(f'{rel}: kích thước {w}×{h}, cần {want[0]}×{want[1]}')
                if k == 'play_512' and ctype != 6:
                    errors.append(f'{rel}: icon Play cần PNG 32-bit (RGBA)')
                if k.startswith('ios_1024') and ctype == 6:
                    errors.append(f'{rel}: icon app iOS không được có kênh alpha')
    for dirpath, _, names in os.walk(os.path.join(ROOT, 'ios')):
        if 'Contents.json' in names:
            c = json.load(open(os.path.join(dirpath, 'Contents.json')))
            for img in c.get('images', []):
                if img.get('filename') and not os.path.isfile(os.path.join(dirpath, img['filename'])):
                    errors.append(f"{os.path.relpath(dirpath, ROOT)}: Contents.json trỏ tới {img['filename']} không có")
    print(f"{len(man['assets'])} tài nguyên · tệp dùng chung {count['common']} · Android {count['android']} · iOS {count['ios']}")
    for e in errors:
        print('LỖI', e)
    print('Đủ cặp Android / iOS, không lỗi' if not errors else f'{len(errors)} lỗi')
    return 1 if errors else 0


if __name__ == '__main__':
    sys.exit(main())
