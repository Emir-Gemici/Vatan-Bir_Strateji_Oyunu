#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
JAR="$SCRIPT_DIR/vatan.jar"
if [[ ! -f "$JAR" ]]; then
  JAR="$(find "$SCRIPT_DIR" -maxdepth 1 -name 'vatan-*.jar' | head -n 1 || true)"
fi
if [[ -z "$JAR" || ! -f "$JAR" ]]; then
  echo "[HATA] vatan JAR dosyası bulunamadı." >&2
  exit 1
fi
exec java -Dfile.encoding=UTF-8 -Djansi.mode=force --enable-native-access=ALL-UNNAMED -jar "$JAR" "$@"
