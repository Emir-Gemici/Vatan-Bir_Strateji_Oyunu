package com.vatan.audit;

import com.vatan.ui.fx.FxGameUI;
import com.vatan.ui.fx.ModalOverlayController;
import com.vatan.ui.model.HudSnapshot;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * M2-E regression & equivalence suite (T6): verifies the first extracted JavaFX
 * responsibility (ModalOverlayController), idempotent shutdown, task cancellation,
 * and removal of user-affecting silent catch blocks.
 */
class M2EJavaFxLifecycleAndModalEquivalenceTest {

    @Test
    void modalOverlayStateMachineOpenFocusReturnAndBackdropRules() {
        ModalOverlayController.FocusReturnState s = new ModalOverlayController.FocusReturnState();
        assertFalse(s.isOpen());
        assertTrue(s.isBackdropDismissable());

        // Open non-dismissable ending modal saving previous HUD focus
        s.open(false, "FlowchartButton");
        assertTrue(s.isOpen());
        assertFalse(s.isBackdropDismissable());
        assertEquals("FlowchartButton", s.getSavedFocusToken());
        assertEquals("modal", s.getActiveFocusToken());
        assertEquals(1, s.getPauseCount());

        // Nested modal open must NOT overwrite the original saved focus token or double-pause
        s.open(true, "ModalButton");
        assertEquals("FlowchartButton", s.getSavedFocusToken());
        assertEquals(1, s.getPauseCount());
        assertTrue(s.isBackdropDismissable());

        // Return callback takes precedence on dismiss
        s.setReturnCallbackPresent(true);
        assertTrue(s.dismiss(false));
        assertFalse(s.hasReturnCallback());
        assertTrue(s.isOpen(), "Return callback owns the next transition");

        // Close restores focus token, clears saved reference, resets dismissable, resumes timer
        s.close(false);
        assertFalse(s.isOpen());
        assertTrue(s.isBackdropDismissable());
        assertEquals("", s.getSavedFocusToken());
        assertEquals("FlowchartButton", s.getActiveFocusToken());
        assertEquals(1, s.getResumeCount());

        // Closing while flowchart is visible must NOT resume crisis timer
        s.open(true, "NodeBtn");
        s.close(true);
        assertEquals(1, s.getResumeCount());
    }

    @Test
    void creditsModalContentEquivalenceTrAndEn() {
        ModalOverlayController.CreditsContent tr = ModalOverlayController.creditsContent(false);
        ModalOverlayController.CreditsContent en = ModalOverlayController.creditsContent(true);

        assertEquals("VATAN — YAPIM EKİBİ", tr.title());
        assertEquals("VATAN — DEVELOPMENT TEAM", en.title());
        assertNotEquals(tr.title(), en.title());
        assertNotEquals(tr.body(), en.body());
        assertTrue(en.body().contains("Project Lead"));
        assertTrue(en.body().contains("Yunus Emir Gemici"));
        assertTrue(en.body().contains("orijinal-v3"));
        assertTrue(en.body().contains("NASA SRTM"));
        assertEquals("Kapat", tr.closeLabel());
        assertEquals("Close", en.closeLabel());
        assertEquals(600.0, tr.maxW());
        assertEquals(520.0, tr.maxH());
        assertTrue(tr.body().contains("Yunus Emir Gemici"));
        assertTrue(tr.body().contains("orijinal-v3"));
        assertTrue(tr.body().contains("NASA SRTM"));

        double[] cap720 = ModalOverlayController.computeCardSize(tr.maxW(), tr.maxH(), 1280, 720);
        double[] cap1080 = ModalOverlayController.computeCardSize(tr.maxW(), tr.maxH(), 1920, 1080);
        double[] cap1600 = ModalOverlayController.computeCardSize(tr.maxW(), tr.maxH(), 2560, 1600);
        assertTrue(cap720[0] > 0 && cap720[0] <= 1280 && cap720[1] > 0 && cap720[1] <= 720);
        assertTrue(cap1080[0] > 0 && cap1080[0] <= 1920 && cap1080[1] > 0 && cap1080[1] <= 1080);
        assertTrue(cap1600[0] > 0 && cap1600[0] <= 2560 && cap1600[1] > 0 && cap1600[1] <= 1600);
    }

    @Test
    void fxGameUiAbortCancelsPendingTasksCleanly() throws Exception {
        FxGameUI ui = new FxGameUI(new FxGameUI.Listener() {
            @Override public void onEvent(String t, String s, String tx, String[] c) {}
            @Override public void onChoiceRequested(int min, int max, CompletableFuture<Integer> future) {}
            @Override public void onContinueRequested(String prompt, CompletableFuture<Void> future) {}
            @Override public void onOutcome(String title, String text) {}
            @Override public void onError(String message) {}
            @Override public void onHudSnapshot(HudSnapshot snapshot) {}
        });
        AtomicReference<Throwable> thrown = new AtomicReference<>();
        Thread waiter = new Thread(() -> {
            try {
                ui.awaitChoice(1, 3);
            } catch (Throwable t) {
                thrown.set(t);
            }
        }, "m2e-abort-waiter");
        waiter.start();
        Thread.sleep(50);
        ui.abort();
        waiter.join(2000);
        assertFalse(waiter.isAlive(), "Waiter thread must terminate on abort");
        assertTrue(ui.isAborted());
        assertThrows(FxGameUI.GameAbortedException.class, () -> ui.awaitChoice(1, 2));
        assertThrows(FxGameUI.GameAbortedException.class, () -> ui.awaitContinue("devam"));
    }

    @Test
    void vatanFxShutdownAndSilentCatchRegressionGuard() throws IOException {
        String fx = Files.readString(Path.of("src/main/java/com/vatan/ui/fx/VatanFxApplication.java"), StandardCharsets.UTF_8);
        String sm = Files.readString(Path.of("src/main/java/com/vatan/save/SaveManager.java"), StandardCharsets.UTF_8);

        assertTrue(fx.contains("modalController = new ModalOverlayController(modalLayer);"));
        assertTrue(fx.contains("modalController.open("));
        assertTrue(fx.contains("modalController.dismiss("));
        assertTrue(fx.contains("modalController.close("));
        assertTrue(fx.contains("modalController.buildCreditsCard(this::closeModal)"));

        assertTrue(fx.contains("resourcesShutDown.compareAndSet(false, true)"));
        assertTrue(fx.contains("st.setOnCloseRequest(ev -> {\n            shutdownAllResources();")
                || fx.contains("st.setOnCloseRequest(ev -> {\r\n            shutdownAllResources();"));
        assertTrue(fx.contains("pendingChoice.completeExceptionally(new FxGameUI.GameAbortedException());"));

        assertTrue(fx.contains("Soak save/load kontrolü başarısız:"));
        assertTrue(fx.contains("Yerel oynanış metriği yazılamadı:"));
        assertFalse(fx.contains("catch (InterruptedException ignored) { }"));
        assertTrue(sm.contains("Kayıt klasörü listelenemedi ("));
    }
}
