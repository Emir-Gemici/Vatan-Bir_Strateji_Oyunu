package com.vatan.save;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.vatan.core.GameVersion;
import com.vatan.core.ChapterMetadataCatalog;
import com.vatan.core.RouteLabelCatalog;
import com.vatan.ui.UiI18n;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

public class SaveManager {
    public static final List<String> DEFAULT_SLOTS = List.of("slot1", "slot2", "slot3", "autosave");

    private final Path saveDir;
    private final ObjectMapper mapper;
    private final boolean chapterOneOnly;

    public SaveManager() {
        this(com.vatan.profile.VatanProfileGuard.resolveVatanDir().resolve("saves"));
    }

    public SaveManager(Path saveDir) {
        this(saveDir, false);
    }

    SaveManager(Path saveDir, boolean restrictToChapterOne) {
        this.saveDir = saveDir;
        this.chapterOneOnly = GameVersion.isDemoBuild() || restrictToChapterOne;
        this.mapper = new ObjectMapper()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public Path getSaveDir() {
        return saveDir;
    }

    /** A broken or foreign autosave must not shadow a usable manual save. */
    public Optional<String> latestDefaultSlot() {
        String best = null;
        long newest = Long.MIN_VALUE;
        for (String slot : DEFAULT_SLOTS) {
            Path path = slotPath(slot);
            if (!Files.isRegularFile(path)) continue;
            try {
                long stamp = Files.getLastModifiedTime(path).toMillis();
                if (stamp >= newest && yukle(slot).isPresent()) {
                    newest = stamp;
                    best = slot;
                }
            } catch (IOException ignored) {
                // A slot may have been removed while the title screen was being refreshed.
            }
        }
        return Optional.ofNullable(best);
    }

    private boolean allows(String chapterId) {
        return !chapterOneOnly || (chapterId != null && "ch1".equalsIgnoreCase(chapterId.trim()));
    }

    public Path slotPath(String slotAdi) {
        String safeName = sanitizeSlotName(slotAdi);
        return saveDir.resolve(safeName + ".json");
    }

    public void kaydet(String slotAdi, SaveData veri) {
        if (veri == null) {
            throw new IllegalArgumentException("Kayıt verisi null olamaz.");
        }
        if (!allows(veri.getChapterId())) throw new IllegalArgumentException("Chapter 1 only");
        String safeName = sanitizeSlotName(slotAdi);
        Path hedef = saveDir.resolve(safeName + ".json");
        if (chapterOneOnly && Files.exists(hedef) && yukle(safeName).isEmpty()) {
            throw new IllegalArgumentException(UiI18n.t("Bu kayıt demo sürümünde değiştirilemez.",
                    "The demo cannot replace this save."));
        }
        Path gecici = null;
        try {
            Files.createDirectories(saveDir);
            veri.stampNow();
            gecici = Files.createTempFile(saveDir, safeName + ".", ".tmp");
            mapper.writeValue(gecici.toFile(), veri);
            try {
                Files.move(gecici, hedef, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(gecici, hedef, StandardCopyOption.REPLACE_EXISTING);
            }
            gecici = null;
        } catch (IOException ex) {
            throw new RuntimeException("Kayıt yazılamadı (" + slotAdi + "): " + ex.getMessage(), ex);
        } finally {
            if (gecici != null) {
                try {
                    Files.deleteIfExists(gecici);
                } catch (IOException ignored) {
                }
            }
        }
    }

    public Optional<SaveData> yukle(String slotAdi) {
        Path dosya = slotPath(slotAdi);
        if (!Files.exists(dosya)) {
            return Optional.empty();
        }
        try {
            SaveData veri = mapper.readValue(dosya.toFile(), SaveData.class);
            if (!isValidSaveData(veri)) {
                return Optional.empty();
            }
            return Optional.of(veri);
        } catch (Exception e) {
            System.err.println("Kayıt dosyası okunamadı (" + slotAdi + "): " + e.getMessage());
            return Optional.empty();
        }
    }

    private boolean isValidSaveData(SaveData veri) {
        if (veri == null || veri.getChapterId() == null || veri.getChapterId().isBlank()
                || !allows(veri.getChapterId())) {
            return false;
        }
        int idx = veri.getCurrentQuestionIndex();
        if (idx < 0) {
            return false;
        }
        String ch = veri.getChapterId().trim().toLowerCase(Locale.ROOT);
        if ("ch1".equals(ch) || "ch2".equals(ch) || "ch4".equals(ch)) {
            return veri.getScenarioState() != null && idx <= 65;
        }
        if ("ch3".equals(ch)) {
            return veri.getCh3State() != null && idx <= 65;
        }
        if ("ch5".equals(ch)) {
            return veri.getCh5State() != null && idx <= 17;
        }
        return false;
    }

    public boolean sil(String slotAdi) {
        if (chapterOneOnly && yukle(slotAdi).isEmpty()) return false;
        try {
            return Files.deleteIfExists(slotPath(slotAdi));
        } catch (IOException e) {
            return false;
        }
    }

    public Path checkpointPath(String chapterId, String nodeId) {
        if (!allows(chapterId)) throw new IllegalArgumentException("Chapter 1 only");
        Path normSave = saveDir.toAbsolutePath().normalize();
        Path parent = normSave.getParent();
        Path base = (parent == null ? normSave.resolve("checkpoints") : parent.resolve("checkpoints")).normalize();
        String safeCh = sanitizeUniqueId(chapterId).toLowerCase(Locale.ROOT);
        String safeNode = sanitizeUniqueId(nodeId);
        Path resolved = base.resolve(safeCh).resolve(safeNode + ".json").normalize();
        if (!resolved.startsWith(base)) {
            throw new IllegalArgumentException("Geçersiz checkpoint yolu: " + chapterId + "/" + nodeId);
        }
        return resolved;
    }

    private String sanitizeUniqueId(String raw) {
        String cleaned = sanitizeSlotName(raw);
        if (cleaned.equals(raw.trim())) {
            return cleaned;
        }
        try {
            byte[] hash = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(raw.trim().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(6);
            for (int i = 0; i < 3; i++) {
                hex.append(String.format(Locale.ROOT, "%02x", hash[i]));
            }
            return cleaned + "_" + hex;
        } catch (Exception e) {
            return cleaned;
        }
    }

    public boolean hasCheckpoint(String chapterId, String nodeId) {
        try {
            return Files.exists(checkpointPath(chapterId, nodeId));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public void saveCheckpoint(String chapterId, String nodeId, SaveData veri) {
        if (veri == null) return;
        if (!allows(chapterId) || !allows(veri.getChapterId())) {
            throw new IllegalArgumentException("Chapter 1 only");
        }
        Path gecici = null;
        try {
            Path hedef = checkpointPath(chapterId, nodeId);
            Path dir = hedef.getParent();
            if (dir != null) Files.createDirectories(dir);
            veri.stampNow();
            gecici = Files.createTempFile(dir == null ? Path.of(".") : dir, "ckpt.", ".tmp");
            mapper.writeValue(gecici.toFile(), veri);
            try {
                Files.move(gecici, hedef, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(gecici, hedef, StandardCopyOption.REPLACE_EXISTING);
            }
            gecici = null;
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("Checkpoint kaydedilemedi (" + chapterId + "/" + nodeId + "): " + ex.getMessage());
        } finally {
            if (gecici != null) {
                try { Files.deleteIfExists(gecici); } catch (IOException ignored) { }
            }
        }
    }

    public Optional<SaveData> loadCheckpoint(String chapterId, String nodeId) {
        try {
            Path dosya = checkpointPath(chapterId, nodeId);
            if (!Files.exists(dosya)) return Optional.empty();
            SaveData veri = mapper.readValue(dosya.toFile(), SaveData.class);
            if (veri == null || veri.getChapterId() == null || !chapterId.equalsIgnoreCase(veri.getChapterId())
                    || !allows(veri.getChapterId())) {
                return Optional.empty();
            }
            return Optional.of(veri);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public List<SlotOzeti> slotlariListele() {
        List<SlotOzeti> ozetler = new ArrayList<>();
        if (!Files.exists(saveDir)) {
            return ozetler;
        }
        try (Stream<Path> stream = Files.list(saveDir)) {
            stream.filter(p -> p.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .forEach(p -> {
                        String fileName = p.getFileName().toString();
                        String slotAdi = fileName.substring(0, fileName.length() - 5);
                        yukle(slotAdi).ifPresent(data -> ozetler.add(new SlotOzeti(
                                slotAdi,
                                data.getChapterId(),
                                data.getChapterTitle(),
                                data.getCurrentQuestionIndex() + 1,
                                data.getSavedAt(),
                                data.getCh3State() != null ? data.getCh3State().getOyunYolu() : ""
                        )));
                    });
        } catch (IOException e) {
            System.err.println("Kayıt klasörü listelenemedi (" + saveDir + "): " + e.getMessage());
        }
        return ozetler;
    }

    private String sanitizeSlotName(String slotAdi) {
        if (slotAdi == null || slotAdi.isBlank()) {
            throw new IllegalArgumentException("Slot adı boş olamaz.");
        }
        String cleaned = slotAdi.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("Geçersiz slot adı: " + slotAdi);
        }
        return cleaned;
    }

    public record SlotOzeti(
            String slotAdi,
            String chapterId,
            String chapterTitle,
            int turNo,
            String savedAt,
            String oyunYolu
    ) {
        public String displayLine() {
            String title = ChapterMetadataCatalog.all().stream().filter(c -> c.id().equalsIgnoreCase(chapterId))
                    .map(ChapterMetadataCatalog.ChapterMeta::title).findFirst().orElse(chapterTitle);
            String route = oyunYolu == null || oyunYolu.isBlank() ? "" : " · " + RouteLabelCatalog.format(oyunYolu);
            String stamp = savedAt == null || savedAt.isBlank() ? "" : "  (" + savedAt + ")";
            return "[" + slotAdi + "] " + title + UiI18n.t(" · Tur ", " · Turn ") + turNo + route + stamp;
        }
    }
}
