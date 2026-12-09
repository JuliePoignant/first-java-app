package com.keepyourmoney.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

import com.keepyourmoney.util.Money;

public record MonthlyBudget(YearMonth month, BigDecimal income, List<ChargeLine> charges) {
    public static final int SAVINGS_PERCENT = 20;

    // Copie figée d'une charge pour le mois en cours
    public record ChargeLine(String name, BigDecimal amount) {
        public ChargeLine {
            Objects.requireNonNull(name);
            Objects.requireNonNull(amount);
            amount = Money.round(amount);
        }
    }

    public MonthlyBudget {
        Objects.requireNonNull(month);
        Objects.requireNonNull(income);
        if (income.signum() < 0) {
            throw new IllegalArgumentException("Le revenu ne peut pas être négatif");
        }
        income = Money.round(income);
        charges = List.copyOf(charges);
    }

    // Total des charges fixes : Ce qui reste sur le compte des charges fixes
    public BigDecimal totalCharges() {
        return charges.stream().map(ChargeLine::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal remaining() {
        return income.subtract(totalCharges());
    }

    public BigDecimal savings() {
        return Money.percentOf(remaining(), SAVINGS_PERCENT);
    }

    // Montant à envoyer vers le compte de dépenses courantes
    public BigDecimal currentAccountBudget() {
        return remaining().subtract(savings());
    }
}
