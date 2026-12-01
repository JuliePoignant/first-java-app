package com.keepyourmoney.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import com.keepyourmoney.model.Category;
import com.keepyourmoney.model.Transaction;
import com.keepyourmoney.repository.TransactionRepository;

// ajouter, supprimer, modifier, lister par mois et par cat

public class TransactionService {
    private final TransactionRepository repository;
    private final CategoryService categoryService;

    public TransactionService(TransactionRepository repository, CategoryService categoryService) {
        this.repository = repository;
        this.categoryService = categoryService;
    }

    public Transaction add(LocalDate date, BigDecimal amount, String categoryName, String merchant) {
        Category category = resolveCategory(categoryName);
        return repository.save(Transaction.of(date, amount, category.name(), merchant.trim()));
    }

    public Transaction update (UUID id, LocalDate date, BigDecimal amount, String categoryName, String merchant) {
        if (repository.findById(id).isEmpty()) {
            throw new NoSuchElementException("Transaction introuvable");
        }
        Category category = resolveCategory(categoryName);
        return repository.save(new Transaction(id, date, amount, category.name(), merchant.trim()));
    }

    public boolean delete(UUID id) {
        return repository.deleteById(id);
    }

    // Transactions d'un mois, de la plus ancienne à la plus récente
    public List<Transaction> findByMonth(YearMonth month) {
        return repository.findAll().stream().filter(t -> YearMonth.from(t.date()).equals(month)).sorted(Comparator.comparing(Transaction::date)).toList();
    }

    public List<Transaction> findByMonthAndCategory(YearMonth month, String categoryName) {
        String canonical = resolveCategory(categoryName).name();
        return findByMonth(month).stream().filter(t -> t.category().equals(canonical)).toList();
    }

    private Category resolveCategory(String name) {
        return categoryService.findByName(name).orElseThrow(() -> new IllegalArgumentException("Catégorie inconnue"));
    }
}
