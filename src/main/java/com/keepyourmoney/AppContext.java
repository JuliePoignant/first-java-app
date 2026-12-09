package com.keepyourmoney;

import com.keepyourmoney.config.Settings;
import com.keepyourmoney.repository.JsonFixedChargeRepository;
import com.keepyourmoney.repository.JsonMonthlyBudgetRepository;
import com.keepyourmoney.repository.JsonTransactionRepository;
import com.keepyourmoney.repository.MonthlyBudgetRepository;
import com.keepyourmoney.service.BudgetService;
import com.keepyourmoney.service.CategoryService;
import com.keepyourmoney.service.FixedChargeService;
import com.keepyourmoney.service.StatisticsService;
import com.keepyourmoney.service.TransactionService;
import com.keepyourmoney.util.DataDir;

import java.nio.file.Path;

/** Assemble repositories et services. Partagé par la console et l'interface graphique. */
public record AppContext(
        Settings settings,
        CategoryService categories,
        BudgetService budgets,
        TransactionService transactions,
        FixedChargeService fixedCharges,
        StatisticsService statistics,
        MonthlyBudgetRepository budgetRepository
) {
    public static AppContext create(Path dataDir) {
        DataDir.initialize(dataDir);
        Settings settings = Settings.load(dataDir.resolve("settings.properties"));
        CategoryService categories = CategoryService.load(dataDir);
        BudgetService budgets = new BudgetService(categories, settings.savingsPercent());
        TransactionService transactions = new TransactionService(
                new JsonTransactionRepository(dataDir.resolve("transactions.json")), categories);
        FixedChargeService fixedCharges = new FixedChargeService(
                new JsonFixedChargeRepository(dataDir.resolve("fixed-charges.json")));
        StatisticsService statistics = new StatisticsService(transactions, budgets, categories);
        MonthlyBudgetRepository budgetRepository =
                new JsonMonthlyBudgetRepository(dataDir.resolve("budgets.json"));
        return new AppContext(settings, categories, budgets, transactions, fixedCharges, statistics, budgetRepository);
    }
}
