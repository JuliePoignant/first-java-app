package com.keepyourmoney.ui;

import com.keepyourmoney.model.Category;
import com.keepyourmoney.model.FixedCharge;
import com.keepyourmoney.model.MonthlyBudget;
import com.keepyourmoney.model.Transaction;
import com.keepyourmoney.repository.MonthlyBudgetRepository;
import com.keepyourmoney.service.BudgetService;
import com.keepyourmoney.service.CategoryService;
import com.keepyourmoney.service.FixedChargeService;
import com.keepyourmoney.service.StatisticsService;
import com.keepyourmoney.service.TransactionService;

import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

public class ConsoleMenu {

    private final InputReader in;
    private final PrintStream out;
    private final CategoryService categoryService;
    private final TransactionService transactionService;
    private final FixedChargeService fixedChargeService;
    private final BudgetService budgetService;
    private final StatisticsService statisticsService;
    private final MonthlyBudgetRepository budgetRepository;

    private YearMonth currentMonth = YearMonth.now();

    public ConsoleMenu(InputReader in, PrintStream out,
                       CategoryService categoryService,
                       TransactionService transactionService,
                       FixedChargeService fixedChargeService,
                       BudgetService budgetService,
                       StatisticsService statisticsService,
                       MonthlyBudgetRepository budgetRepository) {
        this.in = in;
        this.out = out;
        this.categoryService = categoryService;
        this.transactionService = transactionService;
        this.fixedChargeService = fixedChargeService;
        this.budgetService = budgetService;
        this.statisticsService = statisticsService;
        this.budgetRepository = budgetRepository;
    }

    public void run() {
        out.println("=== KeepYourMoney ===");
        try {
            boolean running = true;
            while (running) {
                printMainMenu();
                running = handle(in.readChoice("Votre choix : ", 0, 6));
            }
        } catch (IllegalStateException e) {
            out.println();
        }
        out.println("À bientôt !");
    }

    private void printMainMenu() {
        out.println();
        out.println("--- " + ConsoleFormatter.month(currentMonth) + " ---");
        out.println("1. Changer de mois");
        out.println("2. Créer / refaire le budget du mois");
        out.println("3. Voir le tableau du mois");
        out.println("4. Ajouter une dépense");
        out.println("5. Gérer les dépenses du mois");
        out.println("6. Gérer les charges fixes");
        out.println("0. Quitter");
    }

    /** @return false pour quitter */
    private boolean handle(int choice) {
        try {
            switch (choice) {
                case 1 -> currentMonth = in.readMonth("Mois (mm/aaaa, vide = mois en cours) : ");
                case 2 -> createBudget();
                case 3 -> showDashboard();
                case 4 -> addTransaction();
                case 5 -> manageTransactions();
                case 6 -> manageFixedCharges();
                case 0 -> {
                    return false;
                }
            }
        } catch (IllegalArgumentException | NoSuchElementException | UncheckedIOException e) {
            out.println("Erreur : " + e.getMessage());
        }
        return true;
    }

    // ---------- Budget ----------

    private void createBudget() {
        if (budgetRepository.findByMonth(currentMonth).isPresent()
                && !in.readConfirm("Un budget existe déjà pour ce mois. Le remplacer ?")) {
            return;
        }
        BigDecimal income = in.readAmount("Revenu du mois : ", true);

        List<FixedCharge> charges = fixedChargeService.findAll();
        Map<UUID, BigDecimal> variableAmounts = new HashMap<>();
        for (FixedCharge charge : charges) {
            if (charge.variable()) {
                variableAmounts.put(charge.id(),
                        in.readAmount(charge.name() + " de ce mois : ", true));
            }
        }

        MonthlyBudget budget = budgetService.createBudget(currentMonth, income, charges, variableAmounts);
        budgetRepository.save(budget);

        out.println();
        out.println(ConsoleFormatter.transfers(budget));
    }

    private void showDashboard() {
        budgetRepository.findByMonth(currentMonth).ifPresentOrElse(budget -> {
            out.println();
            out.println(ConsoleFormatter.transfers(budget));
            out.println();
            out.println(ConsoleFormatter.categoryTable(statisticsService.categoryStatuses(budget)));
            out.println();
            out.println(ConsoleFormatter.stats(statisticsService.monthlyStats(budget)));
        }, () -> out.println("Aucun budget pour ce mois : utilisez l'option 2."));
    }

    // ---------- Dépenses ----------

    private void addTransaction() {
        LocalDate date = in.readDate("Date (jj/mm/aaaa, vide = aujourd'hui) : ");
        BigDecimal amount = in.readAmount("Montant : ", false);
        Category category = chooseCategory("Catégorie");
        String merchant = in.readText("Magasin / description : ");

        Transaction saved = transactionService.add(date, amount, category.name(), merchant);
        out.println("Ajoutée : " + ConsoleFormatter.transaction(saved));
    }

    private void manageTransactions() {
        boolean back = false;
        while (!back) {
            out.println();
            out.println("--- Dépenses de " + ConsoleFormatter.month(currentMonth) + " ---");
            out.println("1. Lister");
            out.println("2. Supprimer");
            out.println("0. Retour");
            switch (in.readChoice("Votre choix : ", 0, 2)) {
                case 1 -> listTransactions();
                case 2 -> deleteTransaction();
                case 0 -> back = true;
            }
        }
    }

    private void listTransactions() {
        out.println("Filtrer par catégorie (0 = toutes) :");
        Optional<Category> category = chooseCategoryOrAll();
        List<Transaction> transactions = category.isPresent()
                ? transactionService.findByMonthAndCategory(currentMonth, category.get().name())
                : transactionService.findByMonth(currentMonth);

        if (transactions.isEmpty()) {
            out.println("Aucune dépense.");
        } else {
            out.println(ConsoleFormatter.transactionList(transactions));
        }
    }

    private void deleteTransaction() {
        List<Transaction> transactions = transactionService.findByMonth(currentMonth);
        if (transactions.isEmpty()) {
            out.println("Aucune dépense ce mois-ci.");
            return;
        }
        out.println(ConsoleFormatter.transactionList(transactions));
        int number = in.readChoice("Numéro à supprimer (0 = annuler) : ", 0, transactions.size());
        if (number == 0) {
            return;
        }
        Transaction target = transactions.get(number - 1);
        if (in.readConfirm("Supprimer « " + ConsoleFormatter.transaction(target) + " » ?")) {
            transactionService.delete(target.id());
            out.println("Supprimée.");
        }
    }

    // ---------- Charges fixes ----------

    private void manageFixedCharges() {
        boolean back = false;
        while (!back) {
            out.println();
            out.println("--- Charges fixes ---");
            out.println(ConsoleFormatter.fixedChargeList(fixedChargeService.findAll()));
            out.println("(les modifications ne s'appliquent qu'aux prochains budgets)");
            out.println("1. Ajouter");
            out.println("2. Modifier un montant");
            out.println("3. Supprimer");
            out.println("0. Retour");
            switch (in.readChoice("Votre choix : ", 0, 3)) {
                case 1 -> addFixedCharge();
                case 2 -> updateFixedCharge();
                case 3 -> deleteFixedCharge();
                case 0 -> back = true;
            }
        }
    }

    private void addFixedCharge() {
        String name = in.readText("Nom : ");
        boolean variable = in.readConfirm("Montant variable, saisi chaque mois (comme le loyer) ?");
        BigDecimal amount = variable ? null : in.readAmount("Montant mensuel : ", true);
        fixedChargeService.add(name, amount, variable);
        out.println("Ajoutée.");
    }

    private void updateFixedCharge() {
        FixedCharge charge = chooseFixedCharge("Numéro à modifier (0 = annuler) : ");
        if (charge == null) {
            return;
        }
        BigDecimal amount = in.readAmount("Nouveau montant : ", true);
        fixedChargeService.updateAmount(charge.id(), amount);
        out.println("Modifiée.");
    }

    private void deleteFixedCharge() {
        FixedCharge charge = chooseFixedCharge("Numéro à supprimer (0 = annuler) : ");
        if (charge != null && in.readConfirm("Supprimer « " + charge.name() + " » ?")) {
            fixedChargeService.delete(charge.id());
            out.println("Supprimée.");
        }
    }

    // ---------- Choix dans une liste ----------

    /** @return la charge choisie, ou null si la liste est vide ou si l'utilisateur annule */
    private FixedCharge chooseFixedCharge(String prompt) {
        List<FixedCharge> charges = fixedChargeService.findAll();
        if (charges.isEmpty()) {
            out.println("Aucune charge fixe.");
            return null;
        }
        int number = in.readChoice(prompt, 0, charges.size());
        return number == 0 ? null : charges.get(number - 1);
    }

    private Category chooseCategory(String label) {
        List<Category> categories = categoryService.findAll();
        for (int i = 0; i < categories.size(); i++) {
            out.println((i + 1) + ". " + categories.get(i).name());
        }
        return categories.get(in.readChoice(label + " : ", 1, categories.size()) - 1);
    }

    private Optional<Category> chooseCategoryOrAll() {
        List<Category> categories = categoryService.findAll();
        for (int i = 0; i < categories.size(); i++) {
            out.println((i + 1) + ". " + categories.get(i).name());
        }
        int number = in.readChoice("Catégorie : ", 0, categories.size());
        return number == 0 ? Optional.empty() : Optional.of(categories.get(number - 1));
    }
}
