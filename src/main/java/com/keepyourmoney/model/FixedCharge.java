package com.keepyourmoney.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

import com.keepyourmoney.util.Money;

public record FixedCharge (UUID id, String name, BigDecimal amount, boolean variable) {
    public FixedCharge {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(amount);
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Le montant ne peut pas être négatif");
        }
        amount = Money.round(amount);
    }

    public static FixedCharge of(String name, BigDecimal amount, boolean variable) {
        return new FixedCharge(UUID.randomUUID(), name, amount, variable);
    }
}
