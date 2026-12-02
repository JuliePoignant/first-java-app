package com.keepyourmoney.ui;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

class InputReaderTest {

    /** Simule un utilisateur qui tape `input` (une ligne par \n). */
    private static InputReader readerFor(String input) {
        return new InputReader(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(new ByteArrayOutputStream()));
    }

    @Test
    void amountAcceptsCommaAndRetriesOnInvalidInput() {
        InputReader reader = readerFor("abc\n-5\n12,5\n");

        assertEquals(new BigDecimal("12.50"), reader.readAmount("Montant : ", false));
    }

    @Test
    void zeroIsRejectedUnlessAllowed() {
        assertEquals(new BigDecimal("3.00"), readerFor("0\n3\n").readAmount("M : ", false));
        assertEquals(new BigDecimal("0.00"), readerFor("0\n").readAmount("M : ", true));
    }

    @Test
    void dateIsParsedStrictly() {
        InputReader reader = readerFor("31/02/2026\n15/03/2026\n");

        assertEquals(LocalDate.of(2026, 3, 15), reader.readDate("Date : "));
    }

    @Test
    void blankDateAndMonthMeanNow() {
        assertEquals(LocalDate.now(), readerFor("\n").readDate("Date : "));
        assertEquals(YearMonth.now(), readerFor("\n").readMonth("Mois : "));
    }

    @Test
    void choiceMustBeInRange() {
        assertEquals(2, readerFor("x\n9\n2\n").readChoice("Choix : ", 1, 3));
    }

    @Test
    void closedInputThrows() {
        assertThrows(IllegalStateException.class, () -> readerFor("").readLine("> "));
    }
}