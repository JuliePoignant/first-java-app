package com.keepyourmoney.gui;

import com.keepyourmoney.ui.ConsoleFormatter;
import com.keepyourmoney.util.Money;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.function.Function;

final class Ui {

    private Ui() {}

    static String stylesheet() {
        return Ui.class.getResource("/style.css").toExternalForm();
    }

    /** Accepte "12,50", "12.50" et "1 200". */
    static BigDecimal parseAmount(String raw) {
        String clean = raw == null ? "" : raw.replaceAll("[\\s\\u00A0]", "").replace(',', '.');
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Montant requis");
        }
        BigDecimal value;
        try {
            value = new BigDecimal(clean);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Montant invalide (exemple : 12,50)");
        }
        if (value.signum() < 0) {
            throw new IllegalArgumentException("Le montant ne peut pas être négatif");
        }
        return Money.round(value);
    }

    static String money(BigDecimal amount) {
        return ConsoleFormatter.money(amount);
    }

    static String monthLabel(YearMonth month) {
        String s = ConsoleFormatter.month(month);
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    static Label pageTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("page-title");
        return label;
    }

    static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }

    static VBox labeled(String label, Node field) {
        Label l = new Label(label);
        l.getStyleClass().add("field-label");
        return new VBox(4, l, field);
    }

    static VBox card(String title, String amount, String subtitle, boolean negative) {
        Label t = new Label(title);
        t.getStyleClass().add("card-title");
        Label a = new Label(amount);
        a.getStyleClass().add("card-amount");
        if (negative) {
            a.getStyleClass().add("negative");
        }
        Label s = new Label(subtitle);
        s.getStyleClass().add("card-sub");

        VBox box = new VBox(4, t, a, s);
        box.getStyleClass().add("card");
        box.setPrefWidth(200);
        box.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    static <S> TableColumn<S, String> textColumn(String title, Function<S, String> getter) {
        TableColumn<S, String> column = new TableColumn<>(title);
        column.setCellValueFactory(d -> new ReadOnlyStringWrapper(getter.apply(d.getValue())));
        return column;
    }

    static <S> TableColumn<S, BigDecimal> moneyColumn(String title, Function<S, BigDecimal> getter,
                                                      boolean redWhenNegative) {
        TableColumn<S, BigDecimal> column = new TableColumn<>(title);
        column.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(getter.apply(d.getValue())));
        column.setCellFactory(c -> new TableCell<S, BigDecimal>() {
            @Override
            protected void updateItem(BigDecimal value, boolean empty) {
                super.updateItem(value, empty);
                getStyleClass().remove("negative");
                if (empty || value == null) {
                    setText(null);
                    return;
                }
                setText(money(value));
                if (redWhenNegative && value.signum() < 0) {
                    getStyleClass().add("negative");
                }
            }
        });
        column.getStyleClass().add("money-column");
        return column;
    }

    static <S, T> TableColumn<S, T> withStyle(TableColumn<S, T> column, String... styleClasses) {
        column.getStyleClass().addAll(styleClasses);
        return column;
    }
}
