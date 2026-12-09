package com.keepyourmoney.gui;

import com.keepyourmoney.AppContext;
import com.keepyourmoney.util.DataDir;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.time.YearMonth;

public class KeepYourMoneyApp extends Application {

    private final ObjectProperty<YearMonth> month = new SimpleObjectProperty<>(YearMonth.now());
    private final ScrollPane scroll = new ScrollPane();
    private BaseView current;

    @Override
    public void start(Stage stage) {
        AppContext ctx;
        try {
            ctx = AppContext.create(DataDir.resolve());
        } catch (RuntimeException e) {
            Ui.showError("Impossible de charger les données :\n" + e.getMessage());
            Platform.exit();
            return;
        }

        DashboardView dashboard = new DashboardView(ctx, month);
        TransactionsView transactions = new TransactionsView(ctx, month);
        FixedChargesView fixedCharges = new FixedChargesView(ctx);

        stage.getIcons().addAll(
            new Image(getClass().getResourceAsStream("/icons/icon-16.png")),
            new Image(getClass().getResourceAsStream("/icons/icon-32.png")),
            new Image(getClass().getResourceAsStream("/icons/icon-48.png")),
            new Image(getClass().getResourceAsStream("/icons/icon-256.png"))
        );

        // Navigation
        ToggleGroup group = new ToggleGroup();
        group.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null && old != null) {
                old.setSelected(true);
            }
        });
        ToggleButton dashboardButton = navButton("Tableau de bord", dashboard, group);
        ToggleButton transactionsButton = navButton("Dépenses", transactions, group);
        ToggleButton fixedButton = navButton("Charges fixes", fixedCharges, group);

        Label appName = new Label("KeepYourMoney");
        appName.getStyleClass().add("nav-title");
        VBox nav = new VBox(4, appName, dashboardButton, transactionsButton, fixedButton);
        nav.getStyleClass().add("nav");
        nav.setPrefWidth(200);

        // Barre du mois
        Label monthLabel = new Label();
        monthLabel.getStyleClass().add("month-label");
        monthLabel.setMinWidth(180);
        monthLabel.setAlignment(Pos.CENTER);
        Button previous = new Button("◀");
        previous.setOnAction(e -> month.set(month.get().minusMonths(1)));
        previous.getStyleClass().add("primary");
        Button next = new Button("▶");
        next.setOnAction(e -> month.set(month.get().plusMonths(1)));
        next.getStyleClass().add("primary");
        Button today = new Button("Mois en cours");
        today.setOnAction(e -> month.set(YearMonth.now()));
        today.getStyleClass().add("primary");
        HBox topBar = new HBox(8, previous, monthLabel, next, today);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getStyleClass().add("topbar");

        month.addListener((obs, old, now) -> {
            monthLabel.setText(Ui.monthLabel(now));
            current.refresh();
        });
        monthLabel.setText(Ui.monthLabel(month.get()));

        // Zone centrale
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);

        BorderPane content = new BorderPane();
        content.setTop(topBar);
        content.setCenter(scroll);

        BorderPane root = new BorderPane();
        root.setLeft(nav);
        root.setCenter(content);

        dashboardButton.setSelected(true);
        show(dashboard);

        Scene scene = new Scene(root, 1100, 720);
        scene.getStylesheets().add(Ui.stylesheet());
        stage.setTitle("KeepYourMoney");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    private ToggleButton navButton(String text, BaseView view, ToggleGroup group) {
        ToggleButton button = new ToggleButton(text);
        button.setToggleGroup(group);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> show(view));
        return button;
    }

    private void show(BaseView view) {
        current = view;
        scroll.setContent(view);
        view.refresh();
    }
}
