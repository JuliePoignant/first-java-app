package com.keepyourmoney.ui;

import com.keepyourmoney.config.Settings;
import com.keepyourmoney.model.CategoryStatus;
import com.keepyourmoney.model.FixedCharge;
import com.keepyourmoney.model.MonthlyBudget;
import com.keepyourmoney.model.MonthlyStats;
import com.keepyourmoney.model.Transaction;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Met en forme les données pour la console. Ne fait aucun affichage lui-même. */
public final class ConsoleFormatter {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRANCE);

    private ConsoleFormatter() {}

    public static String money(BigDecimal amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.FRANCE);
        symbols.setGroupingSeparator(' ');
        symbols.setDecimalSeparator(',');
        symbols.setMinusSign('-');
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        format.setRoundingMode(RoundingMode.HALF_UP);
        return format.format(amount) + " €";
    }

    public static String date(LocalDate date) {
        return date.format(DATE_FORMAT);
    }

    public static String month(YearMonth month) {
        return month.format(MONTH_FORMAT);
    }

    /** Les trois virements du mois : compte des charges fixes, épargne, compte des charges courantes. */
    public static String transfers(MonthlyBudget budget) {
        List<String> lines = new ArrayList<>();
        lines.add(String.format("%-28s : %s", "Revenu du mois", money(budget.income())));
        lines.add(String.format("%-28s : %s", "À laisser sur le compte des charges fixes", money(budget.totalCharges())));
        for (MonthlyBudget.ChargeLine charge : budget.charges()) {
            lines.add(String.format("   - %-24s %s", charge.name(), money(charge.amount())));
        }
        lines.add(String.format("%-28s : %s", "À envoyer en épargne (20 %)", money(budget.savings())));
        lines.add(String.format("%-28s : %s", "À envoyer sur le compte des charges courantes", money(budget.currentAccountBudget())));
        return String.join(System.lineSeparator(), lines);
    }

    /** Le tableau principal : une ligne par catégorie. */
    public static String categoryTable(List<CategoryStatus> statuses) {
        List<String> lines = new ArrayList<>();
        lines.add(String.format("%-10s %5s %12s %12s %12s", "Catégorie", "%", "Budget", "Dépensé", "Reste"));
        lines.add("-".repeat(55));
        for (CategoryStatus s : statuses) {
            String flag = s.remaining().signum() < 0 ? "  (dépassé)" : "";
            lines.add(String.format("%-10s %4d%% %12s %12s %12s%s",
                    s.category(), s.percentage(),
                    money(s.budget()), money(s.spent()), money(s.remaining()), flag));
        }
        return String.join(System.lineSeparator(), lines);
    }

    public static String stats(MonthlyStats stats) {
        List<String> lines = List.of(
                String.format("%-28s : %s", "Revenus", money(stats.income())),
                String.format("%-28s : %s", "Total des dépenses", money(stats.totalSpent())),
                String.format("%-28s : %s", "Épargne prévue", money(stats.totalSavings())),
                String.format("%-28s : %s", "Solde (reste à dépenser)", money(stats.balance())));
        return String.join(System.lineSeparator(), lines);
    }

    public static String transaction(Transaction t) {
        return String.format("%s  %-9s  %-20s %10s",
                date(t.date()), t.category(), t.merchant(), money(t.amount()));
    }

    /** Liste numérotée à partir de 1, pour pouvoir choisir une ligne. */
    public static String transactionList(List<Transaction> transactions) {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < transactions.size(); i++) {
            lines.add(String.format("%2d. %s", i + 1, transaction(transactions.get(i))));
        }
        return String.join(System.lineSeparator(), lines);
    }

    public static String fixedChargeList(List<FixedCharge> charges) {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < charges.size(); i++) {
            FixedCharge c = charges.get(i);
            String amount = c.variable() ? "variable (saisi chaque mois)" : money(c.amount());
            lines.add(String.format("%2d. %-30s %s", i + 1, c.name(), amount));
        }
        return String.join(System.lineSeparator(), lines);
    }
}
