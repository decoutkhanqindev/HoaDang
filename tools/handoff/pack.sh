#!/usr/bin/env bash
set -euo pipefail

SEQ="${1:?Thiếu số thứ tự gói, vd: bash tools/handoff/pack.sh 002 M3}"
MILESTONE="${2:?Thiếu mốc lúc gửi, vd: M3}"
REPO="$(cd "$(dirname "$0")/../.." && pwd)"
DESIGN_DIR="${DESIGN_DIR:-$HOME/reskin/figma-reskin/x-spiritual-v2}"
PIPELINE_DIR="${PIPELINE_DIR:-$HOME/reskin/.claude/skills/app-reskin/scripts}"
PIPELINE_FILES="build_handoff.py flow_map.py contrast_audit.py"
RESKIN_ENV="${RESKIN_ENV:-$HOME/reskin/env.sh}"
CONTEXT_DIR="${CONTEXT_DIR:-$HOME/Documents/hoadang-context}"
OUT_DIR="${OUT_DIR:-$HOME/Documents/hoadang-handoff}"
WORDS_FILE="${WORDS_FILE:-$HOME/.config/hoadang-handoff/company-words.txt}"
NAME="hoadang-handoff-$SEQ-$(date +%Y%m%d-%H%M)-$MILESTONE"
STAGE="$(mktemp -d)"
trap 'rm -rf "$STAGE"' EXIT
WORK="$STAGE/$NAME"

mkdir -p "$WORK/design-source/pipeline" "$OUT_DIR"
if [ -e "$OUT_DIR/$NAME.zip" ]; then
  echo "Đã có $OUT_DIR/$NAME.zip, chạy lại sau một phút" >&2
  exit 1
fi
rsync -a --exclude 'build/' --exclude '.gradle/' --exclude '.kotlin/' --exclude '.idea/' \
  --exclude 'local.properties' --exclude '*.iml' --exclude '.DS_Store' "$REPO/" "$WORK/HoaDang/"
if [ -d "$DESIGN_DIR" ]; then
  rsync -a --exclude '__pycache__/' --exclude '.DS_Store' "$DESIGN_DIR/" "$WORK/design-source/x-spiritual-v2/"
else
  echo "Không thấy nguồn bản vẽ ở $DESIGN_DIR, gói không có design-source/x-spiritual-v2" >&2
fi
for f in $PIPELINE_FILES; do
  if [ -f "$PIPELINE_DIR/$f" ]; then
    cp "$PIPELINE_DIR/$f" "$WORK/design-source/pipeline/$f"
  else
    echo "Không thấy $PIPELINE_DIR/$f, gói thiếu script này" >&2
  fi
done
if [ -f "$WORK/design-source/pipeline/build_handoff.py" ]; then
  perl -pi -e 's|\(mẫu: figma-reskin/[^/)]+/app\.json\)|(mẫu: figma-reskin/x-spiritual-v2/app.json)|' "$WORK/design-source/pipeline/build_handoff.py"
fi
if [ -f "$RESKIN_ENV" ]; then
  HOME_DIR="$HOME" perl -pe 's/\Q$ENV{HOME_DIR}\E\//\$HOME\//g' "$RESKIN_ENV" > "$WORK/design-source/env.sh"
fi
if [ -d "$CONTEXT_DIR" ]; then
  rsync -a --exclude '.DS_Store' --exclude 'transcripts/' "$CONTEXT_DIR/" "$WORK/context/"
else
  echo "Không thấy $CONTEXT_DIR, gói không có context/" >&2
fi

scan() {
  local flags="$1" patterns="$2"
  grep -rIn "$flags" --exclude-dir=.git -f "$patterns" "$WORK" || true
  git -C "$WORK/HoaDang" grep --cached -In "$flags" -f "$patterns" || true
  git -C "$WORK/HoaDang" log --all -p 2>/dev/null | grep -n "$flags" -f "$patterns" || true
}

printf '%s\n' '(^|[^A-Za-z0-9+/_-])(figd_[A-Za-z0-9_-]{30,}|ghp_[A-Za-z0-9]{36}|github_pat_[A-Za-z0-9_]{40,}|AIza[0-9A-Za-z_-]{35}|sk-ant-[A-Za-z0-9_-]{20,})([^A-Za-z0-9+/=_-]|$)' '-----BEGIN [A-Z ]*PRIVATE KEY-----' > "$STAGE/secrets.txt"
scan -E "$STAGE/secrets.txt" > "$STAGE/found.txt"
if [ -s "$STAGE/found.txt" ]; then
  echo "Dừng: có tệp nghi chứa khoá bí mật:" >&2
  sed "s|$WORK/||" "$STAGE/found.txt" | cut -d: -f1 | sort -u >&2
  exit 1
fi
if [ -f "$WORDS_FILE" ] && grep -vE '^[[:space:]]*(#|$)' "$WORDS_FILE" > "$STAGE/words.txt"; then
  scan -iE "$STAGE/words.txt" > "$STAGE/found.txt"
  if [ -s "$STAGE/found.txt" ]; then
    echo "Dừng: có chữ thuộc công việc ở công ty (HANDOFF.md mục 7), sửa ở nguồn rồi đóng gói lại:" >&2
    sed "s|$WORK/||" "$STAGE/found.txt" | cut -c1-200 >&2
    exit 1
  fi
else
  echo "Không có danh sách chữ công ty ở $WORDS_FILE, bỏ qua bước chặn chữ công ty" >&2
fi

(cd "$WORK" && find . -type f ! -name MANIFEST.sha256 -print0 | sort -z | xargs -0 shasum -a 256 > MANIFEST.sha256)
(cd "$STAGE" && zip -qr -X "$OUT_DIR/$NAME.zip" "$NAME")
unzip -tq "$OUT_DIR/$NAME.zip"
echo "Gói: $OUT_DIR/$NAME.zip"
ls -lh "$OUT_DIR/$NAME.zip"
shasum -a 256 "$OUT_DIR/$NAME.zip"
