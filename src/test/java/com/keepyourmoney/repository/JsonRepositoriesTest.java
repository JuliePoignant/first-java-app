package com.keepyourmoney.repository;

import com.keepyourmoney.model.FixedCharge;
import com.keepyourmoney.model.MonthlyBudget;
import com.keepyourmoney.model.MonthlyBudget.ChargeLine;
import com.keepyourmoney.model.Transaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonRepositoriesTest {

    @TempDir
    Path dir;

    @Test
    void transactionsSurviveARestart() {
        Path file = dir.resolve("transactions.json");
        Transaction t = Transaction.of(LocalDate.of(2026, 12, 3), new BigDecimal("45.90"),
                "Courses", "Carrefour");

        new JsonTransactionRepository(file).save(t);

        JsonTransactionRepository reloaded = new JsonTransactionRepository(file);
        assertEquals(List.of(t), reloaded.findAll());
        assertEquals(t, reloaded.findById(t.id()).orElseThrow());
    }

    @Test
    void deletedTransactionStaysDeletedAfterARestart() {
        Path file = dir.resolve("transactions.json");
        JsonTransactionRepository repo = new JsonTransactionRepository(file);
        Transaction t = repo.save(Transaction.of(LocalDate.of(2026, 12, 3), BigDecimal.TEN,
                "Courses", "A"));

        assertTrue(repo.deleteById(t.id()));

        assertTrue(new JsonTransactionRepository(file).findAll().isEmpty());
    }

    @Test
    void fixedChargesSurviveARestart() {
        Path file = dir.resolve("fixed-charges.json");
        FixedCharge rent = FixedCharge.of("Loyer", BigDecimal.ZERO, true);
        FixedCharge insurance = FixedCharge.of("Assurance auto", new BigDecimal("120"), false);

        JsonFixedChargeRepository repo = new JsonFixedChargeRepository(file);
        repo.save(rent);
        repo.save(insurance);

        assertEquals(List.of(rent, insurance), new JsonFixedChargeRepository(file).findAll());
    }

    @Test
    void monthlyBudgetsSurviveARestart() {
        Path file = dir.resolve("budgets.json");
        MonthlyBudget budget = new MonthlyBudget(YearMonth.of(2026, 12), new BigDecimal("2500"),
                List.of(new ChargeLine("Loyer", new BigDecimal("600")),
                        new ChargeLine("Assurance auto", new BigDecimal("120"))));

        new JsonMonthlyBudgetRepository(file).save(budget);

        MonthlyBudget loaded = new JsonMonthlyBudgetRepository(file)
                .findByMonth(YearMonth.of(2026, 12)).orElseThrow();
        assertEquals(budget, loaded);
        assertEquals(new BigDecimal("1780.00"), loaded.remaining()); // 2500 - 720
    }

    @Test
    void legacyMonthlyBudgetsUseTheDefaultSavingsPercentage() throws Exception {
        Path file = dir.resolve("legacy-budgets.json");
        Files.writeString(file,
                "[{\"month\":\"2026-12\",\"income\":2500,\"charges\":[{\"name\":\"Loyer\",\"amount\":600}]}]");

        MonthlyBudget loaded = new JsonMonthlyBudgetRepository(file)
                .findByMonth(YearMonth.of(2026, 12)).orElseThrow();

        assertEquals(Integer.valueOf(30), loaded.savingsPercent());
        assertEquals(new BigDecimal("570.00"), loaded.savings());
    }

    @Test
    void missingOrEmptyFileMeansNoData() throws Exception {
        assertTrue(new JsonTransactionRepository(dir.resolve("absent.json")).findAll().isEmpty());

        Path empty = Files.createFile(dir.resolve("empty.json"));
        assertTrue(new JsonTransactionRepository(empty).findAll().isEmpty());
    }

    @Test
    void corruptedFileIsRejectedAndLeftUntouched() throws Exception {
        Path file = dir.resolve("transactions.json");
        Files.writeString(file, "ceci n'est pas du json");

        assertThrows(UncheckedIOException.class, () -> new JsonTransactionRepository(file));
        assertEquals("ceci n'est pas du json", Files.readString(file));
    }

    @Test
    void parentDirectoryIsCreatedOnFirstSave() {
        Path file = dir.resolve("data").resolve("transactions.json");

        new JsonTransactionRepository(file).save(Transaction.of(LocalDate.of(2026, 12, 3),
                BigDecimal.ONE, "Courses", "A"));

        assertTrue(Files.exists(file));
    }
}
