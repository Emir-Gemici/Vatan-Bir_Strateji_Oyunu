package com.vatan.ui.fx;

import com.vatan.core.GameUI;
import com.vatan.ui.model.HudSnapshot;
import javafx.application.Platform;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;

public class FxGameUI implements GameUI {
    private static final Pattern ANSI_PATTERN = Pattern.compile("\\u001B\\[[;\\d]*m");

    public static class GameAbortedException extends RuntimeException {
        public GameAbortedException() {
            super("Oyun kullanıcı tarafından sonlandırıldı.");
        }
    }

    public interface Listener {
        void onEvent(String title, String speaker, String text, String[] choices);

        void onChoiceRequested(int min, int max, CompletableFuture<Integer> future);

        void onContinueRequested(String prompt, CompletableFuture<Void> future);

        void onOutcome(String title, String text);

        void onError(String message);

        void onHudSnapshot(HudSnapshot snapshot);
    }

    private final Listener listener;
    private volatile boolean aborted;
    private volatile CompletableFuture<Integer> pendingChoice;
    private volatile CompletableFuture<Void> pendingContinue;

    public FxGameUI(Listener listener) {
        this.listener = listener;
    }

    public static String stripAnsi(String input) {
        if (input == null) return "";
        return ANSI_PATTERN.matcher(input).replaceAll("").trim();
    }

    public void pushHudSnapshot(HudSnapshot snapshot) {
        Platform.runLater(() -> listener.onHudSnapshot(snapshot));
    }

    public void abort() {
        aborted = true;
        CompletableFuture<Integer> c = pendingChoice;
        if (c != null) {
            c.completeExceptionally(new GameAbortedException());
        }
        CompletableFuture<Void> cont = pendingContinue;
        if (cont != null) {
            cont.completeExceptionally(new GameAbortedException());
        }
    }

    public boolean isAborted() {
        return aborted;
    }

    @Override
    public void showEvent(String title, String speaker, String text, String[] choices) {
        if (aborted) throw new GameAbortedException();
        String cleanTitle = stripAnsi(title);
        String cleanSpeaker = stripAnsi(speaker);
        String cleanText = stripAnsi(text);
        String[] cleanChoices = new String[choices == null ? 0 : choices.length];
        for (int i = 0; i < cleanChoices.length; i++) {
            cleanChoices[i] = stripAnsi(choices[i]);
        }
        Platform.runLater(() -> listener.onEvent(cleanTitle, cleanSpeaker, cleanText, cleanChoices));
    }

    @Override
    public int awaitChoice(int min, int max) {
        if (aborted) throw new GameAbortedException();
        CompletableFuture<Integer> future = new CompletableFuture<>();
        pendingChoice = future;
        Platform.runLater(() -> listener.onChoiceRequested(min, max, future));
        try {
            return future.get();
        } catch (ExecutionException e) {
            if (e.getCause() instanceof GameAbortedException gae) {
                throw gae;
            }
            throw new GameAbortedException();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new GameAbortedException();
        } finally {
            pendingChoice = null;
        }
    }

    @Override
    public void awaitContinue(String prompt) {
        if (aborted) throw new GameAbortedException();
        CompletableFuture<Void> future = new CompletableFuture<>();
        pendingContinue = future;
        String clean = stripAnsi(prompt);
        Platform.runLater(() -> listener.onContinueRequested(clean, future));
        try {
            future.get();
        } catch (ExecutionException e) {
            if (e.getCause() instanceof GameAbortedException gae) {
                throw gae;
            }
            throw new GameAbortedException();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new GameAbortedException();
        } finally {
            pendingContinue = null;
        }
    }

    @Override
    public void showOutcome(String title, String text) {
        if (aborted) throw new GameAbortedException();
        String cleanTitle = stripAnsi(title);
        String cleanText = stripAnsi(text);
        Platform.runLater(() -> listener.onOutcome(cleanTitle, cleanText));
    }

    @Override
    public void showError(String message) {
        String clean = stripAnsi(message);
        Platform.runLater(() -> listener.onError(clean));
    }
}
