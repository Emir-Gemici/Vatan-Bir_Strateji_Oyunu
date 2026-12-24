#!/usr/bin/env python3
"""
VATAN SessionStart Hook — Kalıcı 3 Ajanlı AAA Stüdyo Başlatıcı.
Yeni CLI oturumu, yeniden başlatma veya kota sıfırlaması sonrasında proje durumunu,
korunan anı dallarını ve kalıcı 3 uzman ajanı otomatik olarak oturuma yükler.
"""
import json
import pathlib
import subprocess
import sys


def git_out(repo: pathlib.Path, *args: str) -> str:
    try:
        res = subprocess.run(
            ["git", "-C", str(repo), *args],
            capture_output=True,
            text=True,
            timeout=4,
            encoding="utf-8",
            errors="replace",
        )
        return res.stdout.strip() if res.returncode == 0 else "bilinmiyor"
    except Exception:
        return "bilinmiyor"


def main() -> None:
    try:
        _ = sys.stdin.read()
    except Exception:
        pass

    repo = pathlib.Path(r"O:\Vatan\_diger_kaynaklar\GitHub_Clone")
    if not repo.exists():
        # Relative fallback when running directly inside cloned repo
        here = pathlib.Path(__file__).resolve().parent.parent.parent
        if (here / ".git").exists():
            repo = here

    branch = git_out(repo, "branch", "--show-current")
    memorial = git_out(repo, "rev-parse", "--short", "orijinal-v3")
    dirty_lines = [ln for ln in git_out(repo, "status", "--short").splitlines() if ln.strip()]
    scenario_dir = repo / "src" / "main" / "resources" / "scenarios"
    voice_dir = repo / "src" / "main" / "resources" / "voice"
    scenario_count = len(list(scenario_dir.glob("*.json"))) if scenario_dir.exists() else 0
    voice_count = len(list(voice_dir.rglob("*.mp3"))) if voice_dir.exists() else 0

    msg = (
        "[VATAN Kalıcı Stüdyo Ajanları Aktif] "
        f"Depo: {repo} | Dal: {branch} | Anı Dalı (orijinal-v3): {memorial} (dokunulmaz) | "
        f"Kaydedilmemiş değişiklik: {len(dirty_lines)} | "
        f"JSON Senaryo: {scenario_count} | Yeni Bölüm Seslendirme MP3: {voice_count}. "
        "Aktif Skill'ler: vatan-denetci-ajan (tarih/coğrafya/mantık/parametre denetimi), "
        "vatan-senaryo-yazari-ajani (Ch3/Ch5 stili & gerçek tarih senaryoları), "
        "vatan-seslendirme-ajani (karakter bazlı duygusal seslendirme & mastering), "
        "vatan-yazilim-denetcisi (mimari/JavaFX/performans/bellek/CI/güvenlik denetimi). "
        "Kural: AGENTS.md yönergelerine uy, JDK 21 ($env:USERPROFILE\\.jdks\\ms-21.0.11) ile "
        "`.\\mvnw.cmd -B test` yeşil olmadan görevi kapatma."
    )

    payload = {
        "injectSteps": [
            {
                "systemMessage": {
                    "systemMessage": msg
                }
            }
        ]
    }
    sys.stdout.write(json.dumps(payload, ensure_ascii=False))


if __name__ == "__main__":
    main()
