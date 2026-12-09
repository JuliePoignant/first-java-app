package com.keepyourmoney.repository;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.fasterxml.jackson.core.type.TypeReference;
import com.keepyourmoney.model.FixedCharge;

public class JsonFixedChargeRepository implements FixedChargeRepository {
    private final Path file;
    private final Map<UUID, FixedCharge> store = new LinkedHashMap<>();

    public JsonFixedChargeRepository(Path file) {
        this.file = file;
        JsonFile.read(file, new TypeReference<List<FixedCharge>>() {})
            .forEach(c -> store.put(c.id(), c));
    }

    @Override
    public FixedCharge save(FixedCharge charge) {
        store.put(charge.id(), charge);
        persist();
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
