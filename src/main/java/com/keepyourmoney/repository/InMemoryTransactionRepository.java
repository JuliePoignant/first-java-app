package com.keepyourmoney.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.keepyourmoney.model.Transaction;

public class InMemoryTransactionRepository implements TransactionRepository {
    // Conserve l'ordre d'insertion
    private final Map<UUID, Transaction> store = new LinkedHashMap<>();

    @Override
    public Transaction save(Transaction transaction) {
        store.put(transaction.id(), transaction);
        return transaction;
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Transaction> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public boolean deleteById(UUID id) {
        return store.remove(id) != null;
    }
}
