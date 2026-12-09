package com.keepyourmoney.service;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CategoryServiceTest {

    private static ByteArrayInputStream json(String s) {
        return new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void loadsDefaultCategoriesFromClasspath() {
        CategoryService service = CategoryService.fromClasspath();
        assertEquals(6, service.findAll().size());
        assertEquals(40, service.findByName("courses").orElseThrow().percentage());
    }

    @Test
    void rejectsPercentagesNotSummingTo100() {
        String bad = "[{\"name\":\"A\",\"percentage\":60},{\"name\":\"B\",\"percentage\":30}]";
        assertThrows(IllegalStateException.class, () -> new CategoryService(json(bad)));
    }
}