package com.keepyourmoney.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Centralise les arrondis pour éviter les centimes parasites

public final class Money {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private Money() {}

    // Ramène un montant à 2 décimales
    public static BigDecimal round(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    // Calcule X % d'un montant, arrondi à 2 décimales
    public static BigDecimal percentOf(BigDecimal base, int percent) {
        return base.multiply(BigDecimal.valueOf(percent)).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
