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

# Determine GPU routing preference (CLI --gpu-mode overrides ~/.vatan/profile.json)
GPU_MODE="AUTO_DGPU"
PROFILE_FILE="${HOME:-}/.vatan/profile.json"
if [[ -f "$PROFILE_FILE" ]]; then
  PARSED="$(sed -n 's/.*"gpuPreference"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p' "$PROFILE_FILE" | head -n 1 || true)"
  if [[ -n "$PARSED" ]]; then
    GPU_MODE="$PARSED"
  fi
fi
for arg in "$@"; do
  case "$arg" in
    --gpu-mode=*) GPU_MODE="${arg#--gpu-mode=}" ;;
  esac
done

GPU_MODE_UPPER="$(printf '%s' "$GPU_MODE" | LC_ALL=C tr '[:lower:]' '[:upper:]')"

# Detect hybrid GPUs via sysfs without modifying OS settings
HAS_NVIDIA=0
HAS_AMD_OR_INTEL_DGPU=0
CARD_COUNT=0
for vfile in /sys/class/drm/card[0-9]*/device/vendor; do
  [[ -f "$vfile" ]] || continue
  CARD_COUNT=$((CARD_COUNT + 1))
  VENDOR="$(cat "$vfile" 2>/dev/null || true)"
  case "$VENDOR" in
    0x10de|0x10DE) HAS_NVIDIA=1 ;;
    0x1002) HAS_AMD_OR_INTEL_DGPU=1 ;;
  esac
done

if [[ "$CARD_COUNT" -ge 2 ]]; then
  case "$GPU_MODE_UPPER" in
    AUTO_DGPU|HIGH_PERFORMANCE|DGPU)
      if [[ "$HAS_NVIDIA" -eq 1 ]]; then
        export __NV_PRIME_RENDER_OFFLOAD="${__NV_PRIME_RENDER_OFFLOAD:-1}"
        export __GLX_VENDOR_LIBRARY_NAME="${__GLX_VENDOR_LIBRARY_NAME:-nvidia}"
        export __VK_LAYER_NV_optimus="${__VK_LAYER_NV_optimus:-NVIDIA_only}"
      elif [[ "$HAS_AMD_OR_INTEL_DGPU" -eq 1 ]]; then
        export DRI_PRIME="${DRI_PRIME:-1}"
      fi
      ;;
    POWER_SAVING|INTEGRATED|IGPU|LOW_POWER)
      unset __NV_PRIME_RENDER_OFFLOAD __GLX_VENDOR_LIBRARY_NAME __VK_LAYER_NV_optimus || true
      export DRI_PRIME=0
      ;;
  esac
fi

exec java -Dfile.encoding=UTF-8 -Djansi.mode=force --enable-native-access=ALL-UNNAMED -jar "$JAR" "$@"
