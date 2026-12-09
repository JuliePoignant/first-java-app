package com.keepyourmoney.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

import com.keepyourmoney.util.Money;

public record MonthlyBudget(YearMonth month, BigDecimal income, List<ChargeLine> charges,
                            Integer savingsPercent) {
    public static final int SAVINGS_PERCENT = 30;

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
        savingsPercent = savingsPercent == null ? SAVINGS_PERCENT : savingsPercent;
        if (income.signum() < 0) {
            throw new IllegalArgumentException("Le revenu ne peut pas être négatif");
        }
        if (savingsPercent < 0 || savingsPercent > 100) {
            throw new IllegalArgumentException("Le pourcentage d'épargne doit être compris entre 0 et 100");
        }
        income = Money.round(income);
        charges = List.copyOf(charges);
    }

    public MonthlyBudget(YearMonth month, BigDecimal income, List<ChargeLine> charges) {
        this(month, income, charges, SAVINGS_PERCENT);
    }

    // Total des charges fixes : Ce qui reste sur le compte des charges fixes
    public BigDecimal totalCharges() {
        return charges.stream().map(ChargeLine::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal remaining() {
        return income.subtract(totalCharges());
    }

    public BigDecimal savings() {
        return Money.percentOf(remaining(), savingsPercent);
    }

    // Montant à envoyer vers le compte de dépenses courantes
    public BigDecimal currentAccountBudget() {
        return remaining().subtract(savings());
    }
}
