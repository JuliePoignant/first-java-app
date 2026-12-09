package com.keepyourmoney.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import com.keepyourmoney.util.Money;

public record Transaction(UUID id, LocalDate date, BigDecimal amount, String category, String merchant) {
    public Transaction {
        Objects.requireNonNull(id);
        Objects.requireNonNull(date);
        Objects.requireNonNull(amount);
        Objects.requireNonNull(category);
        Objects.requireNonNull(merchant);
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement positif");
        }
        amount = Money.round(amount);
    }

    public static Transaction of(LocalDate date, BigDecimal amount, String category, String merchant) {
        return new Transaction(UUID.randomUUID(), date, amount, category, merchant);
    }
}
