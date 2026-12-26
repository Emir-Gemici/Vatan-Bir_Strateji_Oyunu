# VATAN v7 — GÖREV M2-E Raporu (Kaynak Kapanışı, Sessiz Hata ve İlk Sorumluluk Ayrımı — `T6`)

- **Dal / Taban:** `v7 @ 93efb20` (yerel commit; push/etiket/yayın yok).
- **Kırmızı çizgiler:** Ch3/Ch5, JSON senaryo/i18n, ses, `pom.xml`, `.gitignore`, Codex `final/` ana belgeleri ve `%USERPROFILE%\.vatan` **dokunulmadı**.

## 1. İlk Küçük Sorumluluk Ayrımı (`YOL_HARITASI.md` M2 adım 4)
- **Yeni:** [ModalOverlayController.java](../../src/main/java/com/vatan/ui/fx/ModalOverlayController.java) (`231` satır, `<=1500`).
  - `VatanFxApplication`'dan modal açılış/kapanış, backdrop kilit durumu, dönüş callback'i, belirlenimci odak kaydetme/geri yükleme ve `Credits` kartı oluşturma sorumluluğunu ayırır.
  - Saf JDK `FocusReturnState` durum makinesi ve `creditsContent(boolean)` ile başsız JUnit 5 test edilebilirliği eklendi.
  - `VatanFxApplication.java` **`6530 → 6498`** satıra (`-32` net) indi (`+55 / -87`).

## 2. Kaynak Kapanışı, Görev İptali ve Sessiz Hata (`catch`) Temizliği
- **Tekil/idempotent kapanış:** `VatanFxApplication.shutdownAllResources()` (`resourcesShutDown.compareAndSet(false, true)`) `stop()`, `setOnCloseRequest`, `autoClose` ve `probeHost.finishAndExit()` tarafından ortak kullanılır.
- **Görev iptali:** `stopActiveGame()` artık `activeContinueFuture` yanında **`activeChoiceFuture`** bekleyen görevini de `GameAbortedException` ile iptal eder.
- **Sessiz hata envanteri ([silent_catch_audit.md](../kanit/M2/E/silent_catch_audit.md), [silent_catch_audit.json](../kanit/M2/E/silent_catch_audit.json)):**
  - `src/main/java` boş/yorum-only `catch`: **`60 → 54`** (`6` kritik blok giderildi):
    1. `VatanFxApplication` (`vatan-screenshot`, `vatan-screen-probe`, `vatan-auto-close`): `InterruptedException` artık `Thread.currentThread().interrupt(); return;` çağırır.
    2. `VatanFxApplication` soak save/load ve `LocalPlaytestMetrics.writeSession`: hatalar artık `System.err`'ye yazılır.
    3. [SaveManager.java](../../src/main/java/com/vatan/save/SaveManager.java) `slotlariListele()`: `IOException` artık `System.err`'ye yazılır.
  - Kalan kullanıcıyı etkileyen sessiz `catch`: **`0`** (`52` iyi huylu temizleme/opsiyonel geri dönüş + `2` FX-dışı `LwjglOffscreenRenderer` `InterruptedException` M7'de izlenecek).

## 3. Regresyon ve Eşdeğerlik Testleri
- **Yeni:** [M2EJavaFxLifecycleAndModalEquivalenceTest.java](../../src/test/java/com/vatan/audit/M2EJavaFxLifecycleAndModalEquivalenceTest.java) (`137` satır, `4` test): `FocusReturnState` (açılış/iç içe odak/callback/kapanış/flowchart zamanlayıcısı), TR/EN `Credits` metin ve `720p`/`1080p`/`1600p` boyut eşdeğerliği, canlı `FxGameUI.abort()` görev iptali ve kaynak/sessiz-hata regresyon bekçisi.
- **Koşu kanıtları (JDK 21, yalıtılmış `-Duser.home=$env:TEMP\m2ef_home`):** TR hedefli **`34/34 PASS`** ([mvn_tr_targeted.txt](../kanit/M2/E/mvn_tr_targeted.txt)) · EN hedefli **`34/34 PASS`** ([mvn_en_targeted.txt](../kanit/M2/E/mvn_en_targeted.txt)).

## Bağımsız Doğrulayıcı
- **`@m2-final-verifier`:** **`PASS`** — [verifier_m2_def.md](../kanit/M2/F/verifier_m2_def.md), [isolation_check_m2f.json](../kanit/M2/F/isolation_check_m2f.json) (`ModalOverlayController` odak/kapanış/callback, `shutdownAllResources()`, `activeChoiceFuture` iptali, `54/54` sessiz `catch` eşleşmesi, `userAffectingRemaining=0`).
