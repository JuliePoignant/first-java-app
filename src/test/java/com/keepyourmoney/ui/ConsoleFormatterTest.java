package com.keepyourmoney.ui;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsoleFormatterTest {

    @Test
    void moneyUsesFrenchFormat() {
        assertEquals("1 190,00 €", ConsoleFormatter.money(new BigDecimal("1190")));
        assertEquals("59,50 €", ConsoleFormatter.money(new BigDecimal("59.5")));
        assertEquals("-40,50 €", ConsoleFormatter.money(new BigDecimal("-40.50")));
    }

    @Test
    void monthIsWrittenInFrench() {
        assertEquals("décembre 2026", ConsoleFormatter.month(YearMonth.of(2026, 12)));
    }
}
