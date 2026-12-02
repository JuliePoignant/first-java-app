package com.keepyourmoney.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.keepyourmoney.model.FixedCharge;

public interface FixedChargeRepository {
    
    // Crée la charge ou remplace la charge avec le même id
    FixedCharge save(FixedCharge charge);

    Optional<FixedCharge> findById(UUID id);

    List<FixedCharge> findAll();

    boolean deleteById(UUID id);
}
