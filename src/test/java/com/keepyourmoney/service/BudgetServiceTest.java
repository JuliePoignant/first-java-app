package com.keepyourmoney.service;

import com.keepyourmoney.model.FixedCharge;
import com.keepyourmoney.model.MonthlyBudget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BudgetServiceTest {

    private static final YearMonth MONTH = YearMonth.of(2026, 12);

    private BudgetService service;
    private FixedCharge rent;
    private List<FixedCharge> charges;

    @BeforeEach
    void setUp() {
        service = new BudgetService(CategoryService.fromClasspath());
        rent = FixedCharge.of("Loyer", BigDecimal.ZERO, true);
        charges = List.of(
                rent,
                FixedCharge.of("Assurance auto", new BigDecimal("120.00"), false),
                FixedCharge.of("Assurance accidents de la vie", new BigDecimal("30.00"), false),
                FixedCharge.of("Stockage Apple", new BigDecimal("10.00"), false),
                FixedCharge.of("Frais bancaires", new BigDecimal("40.00"), false)
        );
    }

    private MonthlyBudget exampleBudget() {
        return service.createBudget(MONTH, new BigDecimal("2500.00"), charges,
                Map.of(rent.id(), new BigDecimal("600.00")));
    }

    @Test
    void computesTheThreeTransfers() {
        MonthlyBudget budget = exampleBudget();

        assertEquals(new BigDecimal("800.00"), budget.totalCharges());
        assertEquals(new BigDecimal("1700.00"), budget.remaining());
        assertEquals(Integer.valueOf(20), budget.savingsPercent());
        assertEquals(new BigDecimal("340.00"), budget.savings());
        assertEquals(new BigDecimal("1360.00"), budget.currentAccountBudget());
    }

    @Test
    void appliesConfiguredSavingsPercentageToNewBudgets() {
        BudgetService configured = new BudgetService(CategoryService.fromClasspath(), 45);
        MonthlyBudget budget = configured.createBudget(MONTH, new BigDecimal("2500.00"), charges,
                Map.of(rent.id(), new BigDecimal("600.00")));

        assertEquals(Integer.valueOf(45), budget.savingsPercent());
        assertEquals(new BigDecimal("765.00"), budget.savings());
        assertEquals(new BigDecimal("935.00"), budget.currentAccountBudget());
    }

    @Test
    void computesBudgetPerCategory() {
        Map<String, BigDecimal> budgets = service.categoryBudgets(exampleBudget());

        assertEquals(new BigDecimal("544.00"), budgets.get("Courses"));
        assertEquals(new BigDecimal("272.00"), budgets.get("Voitures"));
        assertEquals(new BigDecimal("68.00"), budgets.get("Santé"));
    }

    @Test
    void variableChargeUsesTheAmountOfTheMonth() {
        MonthlyBudget budget = service.createBudget(MONTH, new BigDecimal("2500.00"), charges,
                Map.of(rent.id(), new BigDecimal("650.00")));

        assertEquals(new BigDecimal("850.00"), budget.totalCharges());
    }

    @Test
    void missingVariableAmountIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createBudget(MONTH, new BigDecimal("2500.00"), charges, Map.of()));
    }

    @Test
    void chargesAboveIncomeAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createBudget(MONTH, new BigDecimal("500.00"), charges,
                        Map.of(rent.id(), new BigDecimal("600.00"))));
    }

    @Test
    void categoryBudgetsAlwaysSumToTheCurrentAccountBudget() {
        // Montant volontairement "moche" pour provoquer des arrondis
        MonthlyBudget budget = service.createBudget(MONTH, new BigDecimal("1234.57"),
                List.of(), Map.of());

        BigDecimal sum = service.categoryBudgets(budget).values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(budget.currentAccountBudget(), sum);
    }
}
