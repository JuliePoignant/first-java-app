package com.keepyourmoney.repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import com.keepyourmoney.model.MonthlyBudget;

public interface MonthlyBudgetRepository {
    
    // Crée le budget du mois ou remplace celui existant
    MonthlyBudget save(MonthlyBudget budget);

    Optional<MonthlyBudget> findByMonth(YearMonth month);

    List<MonthlyBudget> findAll();
}
