#!/usr/bin/env bash
set -euo pipefail

ZIP="${1:?Thiếu đường dẫn tệp zip, vd: bash unpack.sh ~/Downloads/hoadang-handoff-001-20261128-1700-M2.zip}"
REPO_DIR="${REPO_DIR:-$HOME/Documents/HoaDang}"
DESIGN_DIR="${DESIGN_DIR:-$HOME/reskin/figma-reskin/x-spiritual-v2}"
PIPELINE_DIR="${PIPELINE_DIR:-$HOME/reskin/.claude/skills/app-reskin/scripts}"
RESKIN_ENV="${RESKIN_ENV:-$HOME/reskin/env.sh}"
CONTEXT_DIR="${CONTEXT_DIR:-$HOME/Documents/hoadang-context}"
STAMP="$(date +%Y%m%d-%H%M%S)"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

unzip -q "$ZIP" -d "$TMP"
ROOT="$(find "$TMP" -mindepth 1 -maxdepth 1 -type d | head -n 1)"
(cd "$ROOT" && shasum -a 256 -c --quiet MANIFEST.sha256)
echo "MANIFEST khớp"

replace() {
  local src="$1" dst="$2"
  [ -e "$src" ] || return 0
  if [ -e "$dst" ]; then
    mv "$dst" "$dst.bak-$STAMP"
    echo "Bản cũ: $dst.bak-$STAMP"
  fi
  mkdir -p "$(dirname "$dst")"
  mv "$src" "$dst"
  echo "Đặt: $dst"
}

place_if_absent() {
  local src="$1" dst="$2"
  [ -e "$src" ] || return 0
  if [ -e "$dst" ]; then
    if cmp -s "$src" "$dst"; then
      echo "Đã có, giống bản trong gói: $dst"
    else
      echo "Giữ bản đang có: $dst (khác bản trong gói; so: unzip -p \"$ZIP\" \"${src#$TMP/}\" | diff - \"$dst\")"
    fi
    return 0
  fi
  mkdir -p "$(dirname "$dst")"
  mv "$src" "$dst"
  echo "Đặt: $dst"
}

replace "$ROOT/HoaDang" "$REPO_DIR"
replace "$ROOT/design-source/x-spiritual-v2" "$DESIGN_DIR"
replace "$ROOT/context" "$CONTEXT_DIR"
for f in "$ROOT/design-source/pipeline/"*; do
  [ -f "$f" ] && place_if_absent "$f" "$PIPELINE_DIR/$(basename "$f")"
done
place_if_absent "$ROOT/design-source/env.sh" "$RESKIN_ENV"

if [ ! -f "$REPO_DIR/local.properties" ] && [ -d "$HOME/Library/Android/sdk" ]; then
  echo "sdk.dir=$HOME/Library/Android/sdk" > "$REPO_DIR/local.properties"
  echo "Tạo: $REPO_DIR/local.properties"
fi

chmod +x "$REPO_DIR/gradlew" "$REPO_DIR/tools/"*.sh "$REPO_DIR/tools/handoff/"*.sh 2>/dev/null || true
echo "Xong. Đọc trước: $REPO_DIR/plans/resume.md, $REPO_DIR/HANDOFF.md; lịch sử ở $REPO_DIR/CHANGELOG.md"
