package com.keepyourmoney.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.keepyourmoney.model.MonthlyBudget;

import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class JsonMonthlyBudgetRepository implements MonthlyBudgetRepository {

    private final Path file;
    private final Map<YearMonth, MonthlyBudget> store = new TreeMap<>();

    public JsonMonthlyBudgetRepository(Path file) {
        this.file = file;
        JsonFile.read(file, new TypeReference<List<MonthlyBudget>>() {})
                .forEach(b -> store.put(b.month(), b));
    }

    @Override
    public MonthlyBudget save(MonthlyBudget budget) {
        store.put(budget.month(), budget);
        persist();
        return budget;
    }

    @Override
    public Optional<MonthlyBudget> findByMonth(YearMonth month) {
        return Optional.ofNullable(store.get(month));
    }

    @Override
    public List<MonthlyBudget> findAll() {
        return List.copyOf(store.values());
    }

    private void persist() {
        JsonFile.write(file, List.copyOf(store.values()));
    }
}
