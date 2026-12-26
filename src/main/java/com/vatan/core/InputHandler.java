package com.vatan.core;

import com.vatan.ui.UiI18n;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class InputHandler implements RenkliYazici {
    private static volatile InputHandler instance = new InputHandler(System.in);

    private final BufferedReader reader;

    public static class InputClosedException extends RuntimeException {
        public InputClosedException(String message) {
            super(message);
        }
    }

    public InputHandler(InputStream in) {
        this.reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
    }

    public static InputHandler getInstance() {
        return instance;
    }

    public static void setInstance(InputHandler custom) {
        if (custom == null) {
            throw new IllegalArgumentException("InputHandler null olamaz.");
        }
        instance = custom;
    }

    public static void resetDefault() {
        instance = new InputHandler(System.in);
    }

    public String satirOku() {
        try {
            String line = reader.readLine();
            return line == null ? "" : line;
        } catch (IOException e) {
            return "";
        }
    }

    public String satirOkuStrict() {
        try {
            String line = reader.readLine();
            if (line == null) {
                throw new InputClosedException("Girdi akışı sonlandı (EOF).");
            }
            return line;
        } catch (IOException e) {
            throw new InputClosedException("Girdi okunamadı: " + e.getMessage());
        }
    }

    public int secimAl(int max) {
        return secimAl(1, max);
    }

    public int secimAl(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("Geçersiz seçim aralığı: " + min + ".." + max);
        }
        while (true) {
            System.out.print(UiI18n.t("Seçiminiz (" + min + "-" + max + "): ", "Your choice (" + min + "-" + max + "): "));
            String raw = satirOkuStrict().trim();
            if (raw.isEmpty()) {
                kirmiziYaz(UiI18n.t(
                        "Lütfen " + min + " ile " + max + " arasında bir sayı giriniz.\n",
                        "Please enter a number between " + min + " and " + max + ".\n"));
                continue;
            }
            try {
                int deger = Integer.parseInt(raw);
                if (deger >= min && deger <= max) {
                    return deger;
                }
                kirmiziYaz(UiI18n.t(
                        "Geçersiz seçim (" + deger + "). Lütfen " + min + " ile " + max + " arasında bir sayı giriniz.\n",
                        "Invalid choice (" + deger + "). Please enter a number between " + min + " and " + max + ".\n"));
            } catch (NumberFormatException e) {
                kirmiziYaz(UiI18n.t(
                        "Geçersiz giriş ('" + raw + "'). Lütfen sadece sayı giriniz.\n",
                        "Invalid input ('" + raw + "'). Please enter digits only.\n"));
            }
        }
    }

    public int tamSayiOku(int varsayilan) {
        String raw = satirOku().trim();
        if (raw.isEmpty()) {
            return varsayilan;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return varsayilan;
        }
    }

    public void enterBekle(String mesaj) {
        if (mesaj != null && !mesaj.isEmpty()) {
            System.out.println(mesaj);
        }
        try {
            reader.readLine();
        } catch (IOException ignored) {
        }
    }
}
