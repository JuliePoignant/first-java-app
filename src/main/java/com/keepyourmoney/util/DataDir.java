package com.keepyourmoney.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

// Emplacement des données : %APPDATA%\KeepYourMoney, ou le dossier donné par -Dkeepyourmoney.data.

public final class DataDir {

    private DataDir() {}

    public static Path resolve() {
        String override = System.getProperty("keepyourmoney.data");
        if (override != null && !override.isBlank()) {
            return Path.of(override);
        }
        String appData = System.getenv("APPDATA");
        Path base = appData != null && !appData.isBlank()
                ? Path.of(appData)
                : Path.of(System.getProperty("user.home"), ".config");
        return base.resolve("KeepYourMoney");
    }

    public static void initialize(Path directory) {
        try {
            Files.createDirectories(directory);
            copyDefault(directory, "settings.properties");
            copyDefault(directory, "categories.json");
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de préparer la configuration dans " + directory, e);
        }
    }

    private static void copyDefault(Path directory, String fileName) throws IOException {
        Path target = directory.resolve(fileName);
        if (Files.exists(target)) {
            return;
        }
        try (InputStream source = DataDir.class.getResourceAsStream("/" + fileName)) {
            if (source == null) {
                throw new IOException("Configuration par défaut introuvable : " + fileName);
            }
            Files.copy(source, target);
        }
    }
}