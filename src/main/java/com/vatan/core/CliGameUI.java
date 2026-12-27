package com.vatan.core;

public final class CliGameUI implements GameUI, RenkliYazici {
    public static final CliGameUI INSTANCE = new CliGameUI();

    private CliGameUI() {
    }

    @Override
    public void showEvent(String title, String speaker, String text, String[] choices) {
        if (title != null && !title.isBlank()) {
            fenerYaz("\n=== " + title + " ===");
        }
        String display = text != null ? text : "";
        if (speaker != null && !speaker.isBlank() && !display.startsWith(speaker)) {
            display = speaker + ":\n" + display;
        }
        vurguluYaz(display);
        if (choices != null) {
            String prefix = com.vatan.ui.UiI18n.t("Cevap ", "Choice ");
            for (int i = 0; i < choices.length; i++) {
                yesilYaz(prefix + (i + 1) + ":   ");
                System.out.println(choices[i]);
            }
        }
        System.out.println("----------------------------------------------");
    }

    @Override
    public int awaitChoice(int min, int max) {
        return InputHandler.getInstance().secimAl(min, max);
    }

    @Override
    public void awaitContinue(String prompt) {
        if (com.vatan.ui.UiI18n.isEnglish() && prompt != null && prompt.contains("Planda olmayan bir durum")) {
            prompt = "An unexpected report has arrived. Press Enter to read it.";
        }
        InputHandler.getInstance().enterBekle(prompt);
    }

    @Override
    public void showOutcome(String title, String text) {
        if (title != null && !title.isBlank()) {
            yesilYaz("\n*** " + title + " ***\n");
        }
        if (text != null && !text.isBlank()) {
            System.out.println(text);
        }
    }

    @Override
    public void showError(String message) {
        kirmiziYaz((message == null ? com.vatan.ui.UiI18n.t("Bilinmeyen hata", "Unknown error") : message) + "\n");
    }
}
