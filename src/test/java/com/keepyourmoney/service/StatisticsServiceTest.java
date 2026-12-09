package com.keepyourmoney.service;

import com.keepyourmoney.model.CategoryStatus;
import com.keepyourmoney.model.FixedCharge;
import com.keepyourmoney.model.MonthlyBudget;
import com.keepyourmoney.model.MonthlyStats;
import com.keepyourmoney.repository.InMemoryTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StatisticsServiceTest {

    private static final YearMonth DECEMBER = YearMonth.of(2026, 12);

    private TransactionService transactions;
    private StatisticsService statistics;
    private MonthlyBudget budget;

    @BeforeEach
    void setUp() {
        CategoryService categories = CategoryService.fromClasspath();
        BudgetService budgets = new BudgetService(categories);
        transactions = new TransactionService(new InMemoryTransactionRepository(), categories);
        statistics = new StatisticsService(transactions, budgets, categories);

        // Revenu 2500, charges 800 -> épargne 340, Bourso 1360
        budget = budgets.createBudget(DECEMBER, new BigDecimal("2500.00"),
                List.of(FixedCharge.of("Charges", new BigDecimal("800.00"), false)), Map.of());
    }

    private void addExpenses() {
        transactions.add(LocalDate.of(2026, 12, 3), new BigDecimal("100.50"), "Courses", "Carrefour");
        transactions.add(LocalDate.of(2026, 12, 10), new BigDecimal("56.50"), "Courses", "Lidl");
        transactions.add(LocalDate.of(2026, 12, 12), new BigDecimal("40.00"), "Plaisir", "Fnac");
        transactions.add(LocalDate.of(2026, 11, 28), new BigDecimal("999.00"), "Courses", "Mois précédent");
    }

    private CategoryStatus status(String name) {
        return statistics.categoryStatuses(budget).stream()
                .filter(s -> s.category().equals(name))
                .findFirst().orElseThrow();
    }

    @Test
    void categoryStatusComputesSpentAndRemaining() {
        addExpenses();

        CategoryStatus courses = status("Courses");

        assertEquals(40, courses.percentage());
        assertEquals(new BigDecimal("544.00"), courses.budget());
        assertEquals(new BigDecimal("157.00"), courses.spent());     // le mois précédent est ignoré
        assertEquals(new BigDecimal("387.00"), courses.remaining());
    }

    @Test
    void categoryWithoutTransactionsHasNothingSpent() {
        CategoryStatus maison = status("Maison");

        assertEquals(new BigDecimal("0.00"), maison.spent());
        assertEquals(maison.budget(), maison.remaining());
    }

    @Test
    void overspendingGivesANegativeRemaining() {
        transactions.add(LocalDate.of(2026, 12, 3), new BigDecimal("100.00"), "Sorties", "Cinéma");

        assertEquals(new BigDecimal("-32.00"), status("Sorties").remaining()); // budget 68.00
    }

    @Test
    void monthlyStatsSummarizesTheMonth() {
        addExpenses();

        MonthlyStats stats = statistics.monthlyStats(budget);

        assertEquals(new BigDecimal("2500.00"), stats.income());
        assertEquals(new BigDecimal("197.00"), stats.totalSpent());
        assertEquals(new BigDecimal("340.00"), stats.totalSavings());
        assertEquals(new BigDecimal("1163.00"), stats.balance());   // 1360 - 197
    }

    @Test
    void monthlyStatsWithoutTransactions() {
        MonthlyStats stats = statistics.monthlyStats(budget);

        assertEquals(new BigDecimal("0.00"), stats.totalSpent());
        assertEquals(new BigDecimal("1360.00"), stats.balance());
    }
}
