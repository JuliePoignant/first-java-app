package com.keepyourmoney.gui;

import com.keepyourmoney.AppContext;
import com.keepyourmoney.model.Category;
import com.keepyourmoney.model.Transaction;
import com.keepyourmoney.ui.ConsoleFormatter;
import javafx.beans.property.ObjectProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

final class TransactionsView extends BaseView {

    private static final String ALL = "Toutes les catégories";

    private final AppContext ctx;
    private final ObjectProperty<YearMonth> month;

    private final TableView<Transaction> table = new TableView<>();
    private final DatePicker dateField = new DatePicker();
    private final TextField amountField = new TextField();
    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final TextField merchantField = new TextField();
    private final Button submitButton = new Button("Ajouter");
    private final Button cancelButton = new Button("Annuler la modification");
    private final ComboBox<String> filterBox = new ComboBox<>();
    private final Label message = new Label();
    private final Label totalLabel = new Label();

    private UUID editingId;

    @SuppressWarnings("unchecked")
    TransactionsView(AppContext ctx, ObjectProperty<YearMonth> month) {
        this.ctx = ctx;
        this.month = month;

        List<String> names = ctx.categories().findAll().stream().map(Category::name).toList();

        // Formulaire
        categoryBox.getItems().setAll(names);
        categoryBox.setPromptText("Catégorie");
        amountField.setPromptText("0,00");
        amountField.setPrefWidth(110);
        merchantField.setPromptText("Carrefour, Leclerc…");

        submitButton.getStyleClass().add("primary");
        submitButton.setDefaultButton(true);
        submitButton.setOnAction(e -> submit());
        cancelButton.setOnAction(e -> {
            resetForm();
            showMessage("", false);
        });
        cancelButton.managedProperty().bind(cancelButton.visibleProperty());

        VBox merchantBox = Ui.labeled("Magasin / description", merchantField);
        HBox.setHgrow(merchantBox, Priority.ALWAYS);
        HBox buttons = new HBox(8, submitButton, cancelButton);
        buttons.setAlignment(Pos.BOTTOM_LEFT);
        buttons.setMaxHeight(Region.USE_PREF_SIZE);
        HBox form = new HBox(12,
                Ui.labeled("Date", dateField),
                Ui.labeled("Montant (€)", amountField),
                Ui.labeled("Catégorie", categoryBox),
                merchantBox,
                buttons);
        form.setAlignment(Pos.BOTTOM_LEFT);
        form.getStyleClass().add("card");

        // Filtre
        filterBox.getItems().add(ALL);
        filterBox.getItems().addAll(names);
        filterBox.setValue(ALL);
        filterBox.setOnAction(e -> refresh());
        HBox header = new HBox(12, Ui.pageTitle("Dépenses"), Ui.spacer(), filterBox);
        header.setAlignment(Pos.CENTER_LEFT);

        // Tableau
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.getColumns().addAll(
                Ui.<Transaction>textColumn("Date", t -> ConsoleFormatter.date(t.date())),
                Ui.withStyle(Ui.<Transaction>textColumn("Catégorie", Transaction::category), "strong-column"),
                Ui.<Transaction>textColumn("Magasin / description", Transaction::merchant),
                Ui.<Transaction>moneyColumn("Montant", Transaction::amount, false));
        table.setPlaceholder(new Label("Aucune dépense."));
        table.setRowFactory(tv -> {
            TableRow<Transaction> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    startEdit(row.getItem());
                }
            });
            return row;
        });
        VBox.setVgrow(table, Priority.ALWAYS);

        Button editButton = new Button("Modifier");
        editButton.getStyleClass().add("primary");
        editButton.setOnAction(e -> startEdit(table.getSelectionModel().getSelectedItem()));
        Button deleteButton = new Button("Supprimer");
        deleteButton.getStyleClass().add("secondary");
        deleteButton.setOnAction(e -> deleteSelected());
        HBox actions = new HBox(12, editButton, deleteButton, Ui.spacer(), totalLabel);
        actions.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(header, form, message, table, actions);
        resetForm();
    }

    @Override
    void refresh() {
        String filter = filterBox.getValue();
        List<Transaction> list = (filter == null || filter.equals(ALL))
                ? ctx.transactions().findByMonth(month.get())
                : ctx.transactions().findByMonthAndCategory(month.get(), filter);
        table.setItems(FXCollections.observableArrayList(list));

        BigDecimal total = list.stream().map(Transaction::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        totalLabel.setText("Total affiché : " + Ui.money(total));

        if (editingId == null && amountField.getText().isEmpty()) {
            dateField.setValue(defaultDate());
        }
    }

    private void submit() {
        try {
            LocalDate date = dateField.getValue();
            if (date == null) {
                throw new IllegalArgumentException("Choisissez une date");
            }
            BigDecimal amount = Ui.parseAmount(amountField.getText());
            String category = categoryBox.getValue();
            if (category == null) {
                throw new IllegalArgumentException("Choisissez une catégorie");
            }
            String merchant = merchantField.getText() == null ? "" : merchantField.getText().trim();
            if (merchant.isEmpty()) {
                throw new IllegalArgumentException("Indiquez un magasin ou une description");
            }

            boolean editing = editingId != null;
            if (editing) {
                ctx.transactions().update(editingId, date, amount, category, merchant);
            } else {
                ctx.transactions().add(date, amount, category, merchant);
            }
            resetForm();
            refresh();

            String text = editing ? "Dépense modifiée." : "Dépense ajoutée.";
            YearMonth saved = YearMonth.from(date);
            if (!saved.equals(month.get())) {
                text += " Elle est enregistrée en " + Ui.monthLabel(saved) + ".";
            }
            showMessage(text, false);
        } catch (IllegalArgumentException | NoSuchElementException | UncheckedIOException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private void startEdit(Transaction t) {
        if (t == null) {
            showMessage("Sélectionnez une dépense.", true);
            return;
        }
        editingId = t.id();
        dateField.setValue(t.date());
        amountField.setText(t.amount().toPlainString());
        categoryBox.setValue(t.category());
        merchantField.setText(t.merchant());
        submitButton.setText("Enregistrer");
        cancelButton.setVisible(true);
        showMessage("Modification en cours…", false);
    }

    private void deleteSelected() {
        Transaction t = table.getSelectionModel().getSelectedItem();
        if (t == null) {
            showMessage("Sélectionnez une dépense.", true);
            return;
        }
        if (!Ui.confirm("Supprimer « " + t.merchant() + " » (" + Ui.money(t.amount()) + ") ?")) {
            return;
        }
        try {
            ctx.transactions().delete(t.id());
            if (t.id().equals(editingId)) {
                resetForm();
            }
            refresh();
            showMessage("Dépense supprimée.", false);
        } catch (UncheckedIOException e) {
            showMessage(e.getMessage(), true);
        }
    }

    private void resetForm() {
        editingId = null;
        amountField.clear();
        merchantField.clear();
        categoryBox.setValue(null);
        dateField.setValue(defaultDate());
        submitButton.setText("Ajouter");
        cancelButton.setVisible(false);
    }

    /** Aujourd'hui si on regarde le mois en cours, sinon le 1er du mois affiché. */
    private LocalDate defaultDate() {
        return month.get().equals(YearMonth.now()) ? LocalDate.now() : month.get().atDay(1);
    }

    private void showMessage(String text, boolean error) {
        message.setText(text);
        message.getStyleClass().removeAll("error", "success");
        if (!text.isEmpty()) {
            message.getStyleClass().add(error ? "error" : "success");
        }
    }
}
