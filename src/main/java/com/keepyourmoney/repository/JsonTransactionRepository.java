package com.keepyourmoney.repository;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.fasterxml.jackson.core.type.TypeReference;
import com.keepyourmoney.model.Transaction;

public class JsonTransactionRepository implements TransactionRepository {
    private final Path file;
    private final Map<UUID, Transaction> store = new LinkedHashMap<>();

    public JsonTransactionRepository(Path file) {
        this.file = file;
        JsonFile.read(file, new TypeReference<List<Transaction>>() {})
            .forEach(t -> store.put(t.id(), t));
    }

    @Override 
    public Transaction save(Transaction transaction) {
        store.put(transaction.id(), transaction);
        persist();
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
    public boolean deleteById(UUID id){
        boolean removed = store.remove(id) != null;
        if (removed) {
            persist();
        }
        return removed;
    }

    private void persist() {
        JsonFile.write(file, List.copyOf(store.values()));
    }
}
