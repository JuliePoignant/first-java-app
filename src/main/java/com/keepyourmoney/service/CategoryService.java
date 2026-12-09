package com.keepyourmoney.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.keepyourmoney.model.Category;

// charge les catégories et vérifie que total fasse 100%

public class CategoryService {
    private final List<Category> categories;

    // Constructeur testable
    public CategoryService(InputStream json) {
        try {
            List<Category> loaded = new ObjectMapper().readValue(json, new TypeReference<List<Category>>() {});
            validate(loaded);
            this.categories = List.copyOf(loaded);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire le catégories", e);
        }
    }

    // Charge categories.json
    public static CategoryService fromClasspath() {
        InputStream in = CategoryService.class.getResourceAsStream("/categories.json");
        if (in == null) {
            throw new IllegalStateException("categories.json introuvable");
        }
        return new CategoryService(in);
    }

    public List<Category> findAll() {
        return categories;
    }

    public Optional<Category> findByName(String name) {
        return categories.stream().filter(c -> c.name().equalsIgnoreCase(name)).findFirst();
    }

    private static void validate(List<Category> list) {
        int total = list.stream().mapToInt(Category::percentage).sum();
        if (total != 100) {
            throw new IllegalStateException("Le montant des pourcentages doit faire 100 (actuellement " + total + ")");
        }
        long distinct = list.stream().map(c -> c.name().toLowerCase()).distinct().count();
        if (distinct != list.size()) {
            throw new IllegalStateException("Deux catégories portent le même nom");
        }
    }

    public static CategoryService load(Path dataDir) {
        Path custom = dataDir.resolve("categories.json");
        if (Files.exists(custom)) {
            try (InputStream in = Files.newInputStream(custom)) {
                return new CategoryService(in);
            } catch (IOException e) {
                throw new IllegalStateException("Impossible de lire " + custom, e);
            }
        }
        return fromClasspath();
    }
}
