package com.vatan.ui.fx;

import com.vatan.ui.UiI18n;
import com.vatan.ui.model.DisplayPreset;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

/**
 * First extracted UI responsibility from {@link VatanFxApplication} (M2-E / T6):
 * owns modal overlay presentation, backdrop dismissal state, optional return callback,
 * deterministic focus save/restore, and the Credits card builder.
 */
public final class ModalOverlayController {

    public record CreditsContent(String title, String body, String closeLabel, double maxW, double maxH) {
    }

    /**
     * Pure JDK headless-testable state machine tracking modal open/close, backdrop
     * dismissal, return callback priority, timer pause/resume balance, and focus token.
     */
    public static final class FocusReturnState {
        private boolean open;
        private boolean backdropDismissable = true;
        private boolean hasReturnCallback;
        private String savedFocusToken = "";
        private String activeFocusToken = "";
        private int openCount;
        private int closeCount;
        private int pauseCount;
        private int resumeCount;

        public void open(boolean dismissable, String previousFocusToken) {
            if (!open) {
                savedFocusToken = previousFocusToken == null ? "" : previousFocusToken;
                pauseCount++;
            }
            open = true;
            backdropDismissable = dismissable;
            activeFocusToken = "modal";
            openCount++;
        }

        public void setReturnCallbackPresent(boolean present) {
            this.hasReturnCallback = present;
        }

        public boolean hasReturnCallback() {
            return hasReturnCallback;
        }

        public boolean dismiss(boolean flowchartVisible) {
            if (hasReturnCallback) {
                hasReturnCallback = false;
                return true; // Caller executed return callback
            }
            close(flowchartVisible);
            return false;
        }

        public void close(boolean flowchartVisible) {
            if (open) {
                resumeCount += flowchartVisible ? 0 : 1;
                activeFocusToken = savedFocusToken;
                savedFocusToken = "";
                closeCount++;
            }
            open = false;
            backdropDismissable = true;
        }

        public boolean isOpen() { return open; }
        public boolean isBackdropDismissable() { return backdropDismissable; }
        public String getSavedFocusToken() { return savedFocusToken; }
        public String getActiveFocusToken() { return activeFocusToken; }
        public int getOpenCount() { return openCount; }
        public int getCloseCount() { return closeCount; }
        public int getPauseCount() { return pauseCount; }
        public int getResumeCount() { return resumeCount; }
    }

    private final StackPane modalLayer;
    private final FocusReturnState state = new FocusReturnState();
    private Runnable pendingReturn;
    private Node previousFocusOwner;

    public ModalOverlayController(StackPane modalLayer) {
        this.modalLayer = modalLayer;
    }

    public static double[] computeCardSize(double maxW, double maxH, double sceneW, double sceneH) {
        return DisplayPreset.clampModalSize(maxW, maxH, sceneW, sceneH);
    }

    public static CreditsContent creditsContent(boolean english) {
        String title = english ? "VATAN — DEVELOPMENT TEAM" : "VATAN — YAPIM EKİBİ";
        String body = english
                ? "Project Lead, Lead Programmer & Game Design\nYunus Emir Gemici\n\n" +
                        "Writing & Narrative\nEmir Yiğit Ünleyen  •  Kaan Öztürk\n\n" +
                        "Voice Cast\nYunus Emir Gemici  •  Emir Yiğit Ünleyen  •  Yahya Dayıoğlu\n" +
                        "Yunus Emre Mergen  •  Barış Eroğlu  •  Eren Dede  •  Kaan Öztürk\n\n" +
                        "Special Thanks\nLegendary Commander Osman Pamukoğlu  •  Turkish Armed Forces\n\n" +
                        "Geographic Data Sources: NASA SRTM / GEBCO (Mapzen Terrarium) & Natural Earth (1:50m / 1:10m)\n" +
                        "Ch1 Illustrative Plates (Lala Cafer Pasha, Amasya Valley): CC BY 4.0 • AI-assisted pre-production (OpenAI image_gen)\n" +
                        "Original pre-AI build is preserved on branch 'orijinal-v3' and tag 'v3.0-orijinal'."
                : "Proje Yöneticisi, Baş Yazılımcı & Oyun Tasarımı\nYunus Emir Gemici\n\n" +
                        "Senaryo ve Kurgu\nEmir Yiğit Ünleyen  •  Kaan Öztürk\n\n" +
                        "Seslendirme Kadrosu\nYunus Emir Gemici  •  Emir Yiğit Ünleyen  •  Yahya Dayıoğlu\n" +
                        "Yunus Emre Mergen  •  Barış Eroğlu  •  Eren Dede  •  Kaan Öztürk\n\n" +
                        "Özel Teşekkürler\nEfsane Komutan Osman Pamukoğlu  •  Şanlı Türk Silahlı Kuvvetleri\n\n" +
                        "Coğrafi Veri Kaynakları: NASA SRTM / GEBCO (Mapzen Terrarium) & Natural Earth (1:50m / 1:10m)\n" +
                        "Ch1 Temsili Görselleri (Lala Cafer Paşa, Amasya Vadisi): CC BY 4.0 • AI destekli ön üretim (OpenAI image_gen)\n" +
                        "Orijinal AI öncesi sürüm 'orijinal-v3' dalında ve 'v3.0-orijinal' etiketinde korunmaktadır.";
        return new CreditsContent(title, body, english ? "Close" : "Kapat", 600, 520);
    }

    public VBox buildCreditsCard(Runnable onClose) {
        CreditsContent c = creditsContent(UiI18n.isEnglish());
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        Label h = new Label(c.title());
        h.getStyleClass().add("event-title");
        Label body = new Label(c.body());
        body.getStyleClass().add("event-text");
        body.setTextAlignment(TextAlignment.CENTER);
        body.setWrapText(true);
        Button close = new Button(c.closeLabel());
        close.getStyleClass().add("continue-btn");
        close.setOnAction(e -> {
            if (onClose != null) onClose.run();
        });
        card.getChildren().addAll(h, body, close);
        return card;
    }

    public void open(VBox card, double maxW, double maxH, boolean dismissable, Scene scene, Runnable onPauseTimer) {
        if (!state.isOpen()) {
            previousFocusOwner = scene != null ? scene.getFocusOwner() : null;
        }
        String token = previousFocusOwner != null ? previousFocusOwner.getClass().getSimpleName() : "";
        state.open(dismissable, token);

        card.getStyleClass().add("modal-card");
        double scW = scene != null && scene.getWidth() > 0 ? scene.getWidth() : 1280.0;
        double scH = scene != null && scene.getHeight() > 0 ? scene.getHeight() : 720.0;
        double[] cap = computeCardSize(maxW, maxH, scW, scH);
        boolean hasGrowChild = false;
        for (Node n : card.getChildren()) {
            if (VBox.getVgrow(n) == Priority.ALWAYS) {
                hasGrowChild = true;
                break;
            }
        }
        card.setPrefWidth(cap[0]);
        card.setMaxWidth(cap[0]);
        card.setPrefHeight(Region.USE_COMPUTED_SIZE);
        card.setMaxHeight(hasGrowChild ? cap[1] : Region.USE_PREF_SIZE);
        StackPane.setAlignment(card, Pos.CENTER);
        card.setOnMouseClicked(javafx.event.Event::consume);
        modalLayer.getChildren().setAll(card);
        modalLayer.setVisible(true);
        if (onPauseTimer != null) onPauseTimer.run();

        Node focusTarget = findFirstFocusableButton(card);
        if (focusTarget != null) {
            Platform.runLater(focusTarget::requestFocus);
        }
    }

    public void setPendingReturn(Runnable callback) {
        this.pendingReturn = callback;
        state.setReturnCallbackPresent(callback != null);
    }

    public Runnable takePendingReturn() {
        Runnable ret = this.pendingReturn;
        this.pendingReturn = null;
        state.setReturnCallbackPresent(false);
        return ret;
    }

    public void clearPendingReturn() {
        this.pendingReturn = null;
        state.setReturnCallbackPresent(false);
    }

    public boolean isBackdropDismissable() {
        return state.isBackdropDismissable();
    }

    public boolean isVisible() {
        return modalLayer != null && modalLayer.isVisible();
    }

    public void dismiss(boolean flowchartVisible, Runnable onResumeTimer) {
        Runnable ret = takePendingReturn();
        if (ret != null) {
            ret.run();
        } else {
            close(flowchartVisible, onResumeTimer);
        }
    }

    public void close(boolean flowchartVisible, Runnable onResumeTimer) {
        state.close(flowchartVisible);
        modalLayer.setVisible(false);
        modalLayer.getChildren().clear();
        if (onResumeTimer != null && !flowchartVisible) {
            onResumeTimer.run();
        }
        Node restore = previousFocusOwner;
        previousFocusOwner = null;
        if (restore != null && restore.getScene() != null && restore.getScene().getWindow() != null
                && restore.getScene().getWindow().isShowing() && !restore.isDisabled()) {
            Platform.runLater(restore::requestFocus);
        }
    }

    private static Node findFirstFocusableButton(Node root) {
        if (root instanceof Button b && !b.isDisabled() && b.isVisible()) {
            return b;
        }
        if (root instanceof javafx.scene.Parent p) {
            for (Node child : p.getChildrenUnmodifiable()) {
                Node hit = findFirstFocusableButton(child);
                if (hit != null) return hit;
            }
        }
        return null;
    }
}
