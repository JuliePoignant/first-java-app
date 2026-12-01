package com.keepyourmoney.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.keepyourmoney.model.Transaction;

// définit les opérations (save, findAll, deleteById)

public interface TransactionRepository {
    
    // Crée la transaction ou remplace avec transaction avec le même id
    Transaction save(Transaction transaction);

    Optional<Transaction> findById(UUID id);

    List<Transaction> findAll();

    /** @return true si une transaction a été supprimée */
    boolean deleteById(UUID id);
}
