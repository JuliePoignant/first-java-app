package com.keepyourmoney.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public record Settings(int savingsPercent, String fixedAccount,
                       String currentAccount) {

    public Settings {
        if (savingsPercent < 0 || savingsPercent > 100) {
            throw new IllegalArgumentException("savings.percent doit être entre 0 et 100");
        }
    }

    public static Settings defaults() {
        return new Settings(30, "CIC", "Bourso");
    }

    /** Fichier absent : valeurs par défaut. Fichier invalide : exception explicite. */
    public static Settings load(Path file) {
        if (!Files.exists(file)) {
            return defaults();
        }
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire " + file, e);
        }
        Settings d = defaults();
        try {
            return new Settings(
                    Integer.parseInt(p.getProperty("savings.percent", String.valueOf(d.savingsPercent())).trim()),
                    p.getProperty("account.fixed", d.fixedAccount()).trim(),
                    p.getProperty("account.current", d.currentAccount()).trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("savings.percent doit être un nombre entier", e);
        }
    }
}
