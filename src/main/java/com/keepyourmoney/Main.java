package com.keepyourmoney;

import com.keepyourmoney.repository.JsonFixedChargeRepository;
import com.keepyourmoney.repository.JsonMonthlyBudgetRepository;
import com.keepyourmoney.repository.JsonTransactionRepository;
import com.keepyourmoney.repository.MonthlyBudgetRepository;
import com.keepyourmoney.service.BudgetService;
import com.keepyourmoney.service.CategoryService;
import com.keepyourmoney.service.FixedChargeService;
import com.keepyourmoney.service.StatisticsService;
import com.keepyourmoney.service.TransactionService;
import com.keepyourmoney.ui.ConsoleMenu;
import com.keepyourmoney.ui.InputReader;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class Main {

    private static final Path DATA_DIR = Path.of("data");

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);

        CategoryService categories = CategoryService.fromClasspath();
        BudgetService budgets = new BudgetService(categories);
        TransactionService transactions =
                new TransactionService(new JsonTransactionRepository(DATA_DIR.resolve("transactions.json")), categories);
        FixedChargeService fixedCharges =
                new FixedChargeService(new JsonFixedChargeRepository(DATA_DIR.resolve("fixed-charges.json")));
        StatisticsService statistics = new StatisticsService(transactions, budgets, categories);
        MonthlyBudgetRepository budgetRepository = new JsonMonthlyBudgetRepository(DATA_DIR.resolve("budgets.json"));

        if (fixedCharges.findAll().isEmpty()) {
            seedFixedCharges(fixedCharges);
        }

        new ConsoleMenu(new InputReader(System.in, out), out, categories, transactions,
                fixedCharges, budgets, statistics, budgetRepository).run();
    }

    /** Temporaire, jusqu'à la persistance JSON : montants d'exemple à adapter. */
    private static void seedFixedCharges(FixedChargeService fixedCharges) {
        fixedCharges.add("Loyer", null, true);
        fixedCharges.add("Assurance auto", new BigDecimal("120.00"), false);
        fixedCharges.add("Assurance accidents de la vie", new BigDecimal("30.00"), false);
        fixedCharges.add("Stockage Apple", new BigDecimal("10.00"), false);
        fixedCharges.add("Frais bancaires", new BigDecimal("40.00"), false);
    }
}
