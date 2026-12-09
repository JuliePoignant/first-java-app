package com.keepyourmoney.ui;

import com.keepyourmoney.util.Money;

import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Lit et valide les saisies : reboucle tant que la valeur n'est pas correcte. */
public class InputReader {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final Scanner scanner;
    private final PrintStream out;

    public InputReader(InputStream in, PrintStream out) {
        this.scanner = new Scanner(in, StandardCharsets.UTF_8);
        this.out = out;
    }

    /** @throws IllegalStateException */
    public String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            return scanner.nextLine().trim();
        } catch (NoSuchElementException e) {
            throw new IllegalStateException("Fin de la saisie", e);
        }
    }

    public String readText(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            out.println("Ce champ ne peut pas être vide.");
        }
    }

    public BigDecimal readAmount(String prompt, boolean allowZero) {
        while (true) {
            String raw = readLine(prompt).replace(" ", "").replace(',', '.');
            try {
                BigDecimal value = new BigDecimal(raw);
                if (value.signum() < 0) {
                    out.println("Le montant ne peut pas être négatif.");
                } else if (value.signum() == 0 && !allowZero) {
                    out.println("Le montant doit être strictement positif.");
                } else {
                    return Money.round(value);
                }
            } catch (NumberFormatException e) {
                out.println("Montant invalide (exemple : 12,50).");
            }
        }
    }

    /** Une saisie vide donne la date du jour. */
    public LocalDate readDate(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            if (raw.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(raw, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                out.println("Date invalide (exemple : 25/12/2026).");
            }
        }
    }

    /** Une saisie vide donne le mois en cours. */
    public YearMonth readMonth(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            if (raw.isEmpty()) {
                return YearMonth.now();
            }
            try {
                return YearMonth.parse(raw, MONTH_FORMAT);
            } catch (DateTimeParseException e) {
                out.println("Mois invalide (exemple : 12/2026).");
            }
        }
    }

    public int readChoice(String prompt, int min, int max) {
        while (true) {
            String raw = readLine(prompt);
            try {
                int value = Integer.parseInt(raw);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            out.println("Entrez un nombre entre " + min + " et " + max + ".");
        }
    }

    public boolean readConfirm(String prompt) {
        while (true) {
            String raw = readLine(prompt + " (o/n) : ").toLowerCase();
            if (raw.equals("o") || raw.equals("oui")) {
                return true;
            }
            if (raw.equals("n") || raw.equals("non")) {
                return false;
            }
            out.println("Répondez par o ou n.");
        }
    }
}