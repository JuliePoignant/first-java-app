package com.keepyourmoney.util;

import com.keepyourmoney.config.Settings;
import com.keepyourmoney.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataDirTest {

    @TempDir
    Path directory;

    @Test
    void initializesEditableDefaultsWithoutReplacingUserConfiguration() throws IOException {
        DataDir.initialize(directory);

        Path settingsFile = directory.resolve("settings.properties");
        Path categoriesFile = directory.resolve("categories.json");
        assertTrue(Files.exists(settingsFile));
        assertTrue(Files.exists(categoriesFile));
        assertEquals(20, Settings.load(settingsFile).savingsPercent());
        assertEquals(6, CategoryService.load(directory).findAll().size());

        Files.writeString(settingsFile, "savings.percent=45\naccount.fixed=Banque\naccount.current=Courant\n");
        Files.writeString(categoriesFile, "[{\"name\":\"Essentiel\",\"percentage\":100}]");
        DataDir.initialize(directory);

        assertEquals(45, Settings.load(settingsFile).savingsPercent());
        assertEquals("Banque", Settings.load(settingsFile).fixedAccount());
        assertEquals("Essentiel", CategoryService.load(directory).findAll().get(0).name());
    }
}
