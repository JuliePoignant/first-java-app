package com.keepyourmoney.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.keepyourmoney.model.Category;
import com.keepyourmoney.model.CategoryStatus;
import com.keepyourmoney.model.MonthlyBudget;
import com.keepyourmoney.model.MonthlyStats;
import com.keepyourmoney.model.Transaction;
import com.keepyourmoney.util.Money;

// produit les CategoryStatus et le MonthlyStats

public class StatisticsService {
    
    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final CategoryService categoryService;

    public StatisticsService(TransactionService transactionService, BudgetService budgetService, CategoryService categoryService) {
        this.transactionService = transactionService;
        this.budgetService = budgetService;
        this.categoryService = categoryService;
    }

    // Lignes du tableau principal, dans l'ordre des catégories
    public List<CategoryStatus> categoryStatuses(MonthlyBudget budget) {
        Map<String, BigDecimal> budgets = budgetService.categoryBudgets(budget);
        Map<String, BigDecimal> spentByCategory = transactionService.findByMonth(budget.month()).stream().collect(Collectors.groupingBy(Transaction::category, Collectors.reducing(BigDecimal.ZERO, Transaction::amount, BigDecimal::add)));

        return categoryService.findAll().stream().map(c -> toStatus(c, budgets.get(c.name()), spentByCategory)).toList();
    }

    public MonthlyStats monthlyStats(MonthlyBudget budget) {
        BigDecimal totalSpent = Money.round(transactionService.findByMonth(budget.month()).stream().map(Transaction::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
        BigDecimal balance = budget.currentAccountBudget().subtract(totalSpent);

        return new MonthlyStats(budget.income(), totalSpent, budget.savings(), balance);
    }

    private static CategoryStatus toStatus(Category category, BigDecimal budget, Map<String, BigDecimal> spentByCategory) {
        BigDecimal spent = Money.round(spentByCategory.getOrDefault(category.name(), BigDecimal.ZERO));

        return new CategoryStatus(category.name(), category.percentage(), budget, spent, budget.subtract(spent));
    }
}
