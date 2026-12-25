package com.vatan.ui.fx;

import com.vatan.gameplay.FlowchartModel;
import com.vatan.profile.ProfileManager;
import com.vatan.ui.UiI18n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.CubicCurve;

import java.util.*;

/**
 * Detroit: Become Human esintili etkileşimli Karar Akış Şeması (Flowchart) ekranı.
 * Altın çizgi: bu oturumda izlenen yol • Turkuaz: önceki keşif • Kesik gri: keşfedilmemiş '?' dalı.
 * TR / EN dilleri dinamik olarak UiI18n üzerinden sunulur.
 */
public class DecisionFlowchartView extends BorderPane {
    private static final double COL_W = 209;
    private static final double ROW_H = 74;
    private static final double NODE_W = 163;
    private static final double NODE_H = 54;
    private static final double PAD_X = 16;
    private static final double PAD_Y = 34;

    private final ProfileManager profileManager;
    private final Runnable onClose;
    private final java.util.function.BiPredicate<String, String> hasCheckpoint;
    private final java.util.function.BiConsumer<String, String> onReplayCheckpoint;
    private final Label badgeLbl = new Label();
    private final Label titleLbl = new Label();
    private final Label progressLbl = new Label();
    private final ProgressBar progressBar = new ProgressBar(0);
    private final ScrollPane scrollPane = new ScrollPane();
    private final Pane canvasPane = new Pane();
    private final Group zoomGroup = new Group();
    private double zoomLevel = 1.0;
    private final Label zoomLbl = new Label("100%");
    private final VBox inspectorPane = new VBox(8);
    private final Label inspectorTitle = new Label();
    private final Label inspectorBody = new Label();
    private final Label inspectorBadge = new Label();
    private final Button replayCheckpointBtn = new Button();
    private final Button closeBtn = new Button();
    private final Label legendRunLbl = new Label();
    private final Label legendDiscLbl = new Label();
    private final Label legendLockedLbl = new Label();
    private String inspectedNodeId;
    private String activeChapterId = "ch1";
    private Map<String, Set<String>> runNodesByChapter = Map.of();
    private boolean demoMode = false;
    private final List<Button> chapterTabs = new ArrayList<>();

    public void setDemoMode(boolean demo) {
        this.demoMode = demo;
        for (Button b : chapterTabs) {
            boolean locked = demo && !"Ch1".equals(b.getText());
            b.setDisable(locked);
            if (locked) {
                b.setTooltip(new Tooltip(UiI18n.t("Tam sürümde açılır (Demo: yalnızca Chapter 1)", "Available in full version (Demo: Chapter 1 only)")));
            }
        }
    }

    public DecisionFlowchartView(ProfileManager profileManager, Runnable onClose) {
        this(profileManager, onClose, (ch, node) -> false, null);
    }

    public DecisionFlowchartView(ProfileManager profileManager,
                                 Runnable onClose,
                                 java.util.function.BiPredicate<String, String> hasCheckpoint,
                                 java.util.function.BiConsumer<String, String> onReplayCheckpoint) {
        this.profileManager = profileManager;
        this.onClose = onClose;
        this.hasCheckpoint = hasCheckpoint == null ? (ch, node) -> false : hasCheckpoint;
        this.onReplayCheckpoint = onReplayCheckpoint;
        getStyleClass().add("modal-card");
        setStyle("-fx-background-color: rgba(10, 12, 16, 0.98); -fx-padding: 0;");

        // Top Bar
        HBox top = new HBox(10);
        top.getStyleClass().add("atlas-bar");
        top.setAlignment(Pos.CENTER_LEFT);
        badgeLbl.getStyleClass().add("era-badge");
        top.getChildren().add(badgeLbl);

        String[][] chs = {{"ch1", "Ch1"}, {"ch2", "Ch2"}, {"ch3", "Ch3"}, {"ch4", "Ch4"}, {"ch5", "Ch5"}};
        for (String[] c : chs) {
            Button b = new Button(c[1]);
            b.getStyleClass().add("toolbar-btn");
            b.setOnAction(e -> {
                if (demoMode && !"ch1".equals(c[0])) return;
                UiSoundEffects.playSealClick();
                loadChapter(c[0], runNodesByChapter);
            });
            chapterTabs.add(b);
            top.getChildren().add(b);
        }

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Button zOut = new Button("−");
        zOut.getStyleClass().add("toolbar-btn");
        zOut.setOnAction(e -> setZoom(zoomLevel - 0.15));
        zoomLbl.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 11px; -fx-font-weight: bold; -fx-min-width: 38; -fx-alignment: center;");
        Button zIn = new Button("+");
        zIn.getStyleClass().add("toolbar-btn");
        zIn.setOnAction(e -> setZoom(zoomLevel + 0.15));
        zoomLbl.setOnMouseClicked(e -> setZoom(1.0));
        progressBar.setPrefWidth(130);
        progressBar.setPrefHeight(8);
        progressBar.setStyle("-fx-accent: #56c5e8;");
        progressLbl.setStyle("-fx-text-fill: #8ecae6; -fx-font-size: 11.5px; -fx-font-weight: bold;");

        closeBtn.getStyleClass().add("continue-btn");
        closeBtn.setOnAction(e -> onClose.run());
        top.getChildren().addAll(sp, zOut, zoomLbl, zIn, progressLbl, progressBar, closeBtn);
        setTop(top);

        // Center scrollable flowchart with zoomable wrapper
        scrollPane.setPannable(true);
        scrollPane.setFitToWidth(false);
        scrollPane.setFitToHeight(false);
        canvasPane.setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
        canvasPane.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        zoomGroup.getChildren().add(canvasPane);
        StackPane zoomHolder = new StackPane(zoomGroup);
        zoomHolder.setPadding(new Insets(16));
        zoomHolder.setStyle("-fx-background-color: #0a0c10;");
        scrollPane.setContent(zoomHolder);
        scrollPane.addEventFilter(javafx.scene.input.ScrollEvent.SCROLL, ev -> {
            if (ev.isControlDown()) {
                setZoom(zoomLevel + (ev.getDeltaY() > 0 ? 0.12 : -0.12));
                ev.consume();
            }
        });
        canvasPane.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 75%, #161b24, #0a0c10);");
        setCenter(scrollPane);

        // Right Detroit-style Node Inspector Drawer
        inspectorPane.getStyleClass().add("flow-inspector");
        inspectorPane.setPrefWidth(300);
        inspectorPane.setMinWidth(260);
        inspectorPane.setMaxWidth(320);
        inspectorBadge.getStyleClass().add("era-badge");
        inspectorTitle.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 13.5px; -fx-font-weight: bold;");
        inspectorTitle.setWrapText(true);
        inspectorBody.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 11.8px; -fx-line-spacing: 3px;");
        inspectorBody.setWrapText(true);
        ScrollPane inspectorScroll = new ScrollPane(inspectorBody);
        inspectorScroll.setFitToWidth(true);
        inspectorScroll.getStyleClass().add("transparent-scroll");
        VBox.setVgrow(inspectorScroll, Priority.ALWAYS);
        replayCheckpointBtn.getStyleClass().add("continue-btn");
        replayCheckpointBtn.setMaxWidth(Double.MAX_VALUE);
        replayCheckpointBtn.setVisible(false);
        replayCheckpointBtn.setManaged(false);
        replayCheckpointBtn.setOnAction(e -> {
            if (this.onReplayCheckpoint != null && inspectedNodeId != null) {
                UiSoundEffects.playDecisionConfirm();
                this.onReplayCheckpoint.accept(activeChapterId, inspectedNodeId);
            }
        });
        inspectorPane.getChildren().addAll(inspectorBadge, inspectorTitle, new Separator(), inspectorScroll, replayCheckpointBtn);
        setRight(inspectorPane);

        // Bottom Legend
        HBox legend = new HBox(18);
        legend.setPadding(new Insets(8, 18, 10, 18));
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.setStyle("-fx-background-color: rgba(14, 17, 22, 0.96); -fx-border-color: rgba(212, 168, 67, 0.4) transparent transparent transparent; -fx-border-width: 1 0 0 0;");
        titleLbl.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        Region lsp = new Region();
        HBox.setHgrow(lsp, Priority.ALWAYS);
        styleLegendChip(legendRunLbl, "#f6dc93");
        styleLegendChip(legendDiscLbl, "#56c5e8");
        styleLegendChip(legendLockedLbl, "#b5c4d8");
        legend.getChildren().addAll(titleLbl, lsp, legendRunLbl, legendDiscLbl, legendLockedLbl);
        setBottom(legend);

        applyLocalizedChrome();
    }

    private void applyLocalizedChrome() {
        badgeLbl.setText(UiI18n.t("KARAR AKIŞ ŞEMASI", "DECISION FLOWCHART"));
        closeBtn.setText(UiI18n.t("Kapat", "Close"));
        zoomLbl.setTooltip(new Tooltip(UiI18n.t("Sıfırlamak için tıklayın (Ctrl+Tekerlek)", "Click to reset (Ctrl+Wheel)")));
        inspectorBadge.setText(UiI18n.t("DETAY", "DETAILS"));
        inspectorTitle.setText(UiI18n.t("Düğüm İnceleyici", "Node Inspector"));
        inspectorBody.setText(UiI18n.t(
                "Ayrıntıları görmek için şemadaki herhangi bir düğüme tıklayın.",
                "Click any node in the flowchart to inspect its details."));
        replayCheckpointBtn.setText(UiI18n.t("Bu Karardan Yeniden Oyna", "Replay From This Decision"));
        legendRunLbl.setText(UiI18n.t("● Bu Oturum", "● This Run"));
        legendDiscLbl.setText(UiI18n.t("● Önceki Keşif", "● Previously Discovered"));
        legendLockedLbl.setText(UiI18n.t("◌ Keşfedilmemiş (?)", "◌ Undiscovered (?)"));
        if (demoMode) setDemoMode(true);
    }

    private void styleLegendChip(Label l, String color) {
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px; -fx-font-weight: bold;");
    }

    public void closeChart() { onClose.run(); }

    public void setZoom(double next) {
        this.zoomLevel = Math.max(0.55, Math.min(1.65, next));
        canvasPane.setScaleX(this.zoomLevel);
        canvasPane.setScaleY(this.zoomLevel);
        zoomLbl.setText(Math.round(this.zoomLevel * 100) + "%");
    }

    public void loadChapter(String chapterId, Map<String, Set<String>> activeRunNodes) {
        applyLocalizedChrome();
        this.activeChapterId = chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT);
        this.runNodesByChapter = activeRunNodes == null ? Map.of() : activeRunNodes;
        Set<String> runSet = this.runNodesByChapter.getOrDefault(this.activeChapterId, Set.of());
        Set<String> discNodes = profileManager.discoveredNodesFor(this.activeChapterId);
        Set<String> discEnds = profileManager.discoveredEndingsFor(this.activeChapterId);

        FlowchartModel.FlowchartGraph graph = FlowchartModel.build(this.activeChapterId, discNodes, discEnds, runSet);
        titleLbl.setText(graph.chapterTitle() + "  —  " + graph.discoveredCount() + "/" + graph.totalDiscoverable()
                + UiI18n.t(" Düğüm", " Nodes"));
        progressLbl.setText(UiI18n.t("Keşif: %", "Discovered: ") + graph.completionPercent() + (UiI18n.isEnglish() ? "%" : ""));
        progressBar.setProgress(graph.completionPercent() / 100.0);

        canvasPane.getChildren().clear();
        Group edgeLayer = new Group();
        Group nodeLayer = new Group();
        Map<String, double[]> centers = new HashMap<>();
        int maxCol = 0;
        int maxRow = 0;

        for (FlowchartModel.FlowNode n : graph.nodes()) {
            maxCol = Math.max(maxCol, n.column());
            maxRow = Math.max(maxRow, n.row());
            double x = PAD_X + n.column() * COL_W;
            double y = PAD_Y + n.row() * ROW_H;
            centers.put(n.id(), new double[]{x + NODE_W * 0.5, y + NODE_H * 0.5});
        }

        for (FlowchartModel.FlowEdge e : graph.edges()) {
            double[] a = centers.get(e.fromId());
            double[] b = centers.get(e.toId());
            if (a == null || b == null) continue;
            double mid = (a[0] + b[0]) / 2;
            CubicCurve line = new CubicCurve(a[0] + NODE_W / 2, a[1], mid, a[1],
                    mid, b[1], b[0] - NODE_W / 2, b[1]);
            line.setFill(null);
            if (e.activeRun()) {
                line.setStroke(Color.web("#f6dc93"));
                line.setStrokeWidth(3.0);
            } else if (e.discovered()) {
                line.setStroke(Color.web("#56c5e8", 0.72));
                line.setStrokeWidth(2.0);
            } else {
                line.setStroke(Color.web("#879db4", 0.78));
                line.setStrokeWidth(1.4);
                line.getStrokeDashArray().addAll(6.0, 5.0);
            }
            edgeLayer.getChildren().add(line);
        }

        for (FlowchartModel.FlowNode n : graph.nodes()) {
            VBox card = new VBox(2);
            card.setPrefWidth(NODE_W);
            card.setPrefHeight(NODE_H);
            card.setMinWidth(NODE_W);
            card.setMaxWidth(NODE_W);
            card.setAlignment(Pos.CENTER_LEFT);
            card.setLayoutX(PAD_X + n.column() * COL_W);
            card.setLayoutY(PAD_Y + n.row() * ROW_H);

            if (n.visitedThisRun()) {
                card.getStyleClass().add("flow-node-active");
            } else if (n.discovered()) {
                card.getStyleClass().add(n.kind() == FlowchartModel.NodeKind.ENDING ? "flow-node-ending" : "flow-node-discovered");
            } else {
                card.getStyleClass().add("flow-node-locked");
            }

            Label lbl = new Label(n.label());
            lbl.setWrapText(false);
            lbl.setMaxWidth(NODE_W - 22);

            lbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: "
                    + (n.visitedThisRun() ? "#fff2c2" : (n.discovered() ? "#e2e8f0" : "#b5c4d8")) + ";");
            Label sub = new Label(n.sublabel() == null ? "" : n.sublabel());
            sub.setMaxWidth(NODE_W - 22);
            sub.setStyle("-fx-font-size: 10.5px; -fx-text-fill: "
                    + (n.visitedThisRun() ? "#f6dc93" : (n.discovered() ? "#8ecae6" : "#9aadbf")) + ";");
            card.getChildren().addAll(lbl, sub);

            if (n.lockedHint() != null && !n.lockedHint().isBlank()) {
                String condLbl = UiI18n.t("\nKoşul: ", "\nCondition: ");
                String tipText = n.discovered()
                        ? n.label() + condLbl + n.lockedHint()
                        : UiI18n.t("Kilitli Yol", "Locked Path") + condLbl + n.lockedHint();
                Tooltip.install(card, new Tooltip(tipText));
            } else {
                Tooltip.install(card, new Tooltip(n.label() + " • " + n.sublabel()));
            }
            card.setStyle("-fx-cursor: hand;");
            card.setOnMouseClicked(ev -> {
                UiSoundEffects.playSealClick();
                inspectNode(n);
            });
            nodeLayer.getChildren().add(card);
        }

        // İlk keşfedilen düğümü otomatik seçerek sağ paneli dolu göster
        FlowchartModel.FlowNode initialNode = graph.nodes().stream()
                .filter(FlowchartModel.FlowNode::visitedThisRun)
                .findFirst()
                .orElseGet(() -> graph.nodes().stream().filter(FlowchartModel.FlowNode::discovered).findFirst()
                        .orElse(graph.nodes().isEmpty() ? null : graph.nodes().get(0)));
        if (initialNode != null) {
            inspectNode(initialNode);
        }

        canvasPane.setPrefWidth(PAD_X * 2 + (maxCol + 1) * COL_W);
        canvasPane.setPrefHeight(PAD_Y * 2 + (maxRow + 1) * ROW_H);
        canvasPane.getChildren().addAll(edgeLayer, nodeLayer);
        int latest = graph.nodes().stream().filter(FlowchartModel.FlowNode::visitedThisRun)
                .mapToInt(FlowchartModel.FlowNode::column).max().orElse(0);
        scrollPane.setHvalue(maxCol == 0 ? 0 : (double) latest / maxCol);
        scrollPane.setVvalue(0);
    }

    private void inspectNode(FlowchartModel.FlowNode n) {
        if (n == null) return;
        this.inspectedNodeId = n.id();
        inspectorBadge.setText(n.visitedThisRun()
                ? UiI18n.t("BU OTURUM", "THIS RUN")
                : (n.discovered() ? UiI18n.t("KEŞFEDİLDİ", "DISCOVERED") : UiI18n.t("KİLİTLİ (?)", "LOCKED (?)")));
        inspectorTitle.setText(n.label());
        inspectorBody.setText(FlowchartModel.describeNode(activeChapterId, n));
        boolean canReplay = onReplayCheckpoint != null && n.discovered() && hasCheckpoint.test(activeChapterId, n.id());
        replayCheckpointBtn.setVisible(canReplay);
        replayCheckpointBtn.setManaged(canReplay);
    }
}
