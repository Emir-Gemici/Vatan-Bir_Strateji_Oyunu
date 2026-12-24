#!/usr/bin/env bash
set -euo pipefail
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

VER="$(./mvnw -q -DforceStdout help:evaluate -Dexpression=project.version)"
OUT_DIR="${1:-$ROOT_DIR/target/dist-linux-x64}"
rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

./mvnw -B -Pcommercial-clean -DskipTests clean package
cp "target/vatan-${VER}.jar" "$OUT_DIR/vatan.jar"
cp scripts/vatan.sh "$OUT_DIR/vatan.sh"
chmod +x "$OUT_DIR/vatan.sh"
cp src/main/resources/META-INF/THIRD_PARTY_NOTICES.txt "$OUT_DIR/THIRD_PARTY_NOTICES.txt"

cat > "$OUT_DIR/VATAN.desktop" <<EOF
[Desktop Entry]
Type=Application
Name=VATAN v${VER} — Definitive Edition
Comment=Historical Strategy Simulation (Java 21 + LWJGL OpenGL 3.3)
Exec=bash -c 'cd "\$(dirname "%k")" && ./vatan.sh'
Terminal=false
Categories=Game;StrategyGame;
EOF

cat > "$OUT_DIR/README-LINUX.txt" <<EOF
VATAN v${VER} — Definitive Edition (Portable Linux x64 Package, Commercial-Clean Audio)
Requires: Java 21 LTS (OpenJDK 21+) and OpenGL 3.3 capable drivers.

Run:
  ./vatan.sh                     (Auto discrete GPU via NVIDIA PRIME / DRI_PRIME)
  ./vatan.sh --gpu-mode=POWER_SAVING
  ./vatan.sh --renderer=javafx   (Safe JavaFX 3D fallback)
  ./vatan.sh --demo              (Free Chapter 1 Demo)
  ./vatan.sh --cli               (Classic Terminal Mode)
EOF

(cd "$OUT_DIR" && sha256sum vatan.jar vatan.sh THIRD_PARTY_NOTICES.txt VATAN.desktop README-LINUX.txt > SHA256SUMS.txt)
echo "LINUX_BUNDLE_READY=$OUT_DIR"
