package com.keepyourmoney.service;

import com.keepyourmoney.model.Transaction;
import com.keepyourmoney.repository.InMemoryTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TransactionServiceTest {

    private static final YearMonth DECEMBER = YearMonth.of(2026, 12);

    private TransactionService service;

    @BeforeEach
    void setUp() {
        service = new TransactionService(new InMemoryTransactionRepository(),
                CategoryService.fromClasspath());
    }

    @Test
    void addNormalizesTheCategoryName() {
        Transaction t = service.add(LocalDate.of(2026, 12, 3), new BigDecimal("45.9"),
                "courses", "  Carrefour ");

        assertEquals("Courses", t.category());
        assertEquals("Carrefour", t.merchant());
        assertEquals(new BigDecimal("45.90"), t.amount());
    }

    @Test
    void unknownCategoryIsRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                service.add(LocalDate.of(2026, 12, 3), BigDecimal.TEN, "Inconnue", "X"));
    }

    @Test
    void findByMonthFiltersAndSortsByDate() {
        service.add(LocalDate.of(2026, 12, 20), BigDecimal.TEN, "Courses", "B");
        service.add(LocalDate.of(2026, 12, 2), BigDecimal.TEN, "Courses", "A");
        service.add(LocalDate.of(2026, 11, 30), BigDecimal.TEN, "Courses", "Autre mois");

        List<Transaction> result = service.findByMonth(DECEMBER);

        assertEquals(2, result.size());
        assertEquals("A", result.get(0).merchant());
        assertEquals("B", result.get(1).merchant());
    }

    @Test
    void findByMonthAndCategoryOnlyKeepsThatCategory() {
        service.add(LocalDate.of(2026, 12, 2), BigDecimal.TEN, "Courses", "A");
        service.add(LocalDate.of(2026, 12, 3), BigDecimal.TEN, "Plaisir", "B");

        List<Transaction> result = service.findByMonthAndCategory(DECEMBER, "plaisir");

        assertEquals(1, result.size());
        assertEquals("B", result.get(0).merchant());
    }

    @Test
    void updateReplacesTheTransaction() {
        Transaction t = service.add(LocalDate.of(2026, 12, 2), BigDecimal.TEN, "Courses", "A");

        service.update(t.id(), LocalDate.of(2026, 12, 5), new BigDecimal("12.50"), "Maison", "Leroy Merlin");

        List<Transaction> all = service.findByMonth(DECEMBER);
        assertEquals(1, all.size());
        assertEquals("Maison", all.get(0).category());
        assertEquals(new BigDecimal("12.50"), all.get(0).amount());
    }

    @Test
    void updateUnknownIdIsRejected() {
        assertThrows(NoSuchElementException.class, () ->
                service.update(UUID.randomUUID(), LocalDate.now(), BigDecimal.TEN, "Courses", "X"));
    }

    @Test
    void deleteRemovesTheTransaction() {
        Transaction t = service.add(LocalDate.of(2026, 12, 2), BigDecimal.TEN, "Courses", "A");

        assertTrue(service.delete(t.id()));
        assertTrue(service.findByMonth(DECEMBER).isEmpty());
        assertFalse(service.delete(t.id()));
    }
}