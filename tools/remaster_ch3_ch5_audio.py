#!/usr/bin/env python3
"""
VATAN — Chapter 3 & Chapter 5 Orijinal İnsan Seslendirmeleri Doğal Yayın Remaster Betiği.

Amaç:
- 302 adet Chapter3_/Chapter5_ insan seslendirmesindeki 35 LU'luk ses farkını ve
  274 dosyadaki dijital kırpılmayı (clipping) doğallığı ve duyguyu bozmadan gidermek.
- 13 adet stereo BGM/SFX parçasını -18 LUFS'ta temiz biçimde dengelemek (EQ/denoise yok).
- Hiçbir ses TTS ile değiştirilmez; ham orijinaller `orijinal-v3` dalında korunur.

Kullanım:
  python tools/remaster_ch3_ch5_audio.py --ab-only <out_dir>
  python tools/remaster_ch3_ch5_audio.py --apply
"""
from __future__ import annotations

import argparse
import concurrent.futures
import glob
import json
import os
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
RES_ROOT = REPO_ROOT / "src" / "main" / "resources"

AB_SAMPLES = [
    "4/Chapter3_38.mp3",   # En kısık (-41.37 LUFS)
    "2/Chapter3_24.mp3",   # En yüksek ve kırpılmış (-6.37 LUFS / +4.34 dBTP)
    "4/Chapter3_25.mp3",   # En yüksek LRA (18.10 LU, mikrofon darbesi)
    "2/Chapter5_07.mp3",   # Kısık + ortam gürültülü Ch5 (-21.92 LUFS)
]

VOICE_TARGET_I = -16.0
VOICE_TARGET_TP = -1.5
VOICE_TARGET_LRA = 8.0

MUSIC_TARGET_I = -18.0
MUSIC_TARGET_TP = -1.5
MUSIC_TARGET_LRA = 11.0


def collect_targets() -> tuple[list[Path], list[Path]]:
    files: list[Path] = []
    files.extend(Path(p) for p in sorted(glob.glob(str(RES_ROOT / "*.mp3"))))
    for sub in ("1", "2", "3", "4", "5", "6"):
        files.extend(Path(p) for p in sorted(glob.glob(str(RES_ROOT / sub / "*.mp3"))))
    voices: list[Path] = []
    music: list[Path] = []
    for p in files:
        name = p.name
        if name.startswith("Chapter3_") or name.startswith("Chapter5_"):
            voices.append(p)
        else:
            music.append(p)
    return voices, music


def probe_duration(path: Path) -> float:
    r = subprocess.run(
        ["ffprobe", "-v", "error", "-show_entries", "format=duration",
         "-of", "default=noprint_wrappers=1:nokey=1", str(path)],
        capture_output=True, text=True, encoding="utf-8", errors="replace", check=True
    )
    return float(r.stdout.strip())


def measure_loudnorm(path: Path, filter_prefix: str, target_i: float, target_tp: float, target_lra: float) -> dict:
    ln = f"loudnorm=I={target_i}:TP={target_tp}:LRA={target_lra}:print_format=json"
    af = f"{filter_prefix},{ln}" if filter_prefix else ln
    r = subprocess.run(
        ["ffmpeg", "-hide_banner", "-nostats", "-i", str(path), "-af", af, "-f", "null", "-"],
        capture_output=True, text=True, encoding="utf-8", errors="replace"
    )
    if r.returncode != 0:
        raise RuntimeError(f"ffmpeg measure failed on {path}: {r.stderr[-600:]}")
    s = r.stderr
    i = s.rfind("{")
    j = s.rfind("}")
    if i == -1 or j == -1:
        raise RuntimeError(f"Missing loudnorm JSON for {path}: {r.stderr[-400:]}")
    return json.loads(s[i:j + 1])


def flt(d: dict, key: str, fallback: float) -> float:
    try:
        v = float(d.get(key, fallback))
        if v != v or v in (float("inf"), float("-inf")):
            return fallback
        return v
    except Exception:
        return fallback


def build_voice_prefix(path: Path, raw_stats: dict) -> str:
    in_i = flt(raw_stats, "input_i", -18.0)
    in_tp = flt(raw_stats, "input_tp", -1.0)
    in_lra = flt(raw_stats, "input_lra", 5.0)
    is_ch5 = path.name.startswith("Chapter5_")

    parts: list[str] = []
    # Stage A: clip repair + sub-bass rumble removal + gain-staging BEFORE denoise
    if in_tp > -0.2:
        parts.append("adeclip=w=55:o=75:a=8:t=10")
    parts.append("highpass=f=85:poles=2")

    # Bring quiet (-41 LUFS) and hot (-6 LUFS) files into ~ -18 LUFS working zone first
    pre_gain = max(-14.0, min(26.0, -18.0 - in_i))
    parts.append(f"volume={pre_gain:.2f}dB")

    # Tame isolated mic handling thumps before gentle speech leveling
    if in_lra > 8.0 or (in_tp - in_i) > 20.0:
        parts.append("alimiter=limit=-1.5dB:attack=5:release=60:level=disabled")

    # Stage B: subtle stationary noise softening (no robotic/watery artifacts) + natural clarity EQ
    if is_ch5:
        parts.append("afftdn=nr=10:nf=-36:tn=1")
    else:
        parts.append("afftdn=nr=7:nf=-42:tn=1")

    parts.append("equalizer=f=250:t=q:w=1.2:g=-1.8")
    parts.append("equalizer=f=2900:t=q:w=1.1:g=2.2")
    parts.append("lowpass=f=13500:poles=2")

    if in_lra > 8.0:
        parts.append("acompressor=threshold=-24dB:ratio=3.2:attack=6:release=130:knee=6:makeup=1.12")
    else:
        parts.append("acompressor=threshold=-22dB:ratio=2.2:attack=10:release=150:knee=6:makeup=1.06")

    return ",".join(parts)


def process_one(src: Path, dst: Path, is_voice: bool, dry_verify_dir: Path | None = None) -> dict:
    rel = src.relative_to(RES_ROOT).as_posix()
    orig_dur = probe_duration(src)
    if is_voice:
        raw_stats = measure_loudnorm(src, "", VOICE_TARGET_I, VOICE_TARGET_TP, VOICE_TARGET_LRA)
        prefix = build_voice_prefix(src, raw_stats)
        t_i, t_tp, t_lra = VOICE_TARGET_I, VOICE_TARGET_TP, VOICE_TARGET_LRA
        channels, bitrate = "1", "96k"
    else:
        raw_stats = measure_loudnorm(src, "", MUSIC_TARGET_I, MUSIC_TARGET_TP, MUSIC_TARGET_LRA)
        prefix = ""
        t_i, t_tp, t_lra = MUSIC_TARGET_I, MUSIC_TARGET_TP, MUSIC_TARGET_LRA
        channels, bitrate = "2", "160k"

    # Pass 1 on conditioned signal (Stage A+B for voice, raw for music)
    pass1 = measure_loudnorm(src, prefix, t_i, t_tp, t_lra)
    m_i = flt(pass1, "input_i", t_i)
    m_tp = flt(pass1, "input_tp", t_tp)
    m_lra = flt(pass1, "input_lra", t_lra)
    m_thr = flt(pass1, "input_thresh", -26.0)
    m_off = flt(pass1, "target_offset", 0.0)

    ln_pass2 = (
        f"loudnorm=I={t_i}:TP={t_tp}:LRA={t_lra}"
        f":measured_I={m_i:.2f}:measured_TP={m_tp:.2f}:measured_LRA={m_lra:.2f}"
        f":measured_thresh={m_thr:.2f}:offset={m_off:.2f}:linear=true"
    )
    tail_lim = ",alimiter=limit=-2.0dB:attack=2:release=45:level=disabled" if is_voice else ",alimiter=limit=-1.8dB:attack=3:release=50:level=disabled"
    af_final = (f"{prefix},{ln_pass2}" if prefix else ln_pass2) + tail_lim

    dst.parent.mkdir(parents=True, exist_ok=True)
    fd, tmp_name = tempfile.mkstemp(prefix="vatan_rm_", suffix=".mp3", dir=str(dst.parent))
    os.close(fd)
    tmp = Path(tmp_name)
    try:
        cmd = [
            "ffmpeg", "-y", "-hide_banner", "-loglevel", "error",
            "-i", str(src),
            "-vn",
            "-af", af_final,
            "-ar", "44100",
            "-ac", channels,
            "-c:a", "libmp3lame",
            "-b:a", bitrate,
            "-write_xing", "0",
            "-id3v2_version", "0",
            str(tmp),
        ]
        r = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")
        if r.returncode != 0:
            raise RuntimeError(f"ffmpeg encode failed on {rel}: {r.stderr}")

        new_dur = probe_duration(tmp)
        if abs(new_dur - orig_dur) > 0.5:
            raise RuntimeError(f"Duration mismatch on {rel}: {orig_dur:.2f}s -> {new_dur:.2f}s")

        post_stats = measure_loudnorm(tmp, "", t_i, t_tp, t_lra)
        os.replace(tmp, dst)
        return {
            "rel": rel,
            "kind": "voice" if is_voice else "music",
            "before_i": flt(raw_stats, "input_i", float("nan")),
            "before_tp": flt(raw_stats, "input_tp", float("nan")),
            "before_lra": flt(raw_stats, "input_lra", float("nan")),
            "after_i": flt(post_stats, "input_i", float("nan")),
            "after_tp": flt(post_stats, "input_tp", float("nan")),
            "after_lra": flt(post_stats, "input_lra", float("nan")),
            "dur": round(new_dur, 2),
        }
    except Exception:
        if tmp.exists():
            tmp.unlink(missing_ok=True)
        raise


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--ab-only", metavar="OUT_DIR", help="Remaster only the 4 extreme A/B clips into OUT_DIR")
    ap.add_argument("--apply", action="store_true", help="Remaster all 302 Ch3/Ch5 voices and 13 BGM/SFX in place")
    ap.add_argument("--workers", type=int, default=8)
    args = ap.parse_args()

    if not args.ab_only and not args.apply:
        ap.error("Specify --ab-only <out_dir> or --apply")

    voices, music = collect_targets()
    if args.ab_only:
        out_dir = Path(args.ab_only)
        out_dir.mkdir(parents=True, exist_ok=True)
        print(f"A/B remastering {len(AB_SAMPLES)} extreme clips -> {out_dir}")
        for rel in AB_SAMPLES:
            src = RES_ROOT / rel
            dst = out_dir / rel.replace("/", "__")
            res = process_one(src, dst, is_voice=True)
            print(
                f"  {rel:22s}  {res['before_i']:6.2f} -> {res['after_i']:6.2f} LUFS  "
                f"TP {res['before_tp']:6.2f} -> {res['after_tp']:6.2f} dBTP  "
                f"LRA {res['before_lra']:5.2f} -> {res['after_lra']:5.2f}  dur={res['dur']:.1f}s  [{dst.name}]"
            )
        return 0

    print(f"Batch remastering {len(voices)} voices (-16 LUFS mono 96k) + {len(music)} music/SFX (-18 LUFS stereo 160k)...")
    jobs = [(p, p, True) for p in voices] + [(p, p, False) for p in music]
    results: list[dict] = []
    errors: list[str] = []
    with concurrent.futures.ThreadPoolExecutor(max_workers=args.workers) as ex:
        futs = {ex.submit(process_one, src, dst, is_v): src for src, dst, is_v in jobs}
        done = 0
        for fut in concurrent.futures.as_completed(futs):
            done += 1
            src = futs[fut]
            try:
                results.append(fut.result())
            except Exception as exc:
                errors.append(f"{src.relative_to(RES_ROOT)}: {exc}")
            if done % 50 == 0 or done == len(jobs):
                print(f"  Progress: {done}/{len(jobs)} (errors={len(errors)})", flush=True)

    if errors:
        print("ERRORS:")
        for e in errors:
            print("  " + e)
        return 1

    vs = [r for r in results if r["kind"] == "voice"]
    ms = [r for r in results if r["kind"] == "music"]
    vi_vals = sorted(r["after_i"] for r in vs)
    mi_vals = sorted(r["after_i"] for r in ms)
    v_clip = [r for r in vs if r["after_tp"] > -1.0]
    m_clip = [r for r in ms if r["after_tp"] > -1.0]
    v_off = [r for r in vs if abs(r["after_i"] - VOICE_TARGET_I) > 1.0]
    m_off = [r for r in ms if abs(r["after_i"] - MUSIC_TARGET_I) > 1.0]

    print(f"VOICES ({len(vs)}): I=[{vi_vals[0]:.2f} .. {vi_vals[-1]:.2f}] LUFS, med={vi_vals[len(vi_vals)//2]:.2f}, spread={vi_vals[-1]-vi_vals[0]:.2f} LU, TP>-1.0={len(v_clip)}, |I+16|>1.0={len(v_off)}")
    print(f"MUSIC  ({len(ms)}): I=[{mi_vals[0]:.2f} .. {mi_vals[-1]:.2f}] LUFS, med={mi_vals[len(mi_vals)//2]:.2f}, spread={mi_vals[-1]-mi_vals[0]:.2f} LU, TP>-1.0={len(m_clip)}, |I+18|>1.0={len(m_off)}")
    report_path = Path(os.environ.get("TEMP", tempfile.gettempdir())) / "vatan_remaster_report.json"
    report_path.write_text(json.dumps(results, indent=2), encoding="utf-8")
    print(f"Report saved: {report_path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
