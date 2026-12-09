package com.keepyourmoney.repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import com.keepyourmoney.model.MonthlyBudget;

public class InMemoryMonthlyBudgetRepository implements MonthlyBudgetRepository {
    
    // Trié par mois
    private final Map<YearMonth, MonthlyBudget> store = new TreeMap<>();

    @Override 
    public MonthlyBudget save(MonthlyBudget budget) {
        store.put(budget.month(), budget);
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
}
