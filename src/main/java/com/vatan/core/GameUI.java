package com.vatan.core;

public interface GameUI {
    void showEvent(String title, String speaker, String text, String[] choices);

    int awaitChoice(int min, int max);

    void awaitContinue(String prompt);

    void showOutcome(String title, String text);

    void showError(String message);

    static GameUI getActive() {
        return GameUIHolder.active;
    }

    static void setActive(GameUI ui) {
        if (ui == null) {
            throw new IllegalArgumentException("GameUI null olamaz.");
        }
        GameUIHolder.active = ui;
    }

    static void resetCli() {
        GameUIHolder.active = CliGameUI.INSTANCE;
    }

    static boolean resetIfActive(GameUI expected) {
        synchronized (GameUIHolder.class) {
            if (GameUIHolder.active == expected) {
                GameUIHolder.active = CliGameUI.INSTANCE;
                return true;
            }
            return false;
        }
    }

    final class GameUIHolder {
        private static volatile GameUI active = CliGameUI.INSTANCE;

        private GameUIHolder() {
        }
    }
}
