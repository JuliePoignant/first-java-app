package com.keepyourmoney.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.keepyourmoney.model.FixedCharge;

public class InMemoryFixedChargeRepository implements FixedChargeRepository {
    
    private final Map<UUID, FixedCharge> store = new LinkedHashMap<>();
    
    @Override
    public FixedCharge save(FixedCharge charge) {
        store.put(charge.id(), charge);
        return charge;
    }

    @Override
    public Optional<FixedCharge> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<FixedCharge> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public boolean deleteById(UUID id) {
        return store.remove(id) != null;
    }
}
