package com.keepyourmoney.gui;

import com.keepyourmoney.AppContext;
import com.keepyourmoney.config.Settings;
import com.keepyourmoney.model.CategoryStatus;
import com.keepyourmoney.model.MonthlyBudget;
import com.keepyourmoney.model.MonthlyStats;
import javafx.beans.property.ObjectProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

final class DashboardView extends BaseView {

    private static final int ROW_HEIGHT = 32;

    private final AppContext ctx;
    private final ObjectProperty<YearMonth> month;

    DashboardView(AppContext ctx, ObjectProperty<YearMonth> month) {
        this.ctx = ctx;
        this.month = month;
    }

    @Override
    void refresh() {
        getChildren().clear();
        Optional<MonthlyBudget> budget = ctx.budgetRepository().findByMonth(month.get());
        if (budget.isPresent()) {
            showBudget(budget.get());
        } else {
            showEmptyState();
        }
    }

    private void showEmptyState() {
        Label hint = new Label("Saisissez le revenu du mois (et le loyer) pour calculer vos virements.");
        Button create = new Button("Créer le budget du mois");
        create.getStyleClass().add("primary");
        create.setOnAction(e -> openBudgetDialog());

        VBox box = new VBox(12,
                Ui.sectionTitle("Aucun budget pour " + Ui.monthLabel(month.get())), hint, create);
        box.getStyleClass().add("card");
        getChildren().addAll(Ui.pageTitle("Tableau de bord"), box);
    }

    private void showBudget(MonthlyBudget budget) {
        Settings settings = ctx.settings();
        Button edit = new Button("Modifier le budget du mois");
        edit.setOnAction(e -> openBudgetDialog());
        edit.getStyleClass().add("secondary");
        HBox header = new HBox(12, Ui.pageTitle("Tableau de bord"), Ui.spacer(), edit);

        HBox transfers = new HBox(12,
                Ui.card("À laisser sur le compte " + settings.fixedAccount(), Ui.money(budget.totalCharges()),
                        "charges fixes", false),
                Ui.card("À envoyer en épargne", Ui.money(budget.savings()),
                        MonthlyBudget.SAVINGS_PERCENT + " % du restant", false),
                Ui.card("À envoyer sur le compte " + settings.currentAccount(), Ui.money(budget.currentAccountBudget()),
                        "dépenses courantes", false));

        // GridPane chargeGrid = new GridPane();
        // chargeGrid.setHgap(32);
        // chargeGrid.setVgap(4);
        // chargeGrid.setPadding(new Insets(8));
        // int row = 0;
        // for (MonthlyBudget.ChargeLine line : budget.charges()) {
        // chargeGrid.add(new Label(line.name()), 0, row);
        // chargeGrid.add(new Label(Ui.money(line.amount())), 1, row);
        // row++;
        // }
        // TitledPane details = new TitledPane("Détail des charges fixes du mois",
        // chargeGrid);
        // details.setExpanded(false);

        TitledPane details = chargesDetails(budget);

        List<CategoryStatus> statuses = ctx.statistics().categoryStatuses(budget);
        MonthlyStats stats = ctx.statistics().monthlyStats(budget);

        HBox statCards = new HBox(12,
                Ui.card("Revenus", Ui.money(stats.income()), "", false),
                Ui.card("Total des dépenses", Ui.money(stats.totalSpent()), "", false),
                Ui.card("Solde", Ui.money(stats.balance()), "reste à dépenser",
                        stats.balance().signum() < 0));

        getChildren().addAll(header, transfers, details,
                Ui.sectionTitle("Budget par catégorie"), categoryTable(statuses),
                Ui.sectionTitle("Statistiques du mois"), statCards);
    }

    @SuppressWarnings("unchecked")
    private TableView<CategoryStatus> categoryTable(List<CategoryStatus> statuses) {
        TableView<CategoryStatus> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.getColumns().addAll(
                Ui.withStyle(Ui.<CategoryStatus>textColumn("Catégorie", CategoryStatus::category),
                        "strong-column"),
                Ui.withStyle(Ui.<CategoryStatus>textColumn("%", s -> s.percentage() + " %"),
                        "center-column"),
                Ui.<CategoryStatus>moneyColumn("Budget", CategoryStatus::budget, false),
                Ui.<CategoryStatus>moneyColumn("Dépensé", CategoryStatus::spent, false),
                Ui.<CategoryStatus>moneyColumn("Reste", CategoryStatus::remaining, true));
        table.setItems(FXCollections.observableArrayList(statuses));

        // Tableau en lecture seule : pas de sélection, ligne teintée si le budget est
        // dépassé
        table.setSelectionModel(null);
        table.setFocusTraversable(false);
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(CategoryStatus status, boolean empty) {
                super.updateItem(status, empty);
                getStyleClass().remove("over-budget");
                if (!empty && status != null && status.remaining().signum() < 0) {
                    getStyleClass().add("over-budget");
                }
            }
        });

        table.setFixedCellSize(ROW_HEIGHT);
        double height = statuses.size() * ROW_HEIGHT + 34 + 4;
        table.setMinHeight(height);
        table.setPrefHeight(height);
        return table;
    }

    private void openBudgetDialog() {
        BudgetDialog.show(ctx, month.get(), getScene().getWindow()).ifPresent(b -> refresh());
    }

    private TitledPane chargesDetails(MonthlyBudget budget) {
        VBox rows = new VBox();
        for (MonthlyBudget.ChargeLine line : budget.charges()) {
            rows.getChildren().add(chargeRow(line.name(), Ui.money(line.amount()), false));
        }
        rows.getChildren().add(chargeRow("Total", Ui.money(budget.totalCharges()), true));

        TitledPane pane = new TitledPane("Détail des charges fixes du mois", rows);
        pane.getStyleClass().add("charges-pane");
        pane.setExpanded(false);
        return pane;
    }

    private HBox chargeRow(String name, String amount, boolean total) {
        Label nameLabel = new Label(name);
        Label amountLabel = new Label(amount);
        amountLabel.getStyleClass().add("charge-amount");

        HBox row = new HBox(nameLabel, Ui.spacer(), amountLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("charge-row");
        if (total) {
            row.getStyleClass().add("charge-total");
        }
        return row;
    }
}
