package com.keepyourmoney.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

import com.keepyourmoney.model.FixedCharge;
import com.keepyourmoney.repository.FixedChargeRepository;

// ajouter, modifier, supprimer une charge fixe. Les changements ne s'affichent qu'aux mois suivants

public class FixedChargeService {
    
    private final FixedChargeRepository repository;

    public FixedChargeService (FixedChargeRepository repository) {
        this.repository = repository;
    }

    // Ignore le montant pour une charge variable
    public FixedCharge add(String name, BigDecimal amount, boolean variable) {
        String clean = name.trim();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Le nom de la charge est vide");
        }

        boolean exists = repository.findAll().stream().anyMatch(c -> c.name().equalsIgnoreCase(clean));
        if (exists) {
            throw new IllegalArgumentException("Cette charge existe déjà : " + clean);
        }
        BigDecimal effective = variable ? BigDecimal.ZERO : Objects.requireNonNull(amount);
        return repository.save(FixedCharge.of(clean, effective, variable));
    }

    // Ne s'applique qu'aux budgets créés ensuite, les mois passés gardent leur copie
    public FixedCharge updateAmount(UUID id, BigDecimal amount) {
        FixedCharge charge = repository.findById(id).orElseThrow(() -> new NoSuchElementException("Charge introuvable"));
        if (charge.variable()) {
            throw new IllegalArgumentException("Cette charge est variable, son montant en se modifie pas ici");
        }
        return repository.save(new FixedCharge(charge.id(), charge.name(), amount, false));
    }

    public boolean delete(UUID id) {
        return repository.deleteById(id);
    }

    public List<FixedCharge> findAll() {
        return repository.findAll();
    }
}
