package com.keepyourmoney.gui;

import com.keepyourmoney.AppContext;
import com.keepyourmoney.model.FixedCharge;
import com.keepyourmoney.model.MonthlyBudget;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Control;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;

import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Création (ou remplacement) du budget d'un mois : revenu + montants des
 * charges variables.
 */
final class BudgetDialog {

    private BudgetDialog() {
    }

    /** Crée et enregistre le budget. Vide si l'utilisateur annule. */
    static Optional<MonthlyBudget> show(AppContext ctx, YearMonth month, Window owner) {
        Optional<MonthlyBudget> existing = ctx.budgetRepository().findByMonth(month);
        List<FixedCharge> charges = ctx.fixedCharges().findAll();

        Dialog<MonthlyBudget> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle("Budget de " + Ui.monthLabel(month));
        dialog.getDialogPane().getStylesheets().add(Ui.stylesheet());

        ButtonType saveType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField incomeField = new TextField(
                existing.map(b -> b.income().toPlainString()).orElse(""));
        incomeField.setPromptText("0,00");
        grid.add(new Label("Revenus du mois (€)"), 0, 0);
        grid.add(incomeField, 1, 0);

        Map<UUID, TextField> variableFields = new LinkedHashMap<>();
        int row = 1;
        for (FixedCharge charge : charges) {
            if (!charge.variable()) {
                continue;
            }
            // Pré-remplit avec le montant déjà saisi pour ce mois, s'il existe
            String previous = existing
                    .flatMap(b -> b.charges().stream()
                            .filter(l -> l.name().equals(charge.name())).findFirst())
                    .map(l -> l.amount().toPlainString()).orElse("");
            TextField field = new TextField(previous);
            field.setPromptText("0,00");
            variableFields.put(charge.id(), field);
            grid.add(new Label(charge.name() + " de ce mois (€)"), 0, row);
            grid.add(field, 1, row);
            row++;
        }

        Label error = new Label();
        error.getStyleClass().add("error");
        grid.add(error, 0, row, 2, 1);
        dialog.getDialogPane().setContent(grid);

        MonthlyBudget[] created = new MonthlyBudget[1];
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveButton.getStyleClass().add("primary");
        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelButton.getStyleClass().add("secondary");
        cancelButton.setPrefWidth(Control.USE_COMPUTED_SIZE);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                BigDecimal income = Ui.parseAmount(incomeField.getText());
                Map<UUID, BigDecimal> amounts = new HashMap<>();
                for (Map.Entry<UUID, TextField> entry : variableFields.entrySet()) {
                    amounts.put(entry.getKey(), Ui.parseAmount(entry.getValue().getText()));
                }
                MonthlyBudget budget = ctx.budgets().createBudget(month, income, charges, amounts);
                ctx.budgetRepository().save(budget);
                created[0] = budget;
            } catch (IllegalArgumentException | UncheckedIOException e) {
                error.setText(e.getMessage());
                event.consume(); // garde la fenêtre ouverte
            }
        });

        dialog.setResultConverter(type -> type == saveType ? created[0] : null);
        return dialog.showAndWait();
    }
}