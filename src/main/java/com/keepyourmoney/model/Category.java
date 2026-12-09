package com.keepyourmoney.model;

import java.util.Objects;

// chargées depuis categories.json

public record Category (String name, int percentage) {
    public Category {
        Objects.requireNonNull(name);
        if (name.isBlank()) {
            throw new IllegalArgumentException("Le nom de la catégorie est vide");
        }
        if (percentage <0 || percentage > 100) {
            throw new IllegalArgumentException("Le pourcentage doit être compris entre 0 et 100");
        }
    }
}
