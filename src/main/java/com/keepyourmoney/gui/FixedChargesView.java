package com.keepyourmoney.gui;

import com.keepyourmoney.AppContext;
import com.keepyourmoney.model.FixedCharge;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

final class FixedChargesView extends BaseView {

    private final AppContext ctx;
    private final TableView<FixedCharge> table = new TableView<>();
    private final TextField nameField = new TextField();
    private final TextField amountField = new TextField();
    private final CheckBox variableBox = new CheckBox("Montant variable (saisi chaque mois, comme le loyer)");
    private final Label message = new Label();
    private final Label totalLabel = new Label();

    @SuppressWarnings("unchecked")
    FixedChargesView(AppContext ctx) {
        this.ctx = ctx;

        Label info = new Label("Les modifications ne s'appliquent qu'aux prochains budgets : "
                + "les mois déjà créés gardent leurs montants.");
        info.getStyleClass().add("hint");

        nameField.setPromptText("Assurance habitation");
        amountField.setPromptText("0,00");
        amountField.setPrefWidth(110);
        amountField.disableProperty().bind(variableBox.selectedProperty());

        Button addButton = new Button("Ajouter");
        addButton.getStyleClass().add("primary");
        addButton.setDefaultButton(true);
        addButton.setOnAction(e -> addCharge());

        VBox nameBox = Ui.labeled("Nom", nameField);
        HBox.setHgrow(nameBox, Priority.ALWAYS);
        variableBox.setPadding(new Insets(0, 0, 6, 0));
        HBox form = new HBox(12, nameBox, Ui.labeled("Montant mensuel (€)", amountField),
                variableBox, addButton);
        form.setAlignment(Pos.BOTTOM_LEFT);
        form.getStyleClass().add("card");

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.getColumns().addAll(
                Ui.withStyle(Ui.<FixedCharge>textColumn("Charge", FixedCharge::name), "strong-column"),
                Ui.withStyle(Ui.<FixedCharge>textColumn("Montant",
                        c -> c.variable() ? "Variable (saisi chaque mois)" : Ui.money(c.amount())),
                        "money-column"));
        table.setPlaceholder(new Label("Aucune charge fixe."));
        VBox.setVgrow(table, Priority.ALWAYS);

        Button editButton = new Button("Modifier le montant");
        editButton.setOnAction(e -> editAmount());
        editButton.getStyleClass().add("primary");
        Button deleteButton = new Button("Supprimer");
        deleteButton.setOnAction(e -> deleteSelected());
        deleteButton.getStyleClass().add("secondary");
        HBox actions = new HBox(12, editButton, deleteButton, Ui.spacer(), totalLabel);
        actions.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(Ui.pageTitle("Charges fixes"), info, form, message, table, actions);
    }

    @Override
    void refresh() {
        List<FixedCharge> charges = ctx.fixedCharges().findAll();
        table.setItems(FXCollections.observableArrayList(charges));

        BigDecimal total = charges.stream()
                .filter(c -> !c.variable())
                .map(FixedCharge::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalLabel.setText("Total des charges fixes (hors variables) : " + Ui.money(total));
    }

    private void addCharge() {
        try {
            boolean variable = variableBox.isSelected();
            BigDecimal amount = variable ? null : Ui.parseAmount(amountField.getText());
            ctx.fixedCharges().add(nameField.getText() == null ? "" : nameField.getText(), amount, variable);

            nameField.clear();
            amountField.clear();
            variableBox.setSelected(false);
            refresh();
            showMessage("Charge ajoutée.", false);
        } catch (IllegalArgumentException | UncheckedIOException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private void editAmount() {
        FixedCharge charge = table.getSelectionModel().getSelectedItem();
        if (charge == null) {
            showMessage("Sélectionnez une charge.", true);
            return;
        }
        TextInputDialog dialog = new TextInputDialog(charge.amount().toPlainString());
        dialog.setTitle("Modifier le montant");
        dialog.setHeaderText("Nouveau montant pour « " + charge.name() + " »");
        dialog.setContentText("Montant (€) :");
        dialog.showAndWait().ifPresent(text -> {
            try {
                ctx.fixedCharges().updateAmount(charge.id(), Ui.parseAmount(text));
                refresh();
                showMessage("Montant modifié.", false);
            } catch (IllegalArgumentException | NoSuchElementException | UncheckedIOException e) {
                showMessage(e.getMessage(), true);
            }
        });
    }

    private void deleteSelected() {
        FixedCharge charge = table.getSelectionModel().getSelectedItem();
        if (charge == null) {
            showMessage("Sélectionnez une charge.", true);
            return;
        }
        if (!Ui.confirm("Supprimer « " + charge.name() + " » ?")) {
            return;
        }
        try {
            ctx.fixedCharges().delete(charge.id());
            refresh();
            showMessage("Charge supprimée.", false);
        } catch (UncheckedIOException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private void showMessage(String text, boolean error) {
        message.setText(text);
        message.getStyleClass().removeAll("error", "success");
        if (!text.isEmpty()) {
            message.getStyleClass().add(error ? "error" : "success");
        }
    }
}
