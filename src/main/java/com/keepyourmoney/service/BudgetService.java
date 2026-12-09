package com.keepyourmoney.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.keepyourmoney.model.Category;
import com.keepyourmoney.model.FixedCharge;
import com.keepyourmoney.model.MonthlyBudget;
import com.keepyourmoney.model.MonthlyBudget.ChargeLine;
import com.keepyourmoney.util.Money;

//  Crée le budget d'un mois (charges fixes, demande le revenu et le loyer) et calcul les 3 versements

public class BudgetService {
    private final CategoryService categoryService;
    private final int savingsPercent;

    public BudgetService(CategoryService categoryService) {
        this(categoryService, MonthlyBudget.SAVINGS_PERCENT);
    }

    public BudgetService(CategoryService categoryService, int savingsPercent) {
        if (savingsPercent < 0 || savingsPercent > 100) {
            throw new IllegalArgumentException("Le pourcentage d'épargne doit être compris entre 0 et 100");
        }
        this.categoryService = categoryService;
        this.savingsPercent = savingsPercent;
    }

    /**
     * Crée le budget d'un mois en figeant une copie des charges fixes
     * 
     * @param variableAmounts montants du mois pour les charges "variables" (ex: le loyer)
     */
    public MonthlyBudget createBudget(YearMonth month, BigDecimal income, List<FixedCharge> charges, Map<UUID, BigDecimal> variableAmounts) {
        List<ChargeLine> lines = charges.stream().map(c -> new ChargeLine(c.name(), amountFor(c, variableAmounts))).toList();

        MonthlyBudget budget = new MonthlyBudget(month, income, lines, savingsPercent);

        if (budget.remaining().signum() < 0) {
            throw new IllegalArgumentException("Les charges fixes (" + budget.totalCharges() + ") dépassent le revenu (" + budget.income() + ")");
        }

        return budget;
    }

    // Budget de chaque catégorie
    public Map<String, BigDecimal> categoryBudgets(MonthlyBudget budget) {
        BigDecimal total = budget.currentAccountBudget();
        List<Category> categories = categoryService.findAll();

        Map<String, BigDecimal> result = new LinkedHashMap<>();
        BigDecimal sum = BigDecimal.ZERO;
        for (Category category : categories) {
            BigDecimal amount = Money.percentOf(total, category.percentage());
            result.put(category.name(), amount);
            sum = sum.add(amount);
        }

        // Absorbe l'écart d'arrondi sur la plus grosse catégorie
        BigDecimal gap = total.subtract(sum);
        if (gap.signum() != 0) {
            Category biggest = categories.stream().max(Comparator.comparingInt(Category::percentage)).orElseThrow();
            result.merge(biggest.name(), gap, BigDecimal::add);
        }
        return result;
    }

    private static BigDecimal amountFor(FixedCharge charge, Map<UUID, BigDecimal> variableAmounts) {
        if (!charge.variable()) {
            return charge.amount();
        }
        BigDecimal amount = variableAmounts.get(charge.id());
        if (amount == null) {
            throw new IllegalArgumentException("Montant du mois requis pour : " + charge.name());
        }
        if(amount.signum() < 0) {
            throw new IllegalArgumentException("Le montant de " + charge.name() + " est négatif");
        }
        return amount;
    }
}
