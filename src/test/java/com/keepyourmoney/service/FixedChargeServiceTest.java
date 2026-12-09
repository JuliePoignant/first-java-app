package com.keepyourmoney.service;

import com.keepyourmoney.model.FixedCharge;
import com.keepyourmoney.repository.InMemoryFixedChargeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FixedChargeServiceTest {

    private FixedChargeService service;

    @BeforeEach
    void setUp() {
        service = new FixedChargeService(new InMemoryFixedChargeRepository());
    }

    @Test
    void addTrimsTheNameAndStoresTheCharge() {
        FixedCharge charge = service.add("  Assurance auto ", new BigDecimal("120"), false);

        assertEquals("Assurance auto", charge.name());
        assertEquals(new BigDecimal("120.00"), charge.amount());
        assertEquals(1, service.findAll().size());
    }

    @Test
    void variableChargeStartsAtZero() {
        FixedCharge rent = service.add("Loyer", null, true);

        assertTrue(rent.variable());
        assertEquals(new BigDecimal("0.00"), rent.amount());
    }

    @Test
    void duplicateNameIsRejectedIgnoringCase() {
        service.add("Loyer", null, true);

        assertThrows(IllegalArgumentException.class,
                () -> service.add("loyer", BigDecimal.TEN, false));
    }

    @Test
    void blankNameIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.add("   ", BigDecimal.TEN, false));
    }

    @Test
    void updateAmountChangesTheAmount() {
        FixedCharge charge = service.add("Stockage Apple", new BigDecimal("10.00"), false);

        service.updateAmount(charge.id(), new BigDecimal("12.99"));

        assertEquals(new BigDecimal("12.99"), service.findAll().get(0).amount());
    }

    @Test
    void variableChargeAmountCannotBeUpdated() {
        FixedCharge rent = service.add("Loyer", null, true);

        assertThrows(IllegalArgumentException.class,
                () -> service.updateAmount(rent.id(), new BigDecimal("600")));
    }

    @Test
    void updateUnknownIdIsRejected() {
        assertThrows(NoSuchElementException.class,
                () -> service.updateAmount(UUID.randomUUID(), BigDecimal.TEN));
    }

    @Test
    void deleteRemovesTheCharge() {
        FixedCharge charge = service.add("Frais bancaires", BigDecimal.TEN, false);

        assertTrue(service.delete(charge.id()));
        assertTrue(service.findAll().isEmpty());
        assertFalse(service.delete(charge.id()));
    }
}
